// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.docaposte.ase.manager.StructureManager;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.docaposte.ase.csv.dto.ErrorLineCsvDto;
import com.docaposte.ase.csv.dto.LineNumberDto;
import com.docaposte.ase.csv.dto.MappingCsvDto;
import com.docaposte.ase.csv.dto.ParsingCsvResultDto;
import com.docaposte.ase.csv.dto.ReportCsvDto;
import com.docaposte.ase.dto.ChildMappingDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.ChildFamily;
import com.docaposte.ase.entity.ChildProfessional;
import com.docaposte.ase.entity.ChildStructure;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Family;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.Structure;
import com.docaposte.ase.enums.EnumCsvMappingType;
import com.docaposte.ase.repository.FamilyRepository;
import com.docaposte.ase.repository.PersonRepository;
import com.docaposte.ase.service.ChildFamilyService;
import com.docaposte.ase.service.ChildProfessionalService;
import com.docaposte.ase.service.ChildService;
import com.docaposte.ase.service.ChildStructureService;
import com.docaposte.ase.service.PersonService;
import com.docaposte.ase.service.ProfessionalService;
import com.docaposte.ase.service.StructureService;
import com.docaposte.ase.service.UserService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CsvMappingService extends AbstractCsvService {

    private ChildService childService;
    private FamilyRepository familyRepository;
    private ChildFamilyService childFamilyService;
    private ProfessionalService professionalService;
    private ChildProfessionalService childProfessionalService;
    private StructureService structureService;
    private ChildStructureService childStructureService;
    private StructureManager structureManager;

    public CsvMappingService(
            PersonService personService,
            PersonRepository personRepository,
            TransactionTemplate transactionTemplate,
            UserService userService,
            ChildService childService,
            FamilyRepository familyRepository,
            ProfessionalService professionalService,
            ChildFamilyService childFamilyService,
            ChildStructureService childStructureService,
            StructureManager structureManager,
            StructureService structureService,
            ChildProfessionalService childProfessionalService) {
        super(personService, personRepository, transactionTemplate, userService);
        this.childService = childService;
        this.familyRepository = familyRepository;
        this.childFamilyService = childFamilyService;
        this.professionalService = professionalService;
        this.childProfessionalService = childProfessionalService;
        this.structureService = structureService;
        this.childStructureService = childStructureService;
        this.structureManager = structureManager;
    }

    @Transactional
    public void createOrUpdateMapping(String fileName, ParsingCsvResultDto<LineNumberDto<MappingCsvDto>> result, Department department) {
        AtomicInteger nbMappingCreated = new AtomicInteger(0);

        List<ChildMappingDto> existingMappingsFromDatabase = getExistingMappingFromDatabase(department);

        // Preload all data for this department into maps to avoid N+1 queries
        Map<String, Child> childrenByExternalId = childService.findAllByPersonDepartment(department)
                .stream()
                .collect(Collectors.toMap(Child::getExternalId, Function.identity()));

        Map<String, Family> familiesByExternalId = familyRepository.findAllByExternalIdIsNotNullAndPersonDepartment(department)
                .stream()
                .collect(Collectors.toMap(Family::getExternalId, Function.identity()));

        Map<String, Professional> professionalsByExternalId = professionalService.findAllByPersonDepartment(department)
                .stream()
                .collect(Collectors.toMap(Professional::getExternalId, Function.identity()));

        // key: "childId_familyId"
        Map<String, ChildFamily> childFamilyByKey = new HashMap<>();
        childFamilyService.findAllByChildDepartment(department)
                .forEach(cf -> childFamilyByKey.put(childFamilyKey(cf.getChildId(), cf.getFamilyId()), cf));

        // key: "childId_professionalId"
        Map<String, ChildProfessional> childProfByKey = new HashMap<>();
        childProfessionalService.findAllByChildDepartment(department)
                .forEach(cp -> childProfByKey.put(childProfKey(cp.getChildId(), cp.getProfessionalId()), cp));

        ReportCsvDto report = result.getReport();
        if (result.getData() != null) {
            result.getData().stream().forEach(lineNumberDto -> {
                log.info("Processing mapping " + lineNumberDto.getData().getChildExternalId());
                try {
                    Child child = childrenByExternalId.get(lineNumberDto.getData().getChildExternalId());

                    if (child != null) {
                        child.setNeedNextcloudUpdate(true);
                        childService.save(child);
                    }

                    MappingCsvDto mappingCsv = lineNumberDto.getData();
                    EnumCsvMappingType type = EnumCsvMappingType.fromValue(lineNumberDto.getData().getType());

                    //Remove from list to keep the ones to delete at the end
                    existingMappingsFromDatabase.remove(mappingCsv.toChildMapping());

                    switch (type) {
                        case EnumCsvMappingType.FAMILY:
                            Family family = familiesByExternalId.get(mappingCsv.getActorExternalId());
                            if (child == null || family == null) {
                                String message = String.format("Mapping cannot be performed because one of the objects (Child %s or Family %s) is not found.",
                                        mappingCsv.getChildExternalId(), mappingCsv.getActorExternalId());
                                report.getErrors().add(ErrorLineCsvDto.builder().details(List.of(message)).line(lineNumberDto.getLineNumber()).build());
                                log.warn(message);
                            } else {
                                String key = childFamilyKey(child.getChildId(), family.getFamilyId());
                                ChildFamily childFamily = childFamilyByKey.get(key);

                                if (childFamily == null) {
                                    try {
                                        childFamily = new ChildFamily(child.getChildId(), family.getFamilyId());
                                        childFamily.createFromCsv(mappingCsv);
                                        childFamilyService.createChildFamily(childFamily);
                                        childFamilyByKey.put(key, childFamily);
                                        child.setNeedNextcloudUpdate(true);
                                        nbMappingCreated.incrementAndGet();
                                    } catch (Exception e) {
                                        log.error("Error while creating ChildFamily {} , {}", child.getChildId(), family.getFamilyId(), e);
                                    }
                                } else {
                                    childFamily.updateFromCsv(mappingCsv);
                                    childFamilyService.updateChildFamily(childFamily);
                                }
                            }
                            break;
                        case EnumCsvMappingType.PROFESSIONAL:
                            Professional professional = professionalsByExternalId.get(mappingCsv.getActorExternalId());
                            if (child == null || professional == null) {
                                String message =
                                        String.format("Mapping cannot be performed because one of the objects (Child %s or Professional %s) is not found.",
                                                mappingCsv.getChildExternalId(), mappingCsv.getActorExternalId());
                                report.getErrors().add(ErrorLineCsvDto.builder().details(List.of(message)).line(lineNumberDto.getLineNumber()).build());
                                log.warn(message);
                            } else {
                                String key = childProfKey(child.getChildId(), professional.getId());
                                ChildProfessional childPro = childProfByKey.get(key);

                                if (childPro == null) {
                                    try {
                                        childPro = new ChildProfessional(child.getChildId(), professional.getId(), true);
                                        childProfessionalService.createChildPro(childPro);
                                        childProfByKey.put(key, childPro);
                                        child.setNeedNextcloudUpdate(true);
                                        nbMappingCreated.incrementAndGet();
                                    } catch (Exception e) {
                                        log.error("Error while creating ChildPro {} , {}", child.getChildId(), professional.getId(), e);
                                    }
                                }
                            }
                            break;
                        case EnumCsvMappingType.STRUCTURE:
                            Structure structure = structureService.findByStructureIdAndDepartment(mappingCsv.getActorExternalId(), department);
                            if (child == null || structure == null) {
                                String message =
                                        String.format("Mapping cannot be performed because one of the objects (Child %s or Structure %s) is not found.",
                                                mappingCsv.getChildExternalId(), mappingCsv.getActorExternalId());

                                report.getErrors().add(ErrorLineCsvDto.builder().details(List.of(message)).line(lineNumberDto.getLineNumber()).build());
                                log.warn(message);
                            } else {

                                ChildStructure childStructure = childStructureService.findByChildIdAndStructureId(child.getChildId(), structure.getId());

                                if (childStructure == null) {
                                    try {
                                        childStructure = new ChildStructure(child.getChildId(), structure.getId());
                                        childStructure.updateFromCsv();
                                        childStructureService.createChildStructure(childStructure);
                                        structureManager.assignChildToManagers(child, structure);
                                        nbMappingCreated.incrementAndGet();
                                    } catch (Exception e) {
                                        log.error("Error while creating ChildStructure {} , {}", child.getChildId(), structure.getId(), e);
                                    }
                                }
                            }
                            break;

                        default:
                    }
                } catch (Exception e) {
                    log.error("Error while processing mapping {}", lineNumberDto.getData().getChildExternalId(), e);
                }
            });

            removeMissingMappings(existingMappingsFromDatabase, department);
        }
        if (StringUtils.isEmpty(report.getMessage())) {
            report.setMessage(report.getErrors().isEmpty() ? "File processed without error" : "Error while processing file");
        }
        report.setNbElementsCreated(nbMappingCreated.get());
        report.setNbElementsUpdated(existingMappingsFromDatabase.size());
    }

    private static String childFamilyKey(Long childId, Long familyId) {
        return childId + "_" + familyId;
    }

    private static String childProfKey(Long childId, Long professionalId) {
        return childId + "_" + professionalId;
    }

    private void removeMissingMappings(List<ChildMappingDto> existingMappingsFromDatabase, Department department) {
        childFamilyService.deleteMappings(department, filterMappingByType(existingMappingsFromDatabase, EnumCsvMappingType.FAMILY));
        childProfessionalService.deleteMappings(department, filterMappingByType(existingMappingsFromDatabase, EnumCsvMappingType.PROFESSIONAL));

        //For ChildStructure, we also need to delete relation between child and professional related to the structure
        List<ChildStructure> childStructuresToDelete =
                childStructureService.getMappings(department, filterMappingByType(existingMappingsFromDatabase, EnumCsvMappingType.STRUCTURE));
        childStructuresToDelete.forEach(childStructureService::delete);
        childStructuresToDelete.forEach(childProfessionalService::deleteFromChildStructure);
    }

    private List<ChildMappingDto> filterMappingByType(List<ChildMappingDto> existingMappingsFromDatabase, EnumCsvMappingType type) {
        return existingMappingsFromDatabase.stream()
                .filter(mapping -> type == mapping.getType())
                .toList();
    }

    private List<ChildMappingDto> getExistingMappingFromDatabase(Department department) {
        List<ChildMappingDto> mappingList = childFamilyService.findAllBySourceDepartmentAndChildDepartment(true, department)
                .stream()
                .map(ChildFamily::toChildMapping)
                .collect(Collectors.toList());

        mappingList.addAll(childProfessionalService.findAllBySourceDepartmentAndChildDepartment(true, department)
                .stream()
                .map(ChildProfessional::toChildMapping)
                .toList());

        mappingList.addAll(childStructureService.findAllBySourceDepartmentAndChildDepartment(true, department)
                .stream()
                .map(ChildStructure::toChildMapping)
                .toList());

        return mappingList;
    }
}

