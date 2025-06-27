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

    public void createAsync(EnumTrackingEvent code) {
        try {
            UserDto user = SecurityContext.getUser();
            ChildDto child = SecurityContext.getChild();
            executor.execute(() -> {
                create(code.name(), user, child);
            });
        } catch (Exception e) {
            log.error("Error saving tracking error", e);
        }
    }

    public void create(EnumTrackingEvent code) {
        create(code.name());
    }

    public void create(EnumTrackingEvent code, UserDto user, ChildDto child) {
        create(code.name(), user, child);
    }

    public void create(String code) {
        try {
            create(code, SecurityContext.getUser(), SecurityContext.getChild());
        } catch (Exception e) {
            log.error("Error saving tracking error", e);
        }
    }

    public void create(String code, UserDto user, ChildDto child) {
        try {
            TrackingEvent trackingError =  TrackingEvent.builder()
                    .idUser(user == null ? null : user.getIdUser())
                    .idChild(child == null ? null : child.getChildId())
                    .code(code)
                    .createdDate(Instant.now())
                    .build();
            trackingEventRepository.save(trackingError);
        } catch (Exception e) {
            log.error("Error saving tracking error", e);
        }
    }

}
