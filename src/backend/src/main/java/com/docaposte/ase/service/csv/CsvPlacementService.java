// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.docaposte.ase.csv.dto.ErrorLineCsvDto;
import com.docaposte.ase.csv.dto.LineNumberDto;
import com.docaposte.ase.csv.dto.ParsingCsvResultDto;
import com.docaposte.ase.csv.dto.PlacementCsvDto;
import com.docaposte.ase.csv.dto.ReportCsvDto;
import com.docaposte.ase.entity.Categories;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Placement;
import com.docaposte.ase.enums.EnumPlacement;
import com.docaposte.ase.repository.CategoriesRepository;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.PersonRepository;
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

    public CsvPlacementService(
            PersonRepository personRepository,
            TransactionTemplate transactionTemplate,
            UserService userService,
            ChildRepository childRepository,
            CategoriesRepository categoriesRepository,
            PlacementService placementService) {
        super(personRepository, transactionTemplate, userService);
        this.childRepository = childRepository;
        this.categoriesRepository = categoriesRepository;
        this.placementService = placementService;
    }

    @Transactional
    public void createOrUpdatePlacement(ParsingCsvResultDto<LineNumberDto<PlacementCsvDto>> result, Department
            department) {
        int nbPlacementCreated = 0;
        int nbPlacementUpdated = 0;
        ReportCsvDto report = result.getReport();
        if (result.getData() != null) {
            for (LineNumberDto<PlacementCsvDto> data : result.getData()) {
                PlacementCsvDto placementCsv = data.getData();
                log.info("Processing placement " + placementCsv.getPlacementId());
                try {
                    Child child = childRepository.findByExternalIdAndPersonDepartment(placementCsv.getChildExternalId(), department);
                    if (child == null) {
                        String message = String.format("Invalid event data, child id is unknown : %s", placementCsv.getChildExternalId());
                        log.warn(message);
                        report.getErrors().add(ErrorLineCsvDto.builder()
                                .details(List.of(message))
                                .line(data.getLineNumber())
                                .build());
                        continue;
                    }
                    Categories categories = categoriesRepository.findByCategoriesId(placementCsv.getCategoryId());
                    if (categories != null && !EnumPlacement.contains(categories.getCategoriesType())) {
                        String message = "Invalid event data, type_event is not supported. Please provide a supported type_event";
                        log.warn(message);
                        report.getErrors().add(ErrorLineCsvDto.builder()
                                .details(List.of(message))
                                .line(data.getLineNumber())
                                .build());
                        continue;
                    }
                    Placement placement = placementService.findByIdPlacementAndDepartment(placementCsv.getPlacementId(), department);
                    if (placement == null) {
                        try {
                            placementService.createPlacement(placementCsv, categories, department, child);
                            nbPlacementCreated++;
                        } catch (Exception e) {
                            log.error("Error while creating placement {}", placementCsv.getPlacementId(), e);
                        }
                    } else {
                        try {
                            placementService.updatePlacement(placementCsv, placement, department);
                            nbPlacementUpdated++;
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
}
