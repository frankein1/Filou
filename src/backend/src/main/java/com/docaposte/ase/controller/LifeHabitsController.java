// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.lifehabits.HabitsDto;
import com.docaposte.ase.service.LifeHabitsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/life-habits")
@RequiredArgsConstructor
@Slf4j
public class LifeHabitsController {

    private final LifeHabitsService lifeHabitsService;

    @PreAuthorize("hasAnyAuthority('SLEEP_EDIT')")
    @PutMapping("/sleep/update")
    public ResponseEntity<HabitsDto> updateSleepData(@RequestBody HabitsDto habitsDto) {
        return  new ResponseEntity<>(lifeHabitsService.updateSleepData(habitsDto), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('HYGIENE_EDIT')")
    @PutMapping("/hygiene/update")
    public ResponseEntity<HabitsDto> updateHygieneData(@RequestBody HabitsDto habitsDto) {
        return  new ResponseEntity<>(lifeHabitsService.updateHygieneData(habitsDto),HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('MEAL_EDIT')")
    @PutMapping("/meal/update")
    public ResponseEntity<HabitsDto> updateMealData(@RequestBody HabitsDto habitsDto) {
        return  new ResponseEntity<>(lifeHabitsService.updateMealData(habitsDto),HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SLEEP_VIEW','HYGIENE_VIEW','MEAL_VIEW')")
    @GetMapping("/list")
    public ResponseEntity<HabitsDto> getHabitsData() {
        return new ResponseEntity<>(lifeHabitsService.getHabitsData(SecurityContext.getChild(), SecurityContext.getUser()), HttpStatus.OK);
    }

}