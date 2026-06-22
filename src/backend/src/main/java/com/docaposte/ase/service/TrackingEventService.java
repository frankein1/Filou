// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.stereotype.Service;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.TrackingEventData;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.entity.TrackingEvent;
import com.docaposte.ase.enums.EnumTrackingEvent;
import com.docaposte.ase.repository.TrackingEventRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackingEventService {

    private final TrackingEventRepository trackingEventRepository;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    public void createAsync(EnumTrackingEvent code, Long chilId) {
        try {
            UserDto user = SecurityContext.getUser();
            executor.execute(() -> {
                create(code.name(), user, chilId);
            });
        } catch (Exception e) {
            log.error("Error saving tracking error", e);
        }
    }

    public void createAsync(EnumTrackingEvent code) {
        try {
            UserDto user = SecurityContext.getUser();
            ChildDto child = SecurityContext.getChild();
            executor.execute(() -> {
                create(code.name(), user, child, null);
            });
        } catch (Exception e) {
            log.error("Error saving tracking error", e);
        }
    }

    public void create(EnumTrackingEvent code) {
        create(code.name(), null, SecurityContext.getChild());
    }

    public void create(EnumTrackingEvent code, UserDto user, ChildDto child) {
        create(code.name(), user, child, null);
    }

    public void createWithData(EnumTrackingEvent event, TrackingEventData trackingEventData, ChildDto child) {
        create(event.name(), trackingEventData, child);
    }

    public void create(String code) {
        create(code, null, SecurityContext.getChild());
    }

    public void create(String code, TrackingEventData trackingEventData, ChildDto child) {
        try {
            create(code, SecurityContext.getUser(), child, trackingEventData);
        } catch (Exception e) {
            log.error("Error saving tracking error", e);
        }
    }

    public void create(String code, UserDto user, Long childId) {
        Long userId = user == null ? null : user.getIdUser();
        create(code, userId, childId, null);
    }

    public void create(String code, UserDto user, ChildDto child, TrackingEventData trackingEventData) {
        Long userId = user == null ? null : user.getIdUser();
        Long childId = child == null ? null : child.getChildId();
        create(code, userId, childId, trackingEventData);
    }

    public void create(String code, Long userId, Long childId, TrackingEventData trackingEventData) {
        try {
            TrackingEvent trackingError =  TrackingEvent.builder()
                    .idUser(userId)
                    .idChild(childId)
                    .code(code)
                    .data(trackingEventData)
                    .createdDate(Instant.now())
                    .build();
            trackingEventRepository.save(trackingError);
        } catch (Exception e) {
            log.error("Error saving tracking error", e);
        }
    }


}
