// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

import com.docaposte.ase.entity.*;
import com.docaposte.ase.exception.ProfileWihoutPermissionException;
import com.docaposte.ase.repository.DepartmentRepository;
import com.docaposte.ase.repository.ProfilePermissionRepository;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.docaposte.ase.csv.dto.ErrorLineCsvDto;
import com.docaposte.ase.csv.dto.FamilyCsvDto;
import com.docaposte.ase.csv.dto.LineNumberDto;
import com.docaposte.ase.csv.dto.MappingCsvDto;
import com.docaposte.ase.csv.dto.ParsingCsvResultDto;
import com.docaposte.ase.csv.dto.ReportCsvDto;
import com.docaposte.ase.enums.EnumCsvMappingType;
import com.docaposte.ase.enums.UserStatus;
import com.docaposte.ase.exception.EmailAlreadyUsedException;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.repository.PersonRepository;
import com.docaposte.ase.service.FamilyService;
import com.docaposte.ase.service.RelationshipService;
import com.docaposte.ase.service.UserService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CsvFamilyService extends AbstractCsvService {

    private final ProfilePermissionRepository profilePermissionRepository;
    private final DepartmentRepository departmentRepository;
    private FamilyService familyService;
    private RelationshipService relationshipService;

    public CsvFamilyService(
            PersonRepository personRepository,
            TransactionTemplate transactionTemplate,
            UserService userService,
            FamilyService familyService,
            RelationshipService relationshipService, ProfilePermissionRepository profilePermissionRepository, DepartmentRepository departmentRepository) {
        super(personRepository, transactionTemplate, userService);
        this.familyService = familyService;
        this.relationshipService = relationshipService;
        this.profilePermissionRepository = profilePermissionRepository;
        this.departmentRepository = departmentRepository;
    }

    public void createOrUpdateFamilies(ParsingCsvResultDto<LineNumberDto<FamilyCsvDto>> familiesData,
                                       List<LineNumberDto<MappingCsvDto>> mappingsCsv, Department department, Executor threadPool) {
        AtomicInteger nbFamilyCreated = new AtomicInteger(0);
        AtomicInteger nbFamilyUpdated = new AtomicInteger(0);
        ReportCsvDto report = familiesData.getReport();

        if (familiesData.getData() != null) {
            ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
            List<String> occurrencesExternalId = getDuplicatesExternalId(familiesData.getData());
            List<String> occurrencesEmail = getDuplicatesEmail(familiesData.getData());

            familiesData.getData().parallelStream().map(lineNumberfamilyCsv -> CompletableFuture.runAsync(() -> {
                try {
                    //Workaround to solve problem with classloader with parallelStream and Keycloak client
                    Thread.currentThread().setContextClassLoader(contextClassLoader);
                    FamilyCsvDto familyCsv = lineNumberfamilyCsv.getData();

                    preProcessData(familyCsv);

                    if (isDuplicate("id_externe", occurrencesExternalId, lineNumberfamilyCsv, report, FamilyCsvDto::getExternalId)) {
                        return;
                    }
                    if (isDuplicate("email", occurrencesEmail, lineNumberfamilyCsv, report, FamilyCsvDto::getEmail)) {
                        return;
                    }
                    if (!isEmailValid(familyCsv.getEmail(), true, report, lineNumberfamilyCsv.getLineNumber())) {
                        return;
                    }

                    transactionTemplate.execute(status -> {
                        try {
                            Family family = familyService.findByExternalIdAndPersonDepartment(familyCsv.getExternalId(), department);
                            // transactional code
                            log.info("Processing family " + familyCsv.getExternalId());
                            boolean isCreateUser = shouldCreateUser(familyCsv.getRelationCode(), familyCsv.getExternalId(), mappingsCsv);
                            Relationship relationship = getRelationship(lineNumberfamilyCsv, report);

                            if (family == null) {
                                processNewFamily(lineNumberfamilyCsv, isCreateUser, department, relationship);
                                nbFamilyCreated.incrementAndGet();
                            } else {
                                processExistingFamily(family, familyCsv, isCreateUser, relationship);
                                nbFamilyUpdated.incrementAndGet();
                            }
                        } catch (EmailAlreadyUsedException e) {
                            log.warn("Email already used by a user for family " + familyCsv.getExternalId());
                            handleError(report, lineNumberfamilyCsv.getLineNumber(), e.getMessage());
                            status.setRollbackOnly();
                        } catch (KeycloakException e) {
                            log.error("KeycloakException while processing family {}", familyCsv.getExternalId(), e);
                            handleError(report, lineNumberfamilyCsv.getLineNumber(), e.getMessage());
                            status.setRollbackOnly();
                        } catch (ProfileWihoutPermissionException profileException) {
                            log.error("Error while processing family {} - Profile {} without permission", familyCsv.getExternalId(), profileException);
                            handleError(report, lineNumberfamilyCsv.getLineNumber(), profileException.getMessage());
                            status.setRollbackOnly();
                        } catch (Exception e) {
                            log.error("Error while processing family {}", familyCsv.getExternalId(), e);
                            handleError(report, lineNumberfamilyCsv.getLineNumber(), e.getMessage());
                            status.setRollbackOnly();
                        }
                        return null;
                    });
                } catch (Exception e) {
                    log.error("Error while processing family {}", lineNumberfamilyCsv.getData().getExternalId(), e);
                    handleError(report, lineNumberfamilyCsv.getLineNumber(), "Unexpected error processing family");
                }
            }, threadPool)).forEach(CompletableFuture::join);
        }
        if (StringUtils.isEmpty(report.getMessage())) {
            report.setMessage(report.getErrors().isEmpty() ? "File processed without error" : "Error while processing file");
        }
        report.setNbElementsCreated(nbFamilyCreated.get());
        report.setNbElementsUpdated(nbFamilyUpdated.get());
    }

    private void preProcessData(FamilyCsvDto proCsv) {
        //Set email to lowercase
        if (StringUtils.isNotBlank(proCsv.getEmail())) {
            proCsv.setEmail(proCsv.getEmail().toLowerCase().trim());
        }
    }

    private List<String> getDuplicatesExternalId(List<LineNumberDto<FamilyCsvDto>> familiesCsv) {
        List<FamilyCsvDto> list = familiesCsv.stream().map(LineNumberDto::getData).toList();
        return getDuplicatesList(list, FamilyCsvDto::getExternalId);
    }

    private List<String> getDuplicatesEmail(List<LineNumberDto<FamilyCsvDto>> familiesCsv) {
        List<FamilyCsvDto> list = familiesCsv.stream().map(LineNumberDto::getData).toList();
        return getDuplicatesList(list, FamilyCsvDto::getEmail);
    }

    private void handleError(ReportCsvDto report, Long lineNumber, String errorMessage) {
        report.getErrors().add(ErrorLineCsvDto.builder()
                .details(List.of(errorMessage))
                .line(lineNumber)
                .build());
    }

    private void processExistingFamily(Family family, FamilyCsvDto familyCsv, boolean isCreateUser,
                                       Relationship relationship) throws KeycloakException, EmailAlreadyUsedException,
            ProfileWihoutPermissionException {
        checkEmailAlreadyExists(familyCsv.getEmail(), family.getPerson());

        //Update family info
        String existingEmailAdress = family.getPerson().getEmail();
        updateFamilyInfo(family, familyCsv, relationship);

        if (StringUtils.isNotBlank(familyCsv.getEmail())) {
            User user = family.getUser();
            if (user == null && isCreateUser) {
                //Create user
                familyService.createUserForFamily(family.getFamilyId());
            } else if (user != null) {

                Department department = departmentRepository.getReferenceById(family.getDepartment().getPermissionDepartementId());
                List<ProfilePermission> permissionsByDepartment = profilePermissionRepository.findAllByProfileAndDepartment(user.getProfile(), department);
                if (permissionsByDepartment.isEmpty() && user.isStatusActive()) {
                    log.info("User status changed to TO_LOCK");
                    user.setStatus(UserStatus.TO_LOCK);
                }
                if (!StringUtils.equalsIgnoreCase(existingEmailAdress, familyCsv.getEmail())) {
                    // User already exists and email changed so we need to change on Keycloak
                    userService.changeEmailAddress(user, familyCsv.getEmail());
                }
                if (!isCreateUser && user.isStatusActive()) {
                    log.info("User status changed to TO_LOCK");
                    user.setStatus(UserStatus.TO_LOCK);
                }
                if (isCreateUser && !user.isStatusActive()) {
                    log.info("User status changed to ACTIVE");
                    user.setStatus(UserStatus.ACTIVE);
                }
            }
        }
    }

    private void updateFamilyInfo(Family family, FamilyCsvDto familyCsv, Relationship relationship) {
        log.info("Upading family  {}", family.getFamilyId());
        family.updateFromCsv(familyCsv);
        family.setRelationship(relationship);
        family.getPerson().updateFromCsv(familyCsv);
        familyService.save(family);
    }

    private void processNewFamily(LineNumberDto<FamilyCsvDto> familyCsv, boolean isCreateUser,
                                  Department department, Relationship relationship) throws KeycloakException, EmailAlreadyUsedException,
            ProfileWihoutPermissionException {
        FamilyCsvDto data = familyCsv.getData();
        checkEmailAlreadyExists(data.getEmail());

        if (StringUtils.isNotBlank(data.getEmail()) && isCreateUser) {
            //Create family with user
            familyService.createWithUser(data, relationship, department);
        } else {
            //Create family without user
            familyService.createWithoutUser(data, relationship, department);
        }
    }

    private boolean shouldCreateUser(String relationCode, String externalId, List<LineNumberDto<MappingCsvDto>> mappingsCsv) {
        Boolean isEnableToCreate = familyService.shouldCreateUserForFamily(relationCode);

        if (Boolean.TRUE.equals(isEnableToCreate)) {
            return true;
        }

        return mappingsCsv
                .stream()
                .map(LineNumberDto::getData)
                .filter(line -> line.getType().equals(EnumCsvMappingType.FAMILY.getValue()))
                .anyMatch(line -> line.getActorExternalId().equalsIgnoreCase(externalId)
                        && BooleanUtils.isTrue(line.getParentalAuthority()));
    }

    private Relationship getRelationship(LineNumberDto<FamilyCsvDto> familyCsv, ReportCsvDto report) {
        FamilyCsvDto data = familyCsv.getData();
        Relationship relationship = relationshipService.findByRelationCode(data.getRelationCode());
        if (relationship == null) {
            String message = String.format("Family %s identifier - The relationship link : %s does not exist.",
                    data.getExternalId(), data.getRelationCode());

            report.getErrors().add(ErrorLineCsvDto.builder()
                    .details(List.of(message))
                    .line(familyCsv.getLineNumber())
                    .build());
            log.warn(message);
            return null;
        }
        return relationship;
    }
}
