// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import com.docaposte.ase.dto.HobbiesDataDto;
import com.docaposte.ase.exception.DefaultErrorsMessages;
import com.docaposte.ase.service.HobbiesService;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/hobbies-data", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class HobbiesController {

    private final HobbiesService hobbiesService;

    private static final String ERROR_KEY = "error";
    private static final String MESSAGE_KEY = "message";

    @GetMapping("/get")
    @PreAuthorize("hasAnyAuthority('HOBBIES_VIEW')")
    public ResponseEntity<?> getHobbiesData(@RequestParam(required = true) Long idChild) {

        try {
            List<HobbiesDataDto> hobbiesData = hobbiesService.getHobbiesData(idChild);
            log.info("Hobbies data retrieved successfully for child ID: {}", idChild);
            return ResponseEntity.ok(hobbiesData);
        } catch (IllegalArgumentException ex) {
            log.error("Invalid ID: {}", ex.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            ERROR_KEY, "Invalid ID",
                            MESSAGE_KEY, ex.getMessage()
                    ));
        } catch (Exception ex) {
            log.error(DefaultErrorsMessages.UNEXPECTED_ERROR.getMessage() + ": {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            ERROR_KEY, DefaultErrorsMessages.UNEXPECTED_ERROR.getMessage(),
                            MESSAGE_KEY, "An unexpected error occurred. Please try again later."
                    ));
        }
    }


    @PutMapping("/update")
    @PreAuthorize("hasAnyAuthority('HOBBIES_EDIT')")
    public ResponseEntity<Void> updateHealthData(@RequestParam(required = true) Long idChild, @RequestBody List<HobbiesDataDto> healthDataDto) {
        try {
            hobbiesService.updateHobbiesDataForChildId(idChild, healthDataDto);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException ex) {
            log.error("Invalid ID: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (JsonProcessingException ex) {
            log.error("JSON Processing Error: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception ex) {
            log.error(DefaultErrorsMessages.UNEXPECTED_ERROR.getMessage() + ": {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


}
