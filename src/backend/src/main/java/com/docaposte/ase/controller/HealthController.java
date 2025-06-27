// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.HealthDataDto;
import com.docaposte.ase.service.HealthService;
import com.fasterxml.jackson.core.JsonProcessingException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/health-data", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class HealthController {

    private final HealthService healthService;

    @PutMapping("/update")
    @PreAuthorize("hasAnyAuthority('HEALTH_EDIT')")
    public void updateHealthData(@RequestBody HealthDataDto healthDataDto) throws JsonProcessingException {
        healthService.updateHealthDataForChildId(SecurityContext.getChild().getChildId(), healthDataDto);
    }
}