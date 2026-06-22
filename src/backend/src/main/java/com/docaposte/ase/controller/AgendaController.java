// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.docaposte.ase.dto.agenda.AttendeeDto;
import com.docaposte.ase.dto.agenda.EditEventDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.EventHomeDto;
import com.docaposte.ase.dto.agenda.AgendaEventDto;
import com.docaposte.ase.dto.agenda.AgendaInfoDto;
import com.docaposte.ase.enums.NotificationSubType;
import com.docaposte.ase.nextcloud.NextcloudChildContext;
import com.docaposte.ase.service.NotificationService;
import com.docaposte.ase.service.nextcloud.NextcloudCalendarService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.fortuna.ical4j.data.ParserException;

@RestController
@RequestMapping(value = "/agenda", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class AgendaController {

    private final NextcloudCalendarService nextcloudCalendarService;
    private final NotificationService notificationService;

    @GetMapping("/all")
    @PreAuthorize("hasAnyAuthority('AGENDA_VIEW')")
    public ResponseEntity<List<AgendaEventDto>> getAllEventFromAgendaName(
            @RequestParam(required = false) String agendaName,
            @RequestParam String startdate,
            @RequestParam String enddate) throws IOException, ParserException {
        log.debug("Getting all agendas from agenda : {} from startdate : {} and enddate {} ",agendaName, startdate, enddate);

        if(agendaName == null){
            agendaName = "personal";
        }
        if (startdate == null || enddate == null){
            return ResponseEntity.badRequest().body(null);
        }
        return ResponseEntity.ok(nextcloudCalendarService.getAllEventFromAgendaName(
                agendaName,
                startdate,
                enddate,
                new NextcloudChildContext(SecurityContext.getUser(), Objects.requireNonNull(SecurityContext.getChild()), null)));
    }

    @GetMapping("/allagendas")
    @PreAuthorize("hasAnyAuthority('AGENDA_VIEW')")
    public ResponseEntity<List<AgendaInfoDto>> getAllAgendas() throws IOException {
        return ResponseEntity.ok(
                nextcloudCalendarService.getAllAgenda(new NextcloudChildContext(SecurityContext.getUser(),
                        Objects.requireNonNull(SecurityContext.getChild()), null)));
    }

    @PostMapping("/add")
    @PreAuthorize("hasAnyAuthority('AGENDA_EDIT')")
    public void createEvent(@RequestBody EditEventDto event) throws IOException {
        nextcloudCalendarService.createEvent(
                new NextcloudChildContext(SecurityContext.getUser(),
                        Objects.requireNonNull(SecurityContext.getChild()), null),
                event);
        String notifData = notificationService.getEventMessage(event);
        notificationService.createNotificationAgenda(event.getEvent().getEventName(),
                SecurityContext.getUser(), SecurityContext.getChild(),
                event.getRecipients(), NotificationSubType.AGENDA_NEW_EVENT,
                notifData, event.getDescription(),
                event.getRecipientsName());
    }

    @GetMapping("/searchAttendees")
    @PreAuthorize("hasAnyAuthority('AGENDA_VIEW')")
    public ResponseEntity<List<AttendeeDto>> searchAttendees() throws IOException {
        return ResponseEntity.ok(nextcloudCalendarService.searchAttendees());
    }

    @DeleteMapping("/deleteEvent")
    @PreAuthorize("hasAnyAuthority('AGENDA_EDIT')")
    public ResponseEntity<Void> deleteEvent(@RequestBody EditEventDto event) throws IOException {
        nextcloudCalendarService.deleteEvent(
                new NextcloudChildContext(SecurityContext.getUser(),
                        Objects.requireNonNull(SecurityContext.getChild()), null), event.getEventId());

        List<String> mailList = !event.getMails().isEmpty() ? List.of(event.getMails().split(",")) : new ArrayList<>();

        String notifData = notificationService.getEventMessage(event);

        notificationService.createNotificationAgenda(event.getEventName(),
                SecurityContext.getUser(), SecurityContext.getChild(),
                mailList, NotificationSubType.AGENDA_CANCEL_EVENT, notifData, event.getDescription(),null);

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/list-last")
    @PreAuthorize("hasAnyAuthority('AGENDA_VIEW')")
    public ResponseEntity<List<EventHomeDto>> listTwoLast() throws IOException {
        return new ResponseEntity<>(nextcloudCalendarService.listLastTwoAppointment(
                new NextcloudChildContext(SecurityContext.getUser(),
                        Objects.requireNonNull(SecurityContext.getChild()), null)), HttpStatus.OK);
    }

}

