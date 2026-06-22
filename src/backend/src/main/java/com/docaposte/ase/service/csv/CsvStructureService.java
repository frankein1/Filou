// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

import com.docaposte.ase.enums.EnumStructureType;
import com.docaposte.ase.manager.StructureManager;
import com.docaposte.ase.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.docaposte.ase.csv.dto.ErrorLineCsvDto;
import com.docaposte.ase.csv.dto.LineNumberDto;
import com.docaposte.ase.csv.dto.ParsingCsvResultDto;
import com.docaposte.ase.csv.dto.ReportCsvDto;
import com.docaposte.ase.csv.dto.StructureCsvDto;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Person;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.ProfessionalStructure;
import com.docaposte.ase.entity.Structure;
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.exception.EmailAlreadyUsedException;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.repository.PersonRepository;
import com.docaposte.ase.repository.ProfessionalStructureRepository;
import com.docaposte.ase.repository.StructureRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CsvStructureService extends AbstractCsvService {

    private ProfessionalService professionalService;
    private ProfessionalStructureRepository professionalStructureRepository;
    private ProfessionalStructureService professionalStructureService;
    private StructureRepository structureRepository;
    private StructureManager structureManager;
    private StructureService structureService;

    public CsvStructureService(
            PersonService personService,
            PersonRepository personRepository,
            TransactionTemplate transactionTemplate,
            UserService userService,
            ProfessionalService professionalService,
            StructureRepository structureRepository,
            ProfessionalStructureService professionalStructureService,
            ProfessionalStructureRepository professionalStructureRepository,
            StructureService structureService,
            StructureManager structureManager) {
        super(personService, personRepository, transactionTemplate, userService);
        this.professionalService = professionalService;
        this.structureRepository = structureRepository;
        this.professionalStructureRepository = professionalStructureRepository;
        this.structureService = structureService;
        this.structureManager = structureManager;
        this.professionalStructureService = professionalStructureService;
    }

    public void createOrUpdateStructure(ParsingCsvResultDto<LineNumberDto<StructureCsvDto>> structureData,
                                        Department department) {
        AtomicInteger nbCreated = new AtomicInteger(0);
        AtomicInteger nbUpdated = new AtomicInteger(0);
        ReportCsvDto report = structureData.getReport();

        if (structureData.getData() != null) {
            List<String> occurrencesExternalId = getDuplicatesExternalId(structureData.getData());

            structureData.getData().stream().forEach(lineNumberCsv -> {
                try {
                    StructureCsvDto structureCsv = lineNumberCsv.getData();

                    if (isDuplicate("id_structure", occurrencesExternalId, lineNumberCsv, report, StructureCsvDto::getExternalId)) {
                        return;
                    }
                    if (StringUtils.isNotBlank(structureCsv.getEmail()) &&
                            !isEmailValid(structureCsv.getEmail(), true, report, lineNumberCsv.getLineNumber())) {
                        return;
                    }

                    preProcessData(structureCsv);

                    transactionTemplate.execute(status -> {
                        // transactional code
                        try {
                            Structure existingStructure = structureRepository
                                    .findByExternalIdAndDepartment(structureCsv.getExternalId(), department);
                            log.info("Processing structure " + structureCsv.getExternalId());
                            if (existingStructure == null) {
                                existingStructure = processNewStructure(structureCsv, department);
                                nbCreated.incrementAndGet();
                            } else {
                                updateStructureInfo(existingStructure, structureCsv, department);
                                nbUpdated.incrementAndGet();
                            }
                            //Create and associate structure manager if needed
                            processStructureManager(existingStructure, lineNumberCsv, department);
                        } catch (EmailAlreadyUsedException e) {
                            log.warn("Email already used by a user for structure " + structureCsv.getExternalId());
                            handleError(report, lineNumberCsv.getLineNumber(), e.getMessage());
                            status.setRollbackOnly();
                        } catch (KeycloakException e) {
                            log.error("KeycloakException while processing structure {}", structureCsv.getExternalId(), e);
                            handleError(report, lineNumberCsv.getLineNumber(), e.getMessage());
                            status.setRollbackOnly();
                        } catch (Exception e) {
                            log.error("Error while processing structure {}", structureCsv.getExternalId(), e);
                            handleError(report, lineNumberCsv.getLineNumber(), e.getMessage());
                            status.setRollbackOnly();
                        }
                        return null;
                    });
                } catch (Exception e) {
                    log.error("Error while processing structure {}", lineNumberCsv.getData().getExternalId(), e);
                    handleError(report, lineNumberCsv.getLineNumber(), "Unexpected error processing structure");
                }
            });
        }
        if (StringUtils.isEmpty(report.getMessage())) {
            report.setMessage(
                    report.getErrors().isEmpty() ? "File processed without error" : "Error while processing file");
        }
        report.setNbElementsCreated(nbCreated.get());
        report.setNbElementsUpdated(nbUpdated.get());
    }

    private void preProcessData(StructureCsvDto proCsv) {
        //Set email to lowercase
        if (StringUtils.isNotBlank(proCsv.getEmail())) {
            proCsv.setEmail(proCsv.getEmail().toLowerCase().trim());
        }
    }

    private void processStructureManager(Structure structure, LineNumberDto<StructureCsvDto> lineNumberCsv, Department department)
            throws EmailAlreadyUsedException, KeycloakException {
        StructureCsvDto structureCsv = lineNumberCsv.getData();
        Professional pro = null;
        if (StringUtils.isNoneBlank(
                structureCsv.getEmail(),
                structureCsv.getFirstName(),
                structureCsv.getLastName())) {
            Optional<Professional> professionalOpt = professionalService.findByPersonEmailAndPersonDepartment(structureCsv.getEmail(), department);
            if (professionalOpt.isPresent()) {
                pro = professionalOpt.get();
                updateStructureManager(professionalOpt.get(), structure, structureCsv);
            } else {
                checkEmailAlreadyExists(structureCsv.getEmail(), department);
                pro = createProAndAssignToStructure(structure, structureCsv);
            }
        }
        removeManagersWithoutRights(structure, pro);
    }

    private void removeManagersWithoutRights(Structure structure, Professional pro) {
        structureManager.removeManagersWithoutRights(structure, pro);
    }

    private void updateStructureManager(Professional pro, Structure structure, StructureCsvDto structureCsv) {
        structureManager.checkStructurePermission(pro);
        assignProAndStructureIfNeeded(pro, structure);
        updateProfessionalInfo(pro, structureCsv);
        //Check Units
        List<Structure> units = structureService.getByParentStructureId(structure.getId());
        units.forEach(unit -> {
            assignProAndStructureIfNeeded(pro, unit);
        });
    }

    private void assignProAndStructureIfNeeded(Professional pro, Structure structure) {
        ProfessionalStructure proStructure = professionalStructureRepository
                .findByStructureIdAndProfessionalId(structure.getId(), pro.getId());
        if (proStructure == null) {
            //Professional already exists but not associated with the structure
            professionalStructureService.assignProfessionalWithStructure(structure, pro, true);
            structureManager.assignChildrenToManager(structure, pro, false);
        } else {
            proStructure.setManageRight(true);
            proStructure.setSourceDepartment(true);
        }
    }

    private Professional createProAndAssignToStructure(Structure structure, StructureCsvDto structureCsv) throws KeycloakException {
        Professional pro = professionalService.createProForStructure(
                structure,
                structureCsv.getEmail(),
                structureCsv.getFirstName(),
                structureCsv.getLastName(),
                EnumProfile.STRUCTURE_MANAGER,
                structureCsv.getCity(),
                true, false);
        professionalStructureService.assignProfessionalWithStructure(structure, pro, true);
        structureManager.assignChildrenToManager(structure, pro, false);
        if (structure.getType() == EnumStructureType.STRUCTURE) {
            //Repeat for sub units
            structureService.getByParentStructureId(structure.getId())
                    .stream()
                    .filter(unit -> unit.getType() == EnumStructureType.UNIT)
                    .forEach(unit -> {
                        professionalStructureService.assignProfessionalWithStructure(unit, pro, true);
                        structureManager.assignChildrenToManager(unit, pro, false);
                    });
        }
        return pro;
    }

    private void updateProfessionalInfo(Professional pro, StructureCsvDto structureCsv) {
        Person person = pro.getPerson();
        person.setFirstName(structureCsv.getFirstName());
        person.setLastName(structureCsv.getLastName());
        personRepository.save(person);
    }

    private List<String> getDuplicatesExternalId(List<LineNumberDto<StructureCsvDto>> csvList) {
        List<StructureCsvDto> list = csvList.stream().map(LineNumberDto::getData).toList();
        return getDuplicatesList(list, pro -> pro.getExternalId());
    }

    private void handleError(ReportCsvDto report, Long lineNumber, String errorMessage) {
        report.getErrors().add(ErrorLineCsvDto.builder().details(List.of(errorMessage)).line(lineNumber).build());
    }

    private void updateStructureInfo(Structure structure, StructureCsvDto structureCsv, Department department) {
        log.info("Upading structure  {}", structure.getExternalId());
        structure.updateFromCsv(structureCsv, department);
        structure.setUpdatedDate(Instant.now());
        structureRepository.save(structure);
    }

    private Structure processNewStructure(StructureCsvDto structureCsv, Department department)
            throws KeycloakException, EmailAlreadyUsedException {
        log.info("Creating structure  {}", structureCsv.getExternalId());
        Structure structure = new Structure();
        structure.setExternalId((structureCsv.getExternalId()));
        structure.setCreatedDate(Instant.now());
        structure.updateFromCsv(structureCsv, department);
        return structureRepository.save(structure);
    }
}
