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
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.enums.UserStatus;
import com.docaposte.ase.exception.ProfileWihoutPermissionException;
import com.docaposte.ase.repository.DepartmentRepository;
import com.docaposte.ase.repository.ProfilePermissionRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.docaposte.ase.csv.dto.ErrorLineCsvDto;
import com.docaposte.ase.csv.dto.LineNumberDto;
import com.docaposte.ase.csv.dto.ParsingCsvResultDto;
import com.docaposte.ase.csv.dto.ProfessionalCsvDto;
import com.docaposte.ase.csv.dto.ReportCsvDto;
import com.docaposte.ase.exception.CsvValidationException;
import com.docaposte.ase.exception.EmailAlreadyUsedException;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.repository.PersonRepository;
import com.docaposte.ase.repository.ProfileRepository;
import com.docaposte.ase.service.NextcloudUpdateService;
import com.docaposte.ase.service.PersonService;
import com.docaposte.ase.service.ProfessionalService;
import com.docaposte.ase.service.UserService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CsvProfessionalService extends AbstractCsvService {

    private final ProfilePermissionRepository profilePermissionRepository;
    private final DepartmentRepository departmentRepository;
    private ProfessionalService professionalService;
    private ProfileRepository profileRepository;
    private NextcloudUpdateService nextcloudUpdateService;

    public CsvProfessionalService(
            PersonService personService,
            PersonRepository personRepository,
            TransactionTemplate transactionTemplate,
            UserService userService,
            ProfessionalService professionalService,
            ProfileRepository profileRepository,
            NextcloudUpdateService nextcloudUpdateService, ProfilePermissionRepository profilePermissionRepository, DepartmentRepository departmentRepository) {
        super(personService, personRepository, transactionTemplate, userService);
        this.professionalService = professionalService;
        this.profileRepository = profileRepository;
        this.nextcloudUpdateService = nextcloudUpdateService;
        this.profilePermissionRepository = profilePermissionRepository;
        this.departmentRepository = departmentRepository;
    }

    public void createOrUpdateProfessionals(ParsingCsvResultDto<LineNumberDto<ProfessionalCsvDto>> prosData,
            Department department,
            Executor threadPool) {
        AtomicInteger nbCreated = new AtomicInteger(0);
        AtomicInteger nbUpdated = new AtomicInteger(0);
        ReportCsvDto report = prosData.getReport();

        if (prosData.getData() != null) {
            ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
            List<String> occurrencesExternalId = getDuplicatesExternalId(prosData.getData());
            List<String> occurrencesEmail = getDuplicatesEmail(prosData.getData());

            prosData.getData().parallelStream().map(lineNumberCsv -> CompletableFuture.runAsync(() -> {
                try {
                    // Workaround to solve problem with classloader with parallelStream and Keycloak
                    // client
                    Thread.currentThread().setContextClassLoader(contextClassLoader);
                    ProfessionalCsvDto proCsv = lineNumberCsv.getData();

                    preProcessData(proCsv);

                    if (isDuplicate("identifiant_pro", occurrencesExternalId, lineNumberCsv, report,
                            ProfessionalCsvDto::getExternalId)) {
                        return;
                    }
                    if (StringUtils.isNotBlank(proCsv.getEmail())) {
                        if (isDuplicate("email", occurrencesEmail, lineNumberCsv, report, ProfessionalCsvDto::getEmail)) {
                            return;
                        }
                        if (!isEmailValid(proCsv.getEmail(), false, report, lineNumberCsv.getLineNumber())) {
                            return;
                        }
                    }

                    transactionTemplate.execute(status -> {
                        try {
                            Professional existingPro = professionalService
                                .findByExternalIdAndPersonDepartment(proCsv.getExternalId(), department);
                            // transactional code
                            log.info("Processing professional " + proCsv.getExternalId());
                            Profile profile = getProfile(lineNumberCsv);
                            if (existingPro == null) {
                                processNewProfessional(proCsv, department, profile);
                                nbCreated.incrementAndGet();
                            } else {
                                processExistingProfessional(existingPro, proCsv, profile);
                                nbUpdated.incrementAndGet();
                            }
                        } catch (CsvValidationException e) {
                            log.warn(e.getMessage());
                            handleError(report, lineNumberCsv.getLineNumber(), e.getMessage());
                            status.setRollbackOnly();
                        } catch (EmailAlreadyUsedException e) {
                            log.warn("Email already used by a user for professional " + proCsv.getExternalId());
                            handleError(report, lineNumberCsv.getLineNumber(), e.getMessage());
                            status.setRollbackOnly();
                        } catch (ProfileWihoutPermissionException profileException) {
                            log.error("Error while processing professional {} - Profile {} without permission", proCsv.getExternalId(), proCsv.getIdProfile());
                            handleError(report, lineNumberCsv.getLineNumber(), profileException.getMessage());
                            status.setRollbackOnly();
                        }catch (Exception e) {
                            log.error("Error while processing professional {}", proCsv.getExternalId(), e);
                            handleError(report, lineNumberCsv.getLineNumber(), e.getMessage());
                            status.setRollbackOnly();
                        }
                        return null;
                    });
                } catch (Exception e) {
                    log.error("Error while processing professional {}", lineNumberCsv.getData().getExternalId(), e);
                    handleError(report, lineNumberCsv.getLineNumber(), "Unexpected error processing professional");
                }
            }, threadPool)).forEach(CompletableFuture::join);
        }
        if (StringUtils.isEmpty(report.getMessage())) {
            report.setMessage(
                    report.getErrors().isEmpty() ? "File processed without error" : "Error while processing file");
        }
        report.setNbElementsCreated(nbCreated.get());
        report.setNbElementsUpdated(nbUpdated.get());
    }

    private void preProcessData(ProfessionalCsvDto proCsv) {
        //Set email to lowercase
        if (StringUtils.isNotBlank(proCsv.getEmail())) {
            proCsv.setEmail(proCsv.getEmail().toLowerCase().trim());
        }
    }

    public Profile getProfile(LineNumberDto<ProfessionalCsvDto> lineNumberCsv)
            throws CsvValidationException {
        ProfessionalCsvDto data = lineNumberCsv.getData();
        Profile profile = profileRepository.findByProfileIdExt(data.getIdProfile());
        if (profile == null || !isProfileAllowed(profile)) {
            String message = String.format("Professional %s identifier - The profil identifier %s is not valid.",
                    data.getExternalId(), data.getIdProfile());
            throw new CsvValidationException(message);
        }
        return profile;
    }

    private boolean isProfileAllowed(Profile profile) {
        EnumProfile code = EnumProfile.valueOf(profile.getProfileCode());
        return profile.isProfessional()
                && !profile.isAdmin()
                && code != EnumProfile.STRUCTURE_MANAGER
                && code != EnumProfile.UNIT_MANAGER
                && code != EnumProfile.COORDINATOR;
    }

    private List<String> getDuplicatesExternalId(List<LineNumberDto<ProfessionalCsvDto>> proCsvList) {
        List<ProfessionalCsvDto> list = proCsvList.stream().map(LineNumberDto::getData).toList();
        return getDuplicatesList(list, pro -> pro.getExternalId());
    }

    private List<String> getDuplicatesEmail(List<LineNumberDto<ProfessionalCsvDto>> proCsvList) {
        List<ProfessionalCsvDto> list = proCsvList.stream().map(LineNumberDto::getData).toList();
        return getDuplicatesList(list, pro -> pro.getEmail());
    }

    private void handleError(ReportCsvDto report, Long lineNumber, String errorMessage) {
        report.getErrors().add(ErrorLineCsvDto.builder().details(List.of(errorMessage)).line(lineNumber).build());
    }

    private void processExistingProfessional(Professional professional, ProfessionalCsvDto proCsv, Profile profile)
            throws KeycloakException, EmailAlreadyUsedException {
        if (StringUtils.isNotBlank(proCsv.getEmail())) {
            checkEmailAlreadyExists(proCsv.getEmail(), professional.getPerson(), professional.getDepartment());
        }

        // Update pro info
        String existingEmailAdress = professional.getPerson().getEmail();
        updateProfessionalInfo(professional, proCsv, profile);

        Department department = departmentRepository.getReferenceById(professional.getDepartment().getPermissionDepartementId());
        List<ProfilePermission> permissionsByDepartment = profilePermissionRepository.findAllByProfileAndDepartment(profile, department);
        User user = professional.getUser();

        if(permissionsByDepartment.isEmpty() && user.isStatusActive()) {
            log.info("User status changed to TO_LOCK");
            user.setStatus(UserStatus.TO_LOCK);
        }

        if (StringUtils.isNotBlank(proCsv.getEmail())) {
            user = professional.getUser();
            if (!StringUtils.equalsIgnoreCase(existingEmailAdress, proCsv.getEmail())) {
                // Email changed – the scheduler will sync with Keycloak asynchronously
                log.info("Email changed for professional {}, flagging for Keycloak sync via scheduler", professional.getId());
                professional.setNeedNextcloudUpdate(true);
                professionalService.save(professional);
            }
        }
    }

    private void updateProfessionalInfo(Professional pro, ProfessionalCsvDto proCsv, Profile profile) {
        log.info("Upading professional  {}", pro.getId());
        pro.updateFromCsv(proCsv);
        pro.getPerson().updateFromCsv(proCsv);
        updateProfile(pro, profile);
        professionalService.save(pro);
    }

    private void updateProfile(Professional pro, Profile profile) {
        Long currentProfileId = pro.getUser().getProfile().getId();
        if (!currentProfileId.equals(profile.getId())) {
            log.info("Professional {} changed profile from {} to {}", pro.getId(), currentProfileId, profile.getId());
            pro.getUser().setProfile(profile);
            userService.save(pro.getUser());
            nextcloudUpdateService.updateProChildren(pro.getId());
        }
    }

    private void processNewProfessional(ProfessionalCsvDto proCsv, Department department, Profile profile)
            throws KeycloakException, EmailAlreadyUsedException, ProfileWihoutPermissionException {
        if (StringUtils.isNotBlank(proCsv.getEmail())) {
            checkEmailAlreadyExists(proCsv.getEmail(), department);
        }

        Department departmentPerm = departmentRepository.getReferenceById(department.getPermissionDepartementId());
        List<ProfilePermission> permissionsByDepartment = profilePermissionRepository.findAllByProfileAndDepartment(profile, departmentPerm);

        if(permissionsByDepartment.isEmpty()) {
            throw new ProfileWihoutPermissionException(profile.getProfileCode());
        }else {
            professionalService.createProfessional(proCsv, profile, department, false);
        }
    }
}
