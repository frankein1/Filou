// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import com.docaposte.ase.exception.DefaultErrorsMessages;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.dto.CaratereChildDto;
import com.docaposte.ase.dto.CenterOfInterestDto;
import com.docaposte.ase.dto.MyCaratereDto;
import com.docaposte.ase.service.PortraitService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/portrait-data", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class PortraitController {
    private final PortraitService portraitService;

    @PutMapping("/centerOfInterest")
    @PreAuthorize("hasAnyAuthority('INTEREST_EDIT')")
    public ResponseEntity<Void> putCenterOfInterest(@RequestBody CenterOfInterestDto centerOfInterestDto) {
        try {
            portraitService.putCenterOfInterest(centerOfInterestDto);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException ex) {
            log.error(DefaultErrorsMessages.INVALID_ID.getMessage() + ": {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception ex) {
            log.error(DefaultErrorsMessages.UNEXPECTED_ERROR.getMessage() + ": {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/caractereOfChild")
    @PreAuthorize("hasAnyAuthority('ADULT_CHARACTER_EDIT')")
    public ResponseEntity<Void> putCaractereOfChild(@RequestBody CaratereChildDto caratereChildDto) {
        try {
            portraitService.putCaractereOfChild(caratereChildDto);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException ex) {
            log.error(DefaultErrorsMessages.INVALID_ID.getMessage() + ": {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception ex) {
            log.error(DefaultErrorsMessages.UNEXPECTED_ERROR.getMessage() + ": {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/myCaractere")
    @PreAuthorize("hasAnyAuthority('CHARACTER_EDIT')")
    public ResponseEntity<Void> putMyCaractere(@RequestBody MyCaratereDto myCaratereDto) {
        try {
            portraitService.putMyCaractere(myCaratereDto);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException ex) {
            log.error(DefaultErrorsMessages.INVALID_ID.getMessage() + ": {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception ex) {
            log.error(DefaultErrorsMessages.UNEXPECTED_ERROR.getMessage() + ": {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
