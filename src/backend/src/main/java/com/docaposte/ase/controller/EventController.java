// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.dto.EventCategoryDto;
import com.docaposte.ase.dto.EventDto;
import com.docaposte.ase.dto.EventsRequestDto;
import com.docaposte.ase.dto.getevents.EventResponseDto;
import com.docaposte.ase.service.CategoriesService;
import com.docaposte.ase.service.EventService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/event", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class EventController {

    private final EventService eventService;
    private final CategoriesService categoriesService;

    @PostMapping("/create")
    @PreAuthorize("hasAnyAuthority('TIMELINE_EDIT')")
    public ResponseEntity<Void> addEvent(@Valid @RequestBody EventDto eventDto, BindingResult bindingResult){
        eventService.createEvent(eventDto, bindingResult);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/get-events")
    @PreAuthorize("hasAnyAuthority('TIMELINE_VIEW')")
    public ResponseEntity<EventResponseDto> getChildEvents(@Valid @ModelAttribute EventsRequestDto eventsDto) {
        EventResponseDto events = eventService.getAllEvents(eventsDto);
        return new ResponseEntity<>(events, HttpStatus.OK);
    }

    @GetMapping("/get-categories")
    public ResponseEntity<List<EventCategoryDto>> getEventCategories(){
        return new ResponseEntity<>(categoriesService.getAll(), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('TIMELINE_EDIT')")
    @PostMapping("/update")
    public ResponseEntity<Void> updateEvent(@RequestParam String eventId, @RequestBody EventDto event){

        eventService.updateEvent(Long.parseLong(eventId), event);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('TIMELINE_EDIT')")
    @PostMapping("/delete")
    public ResponseEntity<Void> deleteEvent(@RequestParam String eventId){

        eventService.deleteEvent(Long.parseLong(eventId));
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
