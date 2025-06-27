// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.EducationDataDto;
import com.docaposte.ase.dto.EventDto;
import com.docaposte.ase.dto.EventsRequestDto;
import com.docaposte.ase.dto.getevents.EventResponseDto;
import com.docaposte.ase.dto.getevents.EventTypeProcedureDto;
import com.docaposte.ase.dto.getevents.EventsByAgeDto;
import com.docaposte.ase.dto.getevents.ProcessRespDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Education;
import com.docaposte.ase.entity.Event;
import com.docaposte.ase.entity.Placement;
import com.docaposte.ase.entity.Procedure;
import com.docaposte.ase.entity.Structure;
import com.docaposte.ase.enums.EnumTypeEvent;
import com.docaposte.ase.repository.EventRepository;
import com.docaposte.ase.repository.ProcedureRepository;
import com.docaposte.ase.util.CommonUtils;
import com.docaposte.ase.util.DateUtils;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class EventService {

    private final ChildService childService;
    private final EventRepository eventRepository;
    private final EducationService educationService;
    private final PlacementService placementService;
    private final CategoriesService categoriesService;
    private final StructureService structureService;
    private final ProcedureRepository procedureRepository;

    public List<Event> findAllByChild(Child child) {
        return eventRepository.findAllByChild(child);
    }

    public List<Event> findAllByChildAndStartDateGreaterThanEqual(Child child, LocalDate startDate) {
        return eventRepository.findAllByChildAndStartDateGreaterThanEqual(child, startDate);
    }

    public List<Event> findAllByChildAndEndDateLessThanEqual(Child child, LocalDate endDate) {
        return eventRepository.findAllByChildAndEndDateLessThanEqual(child, endDate);
    }

    public List<Event> findAllByChildAndStartDateGreaterThanEqualAndEndDateLessThanEqual(Child child, LocalDate startDate, LocalDate endDate) {
        return eventRepository.findAllByChildAndStartDateGreaterThanEqualAndEndDateLessThanEqual(child, startDate, endDate);
    }

    @Transactional
    public void createEvent(@Valid EventDto eventDto, BindingResult bindingResult) {
        log.info("Creating event : {} | {}",  eventDto.getType(), eventDto.getName());
        List<String> errors = new ArrayList<>();
        ChildDto childDto = SecurityContext.getChild();
        if (bindingResult.hasErrors()) {
            for (ObjectError error : bindingResult.getAllErrors()) {
                errors.add(error.getDefaultMessage());
            }
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Wrong message format : " + errors);
        }

        if (eventDto.getType().equals(EnumTypeEvent.PROCEDURE.getTypeEvent())) {

            Procedure procedure = Procedure.builder()
                    .child(childService.findByChildId(childDto.getChildId()))
                    .procedureTitle(eventDto.getName())
                    .category(categoriesService.findById(eventDto.getCategoryId()).orElseThrow(() -> new IllegalArgumentException("Category not found")))
                    .startDate(eventDto.getStartDate())
                    .endDate(eventDto.getEndDate())
                    .linkUrl(eventDto.getLinkUrl())
                    .eventDescription(eventDto.getComment())
                    .isRequired(eventDto.getMandatory())
                    .build();

            procedureRepository.save(procedure);
        } else {
            Event event = Event.builder()
                    .child(childService.findByChildId(childDto.getChildId()))
                    .name(eventDto.getName())
                    .categories(categoriesService.findById(eventDto.getCategoryId()).orElseThrow(() -> new IllegalArgumentException("Category not found")))
                    .startDate(eventDto.getStartDate())
                    .endDate(eventDto.getEndDate())
                    .place(eventDto.getPlace())
                    .linkUrl(eventDto.getLinkUrl())
                    .comment(eventDto.getComment())
                    .build();

            eventRepository.save(event);
        }
    }

    public EventResponseDto getAllEvents(@Valid EventsRequestDto requestDto) {
        Child child = childService.findByChildId(requestDto.getChildId());
        EventResponseDto eventResponseDto = new EventResponseDto();
        eventResponseDto.setChildId(requestDto.getChildId());

        List<Event> events;
        List<Procedure> procedures;
        List<Placement> placements;
        List<Education> educations;

        if (!requestDto.getTypeEvent().isEmpty()) {
            events = requestDto.getTypeEvent()
                    .contains(EnumTypeEvent.EVENT.getTypeEvent()) ? getEvents(requestDto, child) : new ArrayList<>();
            procedures = requestDto.getTypeEvent()
                    .contains(EnumTypeEvent.PROCEDURE.getTypeEvent()) ? getProcedures(requestDto, child) : new ArrayList<>();
            placements = requestDto.getTypeEvent()
                    .contains(EnumTypeEvent.PLACEMENT.getTypeEvent()) ? getPlacements(requestDto, child) : new ArrayList<>();
            educations = requestDto.getTypeEvent()
                    .contains(EnumTypeEvent.EDUCATION.getTypeEvent()) ? educationService.findAllByChild(child) : new ArrayList<>();

        } else {
            events = getEvents(requestDto, child);
            procedures = getProcedures(requestDto, child);
            placements = getPlacements(requestDto, child);
            educations = educationService.findAllByChild(child);
        }

        List<EducationDataDto> educationDataDtoList = educations.stream()
                .map(Education::getEducationData)
                .flatMap(Collection::stream)
                .toList();

        List<Object> allItems = new ArrayList<>();
        allItems.addAll(events);
        allItems.addAll(placements);
        allItems.addAll(educationDataDtoList);

        Map<Integer, List<Object>> itemsByAgeString = allItems.stream()
                .collect(Collectors.groupingBy(item -> {
                    LocalDate startDate;
                    if (item instanceof Event event) {
                        startDate = event.getStartDate();
                    } else if (item instanceof Procedure procedure) {
                        startDate = procedure.getStartDate();
                    } else if (item instanceof Placement placement) {
                        startDate = placement.getPlacementStartDate();
                    } else {
                        EducationDataDto educationDataDto = (EducationDataDto) item;
                        String[] years = educationDataDto.getAnneeScolaire().split("-");
                        int startYear = Integer.parseInt(years[0]);
                        startDate = LocalDate.of(startYear, 9, 1);
                    }
                    return CommonUtils.calculateAge(child.getDateOfBirth().getYear(),startDate.getYear());
                }));

        List<EventsByAgeDto> eventsByAgeList = itemsByAgeString.entrySet().stream()
                .map(entry -> {
                    String ageString = CommonUtils.convertAgeInString(entry.getKey());
                    int year = child.getDateOfBirth().getYear() + entry.getKey();

                    List<Object> itemsForAgeString = entry.getValue();
                    List<ProcessRespDto> itemDetails = itemsForAgeString.stream().map(item -> {
                        if (item instanceof Event event) {
                            return mapListEventToDetails(event);
                        } else if (item instanceof Procedure procedure) {
                            return mapListProcedureToDetails(procedure);
                        } else if (item instanceof Placement placement) {
                            return mapListPlacementToDetails(placement);
                        } else {
                            EducationDataDto educationDataDto = (EducationDataDto) item;
                            return ProcessRespDto.builder()
                                    .course(educationDataDto.getCourse())
                                    .establishment(educationDataDto.getEtablissement())
                                    .schoolYear(educationDataDto.getAnneeScolaire())
                                    .typeEvent(EnumTypeEvent.EDUCATION.getTypeEvent())
                                    .uniqueId(UUID.randomUUID().toString())
                                    .isDeletable(true)
                                    .detailEvent(null)
                                    .descriptionEvent(null)
                                    .build();
                        }
                    }).toList();

                    return new EventsByAgeDto(ageString, year, itemDetails);
                })
                .sorted(Comparator.comparing(EventsByAgeDto::getAgeString))
                .collect(Collectors.toList());

        eventResponseDto.setEventsByAge(eventsByAgeList);

        eventResponseDto.setProceduresToCome(mapListProcedureToCome(getProceduresToCome(child)
                .stream().sorted(Comparator.comparing(Procedure::getStartDate))
                .collect(Collectors.toList())));

        eventResponseDto.setEventsByAge(
                eventResponseDto.getEventsByAge().stream()
                        .sorted(Comparator.comparing(EventsByAgeDto::getYear).reversed())
                        .collect(Collectors.toList()));

        return eventResponseDto;
    }


    private List<Event> getEvents(EventsRequestDto dto, Child child) {

        if (dto.getStartDate() != null && dto.getEndDate() != null) {
            return findAllByChildAndStartDateGreaterThanEqualAndEndDateLessThanEqual(child, dto.getStartDate(), dto.getEndDate());
        } else if (dto.getStartDate() != null) {
            return findAllByChildAndStartDateGreaterThanEqual(child, dto.getStartDate());
        } else if (dto.getEndDate() != null) {
            return findAllByChildAndEndDateLessThanEqual(child, dto.getEndDate());
        } else {
            return findAllByChild(child);
        }
    }

    private List<Procedure> getProcedures(EventsRequestDto dto, Child child) {

        if (dto.getStartDate() != null && dto.getEndDate() != null) {
            return procedureRepository.findAllByChildAndStartDateGreaterThanEqualAndEndDateLessThanEqual(child, dto.getStartDate(), dto.getEndDate());
        } else if (dto.getStartDate() != null) {
            return procedureRepository.findAllByChildAndStartDateGreaterThanEqual(child, dto.getStartDate());
        } else if (dto.getEndDate() != null) {
            return procedureRepository.findAllByChildAndEndDateLessThanEqual(child, dto.getEndDate());
        } else {
            return procedureRepository.findAllByChild(child);
        }
    }

    private List<Procedure> getProceduresToCome(Child child) {
        return procedureRepository.findAllByChildAndStartDateGreaterThanEqual(child, LocalDate.now());
    }

    private List<Placement> getPlacements(EventsRequestDto dto, Child child) {

        if (dto.getStartDate() != null && dto.getEndDate() != null) {
            return placementService
                    .findAllByChildAndPlacementStartDateGreaterThanEqualAndPlacementEndDateLessThanEqual(child, dto.getStartDate(), dto.getEndDate());
        } else if (dto.getStartDate() != null) {
            return placementService
                    .findAllByChildAndPlacementStartDateGreaterThanEqual(child, dto.getStartDate());
        } else if (dto.getEndDate() != null) {
            return placementService
                    .findAllByChildAndPlacementEndDateLessThanEqual(child, dto.getEndDate());
        } else {
            return placementService
                    .findAllByChild(child);
        }
    }

    private ProcessRespDto mapListEventToDetails(Event event) {
        return ProcessRespDto.builder()
                .eventId(event.getEventId())
                .eventName(event.getName())
                .endDate(event.getEndDate())
                .startDate(event.getStartDate())
                .category(event.getCategories().getCategoriesLabel())
                .comment(event.getComment())
                .link(event.getLinkUrl())
                .place(event.getPlace())
                .typeEvent(EnumTypeEvent.EVENT.getTypeEvent())
                .dateMessage(buildDateMessage(event.getStartDate(), event.getEndDate()))
                .uniqueId(UUID.randomUUID().toString())
                .isDeletable(true)
                .detailEvent(null)
                .descriptionEvent(null)
                .build();
    }


    private ProcessRespDto mapListProcedureToDetails(Procedure procedure) {
        return ProcessRespDto.builder()
                .eventId(procedure.getProcedureId())
                .eventName(procedure.getProcedureTitle())
                .startDate(procedure.getStartDate())
                .endDate(procedure.getEndDate())
                .category(procedure.getCategory().getCategoriesLabel())
                .comment(procedure.getEventDescription())
                .link(procedure.getLinkUrl())
                .isRequired(procedure.isRequired())
                .typeEvent(EnumTypeEvent.PROCEDURE.getTypeEvent())
                .dateMessage(buildDateMessage(procedure.getStartDate(), procedure.getEndDate()))
                .uniqueId(UUID.randomUUID().toString())
                .isDeletable(true)
                .detailEvent(null)
                .descriptionEvent(null)
                .build();
    }

    private EventTypeProcedureDto mapListProcedureToCome(List<Procedure> procedureList) {
        List<ProcessRespDto> detailsList = procedureList.stream().map(procedure -> ProcessRespDto.builder()
                .eventId(procedure.getProcedureId())
                .eventName(procedure.getProcedureTitle())
                .startDate(procedure.getStartDate())
                .endDate(procedure.getEndDate())
                .category(procedure.getCategory().getCategoriesLabel())
                .comment(procedure.getEventDescription())
                .link(procedure.getLinkUrl())
                .typeEvent(EnumTypeEvent.PROCEDURE.getTypeEvent())
                .isRequired(procedure.isRequired())
                .dateMessage(buildDateMessage(procedure.getStartDate(), procedure.getEndDate()))
                .uniqueId(UUID.randomUUID().toString())
                .isDeletable(true)
                .detailEvent(null)
                .descriptionEvent(null)
                .build()).collect(Collectors.toList());

        return EventTypeProcedureDto.builder()
                .typeEvent(EnumTypeEvent.PROCEDURE.getTypeEvent())
                .details(detailsList)
                .build();
    }

    private ProcessRespDto mapListPlacementToDetails(Placement placement) {
        return ProcessRespDto.builder()
                .eventId(placement.getId())
                .eventName(placement.getPlacementName())
                .startDate(placement.getPlacementStartDate())
                .endDate(placement.getPlacementEndDate())
                .typeOfSupport(buildPlacementLocation(placement))
                .category(placement.getCategories().getCategoriesLabel())
                .typeEvent(EnumTypeEvent.PLACEMENT.getTypeEvent())
                .dateMessage(buildDateMessage(placement.getPlacementStartDate(), placement.getPlacementEndDate()))
                .uniqueId(UUID.randomUUID().toString())
                .isDeletable(false)
                .detailEvent(placement.getPlacementDetail())
                .descriptionEvent(placement.getPlacementDescription())
                .build();
    }

    public String buildDateMessage(LocalDate startDate, LocalDate endDate) {
        StringBuilder dateMessage = new StringBuilder();
        DateTimeFormatter formatter = DateUtils.DATE_FORMATTER;

        if (endDate == null) {
            dateMessage.append("Depuis le : ").append(startDate.format(formatter));
        } else if (startDate.equals(endDate)) {
            dateMessage.append("Le : ").append(startDate.format(formatter));
        } else {
            dateMessage.append("Du : ").append(startDate.format(formatter)).append(" au : ").append(endDate.format(formatter));
        }

        return dateMessage.toString();
    }

    public String buildPlacementLocation(Placement placement) {
        if (placement.getProfessional() != null) {
            var professional = placement.getProfessional();
            return "Chez " + professional.getFirstAndLastName();
        } else if (placement.getStructure() != null) {
            return structureService.findById(placement.getStructure().getId())
                    .map(Structure::getStructureName)
                    .orElse("");
        } else {
            return "";
        }
    }

    public void updateEvent(Long eventId, EventDto event) {
        log.info("Updating event : {} | {}",  event.getType(), event.getName());
        Optional<Event> eventOpt = eventRepository.findByEventId(eventId);
        if (eventOpt.isPresent()) {
            Event eventFinal = eventOpt.get();
            eventFinal.setName(event.getName());
            eventFinal.setCategories(categoriesService.findById(event.getCategoryId()).get());
            eventFinal.setStartDate(event.getStartDate());
            eventFinal.setEndDate(event.getEndDate());
            eventFinal.setPlace(event.getPlace());
            eventFinal.setLinkUrl(event.getLinkUrl());
            eventFinal.setComment(event.getComment());
            eventRepository.save(eventFinal);
        }
    }

    public void deleteEvent(Long eventId) {
        log.info("Deleting event : {}", eventId);
        eventRepository.findByEventId(eventId).ifPresent(eventRepository::delete);
    }
}