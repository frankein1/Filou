// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.docaposte.ase.entity.*;
import com.docaposte.ase.repository.ProfessionalRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.docaposte.ase.csv.dto.ErrorLineCsvDto;
import com.docaposte.ase.csv.dto.LineNumberDto;
import com.docaposte.ase.csv.dto.ParsingCsvResultDto;
import com.docaposte.ase.csv.dto.PlacementCsvDto;
import com.docaposte.ase.csv.dto.ReportCsvDto;
import com.docaposte.ase.enums.EnumPlacement;
import com.docaposte.ase.repository.CategoriesRepository;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.PersonRepository;
import com.docaposte.ase.service.PersonService;
import com.docaposte.ase.service.PlacementService;
import com.docaposte.ase.service.UserService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CsvPlacementService extends AbstractCsvService {

    private ChildRepository childRepository;
    private CategoriesRepository categoriesRepository;
    private PlacementService placementService;
    private ProfessionalRepository professionalRepository;

    public CsvPlacementService(
            PersonService personService,
            PersonRepository personRepository,
            TransactionTemplate transactionTemplate,
            UserService userService,
            ChildRepository childRepository,
            CategoriesRepository categoriesRepository,
            PlacementService placementService,
            ProfessionalRepository professionalRepository) {
        super(personService, personRepository, transactionTemplate, userService);
        this.childRepository = childRepository;
        this.categoriesRepository = categoriesRepository;
        this.placementService = placementService;
        this.professionalRepository = professionalRepository;
    }

    @Transactional
    public void createOrUpdatePlacement(ParsingCsvResultDto<LineNumberDto<PlacementCsvDto>> result, Department department) {
        int nbPlacementCreated = 0;
        int nbPlacementUpdated = 0;
        ReportCsvDto report = result.getReport();

        // Preload all data for this department into maps to avoid N+1 queries
        Map<String, Child> childrenByExternalId = childRepository.findAllByPersonDepartment(department)
                .stream()
                .collect(Collectors.toMap(Child::getExternalId, Function.identity()));

        Map<Long, Categories> categoriesById = categoriesRepository.findAll()
                .stream()
                .collect(Collectors.toMap(Categories::getCategoriesId, Function.identity()));

        Map<String, Placement> placementsByIdPlacement = placementService.findAllByDepartment(department)
                .stream()
                .collect(Collectors.toMap(Placement::getIdPlacement, Function.identity()));

        Map<String, Professional> professionalsByExternalId = professionalRepository.findAllByDepartment(department)
                .stream()
                .collect(Collectors.toMap(Professional::getExternalId, Function.identity()));

        if (result.getData() != null) {
            for (LineNumberDto<PlacementCsvDto> data : result.getData()) {
                PlacementCsvDto placementCsv = data.getData();

                try {
                    Child child = childrenByExternalId.get(placementCsv.getChildExternalId());
                    if (child == null) {
                        String message = String.format("Invalid event data, child id is unknown : %s", placementCsv.getChildExternalId());
                        log.warn(message);
                        report.getErrors().add(ErrorLineCsvDto.builder()
                                .details(List.of(message))
                                .line(data.getLineNumber())
                                .build());
                        continue;
                    }

                    Categories categories = placementCsv.getCategoryId() != null
                            ? categoriesById.get(placementCsv.getCategoryId())
                            : null;
                    if (categories != null && !EnumPlacement.contains(categories.getCategoriesType())) {
                        String message = "Invalid event data, type_event is not supported. Please provide a supported type_event";
                        log.warn(message);
                        report.getErrors().add(ErrorLineCsvDto.builder()
                                .details(List.of(message))
                                .line(data.getLineNumber())
                                .build());
                        continue;
                    }

                    Placement placement = placementsByIdPlacement.get(placementCsv.getPlacementId());
                    if (placement == null) {
                        try {
                            placementService.createPlacement(placementCsv, categories, department, child);
                            nbPlacementCreated++;
                        } catch (Exception e) {
                            log.error("Error while creating placement {}", placementCsv.getPlacementId(), e);
                        }
                    } else {
                        try {
                            if (hasPlacementChanged(placementCsv, placement)) {
                                Professional pro = placementCsv.getProfessionalId() == null ?
                                        null : professionalsByExternalId.get(placementCsv.getProfessionalId());
                                placementService.updatePlacement(placementCsv, placement, department, pro);
                                log.info("Updating placement " + placementCsv.getPlacementId());
                                nbPlacementUpdated++;
                            } else {
                                log.debug("Placement {} unchanged, skipping update", placementCsv.getPlacementId());
                            }
                        } catch (Exception e) {
                            log.error("Error while updating placement {}", placementCsv.getPlacementId(), e);
                        }
                    }
                } catch (Exception e) {
                    log.error("Error while creating placement {}", placementCsv.getPlacementId(), e);
                }
            }
        }
        if (StringUtils.isEmpty(report.getMessage())) {
            report.setMessage(report.getErrors().isEmpty() ? "File processed without error" : "Error while processing file");
        }
        report.setNbElementsCreated(nbPlacementCreated);
        report.setNbElementsUpdated(nbPlacementUpdated);
        report.getErrors().forEach(e -> log.error("Error processing CSV file " + e.getDetails()));
    }

    /**
     * Returns true if any relevant field from the DTO differs from the stored placement.
     */
    private boolean hasPlacementChanged(PlacementCsvDto dto, Placement placement) {
        return !Objects.equals(dto.getPlacementName(), placement.getPlacementName())
                || !Objects.equals(dto.getTypeOfSupport(), placement.getTypeOfSupport())
                || !Objects.equals(dto.getPlacementDetail(), placement.getPlacementDetail())
                || !Objects.equals(dto.getPlacementDescription(), placement.getPlacementDescription())
                || !Objects.equals(dto.getPlacementStartDate(), placement.getPlacementStartDate())
                || !Objects.equals(dto.getPlacementEndDate(), placement.getPlacementEndDate())
                || !Objects.equals(dto.getProfessionalId(),
                placement.getProfessional() != null ? placement.getProfessional().getExternalId() : null)
                || !Objects.equals(dto.getStructureId(),
                placement.getStructure() != null ? placement.getStructure().getExternalId() : null);
    }
}
