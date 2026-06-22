// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.HobbiesDataDto;
import com.docaposte.ase.service.HobbiesService;
import com.fasterxml.jackson.core.JsonProcessingException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/hobbies-data", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class HobbiesController {

    private final HobbiesService hobbiesService;

    @PutMapping("/update")
    @PreAuthorize("hasAnyAuthority('HOBBIES_EDIT')")
    public void updateHealthData(@RequestBody List<HobbiesDataDto> healthDataDto) throws JsonProcessingException {
        hobbiesService.updateHobbiesDataForChildId(SecurityContext.getChild(), healthDataDto);
    }

}
