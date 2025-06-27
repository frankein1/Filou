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
import com.docaposte.ase.entity.TrackingError;
import com.docaposte.ase.enums.EnumTrackingErrorType;
import com.docaposte.ase.repository.TrackingErrorRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackingErrorService {

    private final TrackingErrorRepository trackingErrorRepository;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    public void create(EnumTrackingErrorType type, String code, String errorContent) {
        log.info("New error tracking: type={}, code={}, errorContent={}", type, code, errorContent);
        try {
            UserDto user = SecurityContext.getUser();
            ChildDto child = SecurityContext.getChild();
            executor.execute(() -> {
                TrackingError trackingError =  TrackingError.builder()
                        .idUser(user == null ? null : user.getIdUser())
                        .idChild(child == null ? null : child.getChildId())
                        .type(type)
                        .code(code)
                        .error(errorContent)
                        .createdDate(Instant.now())
                        .build();
                trackingErrorRepository.save(trackingError);
            });
        } catch (Exception e) {
            log.error("Error saving tracking error", e);
        }
    }
}
