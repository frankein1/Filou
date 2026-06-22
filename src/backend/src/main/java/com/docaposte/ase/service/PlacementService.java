// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.docaposte.ase.csv.dto.PlacementCsvDto;
import com.docaposte.ase.entity.Categories;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Placement;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.Structure;
import com.docaposte.ase.repository.PlacementRepository;
import com.docaposte.ase.repository.ProfessionalRepository;
import com.docaposte.ase.repository.StructureRepository;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class PlacementService {

    private final ProfessionalRepository professionalRepository;
    private final StructureRepository structureRepository;
    private PlacementRepository placementRepository;

    public void createPlacement(Placement event){
        placementRepository.save(event);
    }

    public List<Placement> findAllByChildAndPlacementStartDateGreaterThanEqual(Child child, LocalDate startDate){
        return placementRepository.findAllByChildAndPlacementStartDateGreaterThanEqual(child, startDate);
    }

    public List<Placement> findAllByChildAndPlacementEndDateLessThanEqual(Child child, LocalDate endDate){
        return placementRepository.findAllByChildAndPlacementEndDateLessThanEqual(child, endDate);
    }

    public List<Placement> findAllByChildAndPlacementStartDateGreaterThanEqualAndPlacementEndDateLessThanEqual(Child child,
                                                                                                               LocalDate startDate, LocalDate endDate){
        return placementRepository.findAllByChildAndPlacementStartDateGreaterThanEqualAndPlacementEndDateLessThanEqual(child, startDate, endDate);
    }

    public void createPlacement(PlacementCsvDto placementCsvDto , Categories categories, Department department, Child child) {
        Professional pro = null;
        if (placementCsvDto.getProfessionalId() != null) {
            pro = professionalRepository.findByExternalIdIsNotNullAndExternalIdAndPersonDepartment(placementCsvDto.getProfessionalId(), department);
        }
        Structure structure = null;
        if (placementCsvDto.getStructureId() != null) {
            structure = structureRepository.findByExternalIdAndDepartment(placementCsvDto.getStructureId(), department);
        }
        placementRepository.save(Placement.builder()
                .child(child)
                .categories(categories)
                .idPlacement(placementCsvDto.getPlacementId())
                .department(department)
                .placementName(placementCsvDto.getPlacementName())
                .typeOfSupport(placementCsvDto.getTypeOfSupport())
                .placementDetail(placementCsvDto.getPlacementDetail())
                .placementDescription(placementCsvDto.getPlacementDescription())
                .placementStartDate(placementCsvDto.getPlacementStartDate())
                .placementEndDate(placementCsvDto.getPlacementEndDate())
                .professional(pro)
                .structure(structure)
                .sourceDepartment(true)
                .createdDate(Instant.now())
                .updatedDate(null)
                .build());
    }

    public void updatePlacement(Placement event){
        placementRepository.save(event);
    }

    public void updatePlacement(PlacementCsvDto eventDto , Placement event, Department department, Professional professional){
        event.setPlacementEndDate(eventDto.getPlacementEndDate());
        event.setPlacementStartDate(eventDto.getPlacementStartDate());
        event.setPlacementDetail(eventDto.getPlacementDetail());
        event.setPlacementDescription(eventDto.getPlacementDescription());
        event.setPlacementName(eventDto.getPlacementName());
        event.setUpdatedDate(Instant.now());
        event.setProfessional(professional);
        placementRepository.save(event);
    }

    public Placement findByChildAndCategoriesAndPlacementStartDate(Child child, Categories category, LocalDate startDate){
        return placementRepository.findByChildAndCategoriesAndPlacementStartDate(child, category, startDate);
    }

    public List<Placement> findAllByChild(Child child){
        return placementRepository.findAllByChild(child);
    }

    public boolean isInProgressEvent(Placement placement) {

        if (placement.getPlacementEndDate() != null) {
            if ((placement.getPlacementStartDate().isEqual(LocalDate.now()) ||
                    placement.getPlacementStartDate().isAfter(LocalDate.now()))
                    && placement.getPlacementStartDate().isBefore(placement.getPlacementEndDate())) {
                return true;
            } else return placement.getPlacementStartDate().isBefore(LocalDate.now())
                    && placement.getPlacementStartDate().isBefore(placement.getPlacementEndDate())
                    && placement.getPlacementEndDate().isAfter(LocalDate.now());
        } else {
            return placement.getPlacementStartDate().isEqual(LocalDate.now()) ||
                    placement.getPlacementStartDate().isBefore(LocalDate.now());
        }
    }

    public Placement findByIdPlacementAndDepartment(String placementId, Department department) {
        return placementRepository.findByIdPlacementAndDepartment(placementId, department);
    }

    public List<Placement> findAllByDepartment(Department department) {
        return placementRepository.findAllByDepartment(department);
    }
}