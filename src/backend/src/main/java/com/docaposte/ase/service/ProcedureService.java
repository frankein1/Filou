// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;

import com.docaposte.ase.dto.EventDto;
import com.docaposte.ase.dto.EventHomeDto;
import com.docaposte.ase.dto.ProcedureDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Procedure;
import com.docaposte.ase.repository.ProcedureRepository;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class ProcedureService {

    private final ChildService childService;
    private final ProcedureRepository procedureRepository;
    private final CategoriesService categoriesService;
    private final EventService eventService;

    @Transactional
    public List<String> createProcedure(@Valid ProcedureDto procedureDto, BindingResult bindingResult) {
        log.info("Creating procedure: {}", procedureDto.getProcedureTitle());

        List<String> errors = new ArrayList<>();

        // Check if there are validation errors
        if (bindingResult.hasErrors()) {
            for (ObjectError error : bindingResult.getAllErrors()) {
                errors.add(error.getDefaultMessage());
            }
            return errors;  // Return the list of errors
        }

        Procedure procedure = Procedure.builder()
                .child(childService.findByChildId(procedureDto.getChildId()))
                .procedureTitle(procedureDto.getProcedureTitle())
                .category(categoriesService.findByCategoriesId(procedureDto.getCategoryId()))
                .eventDescription(procedureDto.getEvent_description())
                .startDate(procedureDto.getStartDate())
                .endDate(procedureDto.getEndDate())
                .linkUrl(procedureDto.getLinkUrl())
                .isRequired(procedureDto.isRequired())
                .build();

        try {
            procedureRepository.save(procedure);

        } catch (Exception e){

            errors.add("An error occurred while saving the event: " + e.getMessage());
            return errors;
        }

        return errors;
    }

    public void updateProcedure(Long procedureId, EventDto event){
        log.info("Updating procedure : [procedureId : {}]", procedureId);
        Optional<Procedure> procedureOpt = procedureRepository.findByProcedureId(procedureId);

        if(procedureOpt.isPresent()){

            Procedure procedure = procedureOpt.get();
            procedure.setCategory(categoriesService.getById(event.getCategoryId()));
            procedure.setProcedureTitle(event.getName());
            procedure.setRequired(event.getMandatory());
            procedure.setEventDescription(event.getComment());
            procedure.setStartDate(event.getStartDate());
            procedure.setEndDate(event.getEndDate());
            procedure.setLinkUrl(event.getLinkUrl());
            procedureRepository.save(procedure);
        }
    }

    public void deleteProcedure(Long procedureId) {
        log.info("Deleting procedure : [prodcedureId : {}]", procedureId);
        procedureRepository.findByProcedureId(procedureId).ifPresent(procedureRepository::delete);
    }

    public List<EventHomeDto> listLastTwoProcedure(Long childID) {

        Child child = childService.findByChildId(childID);

        List<Procedure> procedureList = procedureRepository.findAllByChild(child);
        procedureList = procedureList.stream()
                .filter(procedure -> procedure.getStartDate().isAfter(LocalDate.now()))
                .sorted(Comparator.comparing(Procedure::getStartDate))
                .toList();

        return procedureList.stream()
                .limit(2)
                .map(element -> {
                    Integer day = element.getStartDate().getDayOfMonth();
                    DateTimeFormatter frenchFormatter = DateTimeFormatter.ofPattern("MMMM", Locale.FRENCH);
                    String month = element.getStartDate().format(frenchFormatter);
                    String capitalizedMonth = month.substring(0, 1).toUpperCase() + month.substring(1).toLowerCase();
                    return new EventHomeDto(day, capitalizedMonth, eventService.buildDateMessage(element.getStartDate(), element.getEndDate())
                            , element.getProcedureTitle(), element.getCategory().getCategoriesLabel());
                })
                .collect(Collectors.toList());
    }
}
