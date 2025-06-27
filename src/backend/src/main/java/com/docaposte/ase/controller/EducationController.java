// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;


import com.docaposte.ase.dto.EducationDataDto;
import com.docaposte.ase.exception.DefaultErrorsMessages;
import com.docaposte.ase.service.EducationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping(value = "/education-data", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class EducationController {

    private final EducationService educationService;

    @GetMapping("/get")
    @PreAuthorize("hasAnyAuthority('EDUCATION_VIEW')")
    public ResponseEntity<List<EducationDataDto>> getEducationData(@RequestParam(required = true) Long idChild){
        try {
            List<EducationDataDto> educationData = educationService.getEducationData(idChild);
            log.info("Education data retrieved successfully for child ID: {}", idChild);
            return ResponseEntity.ok(educationData);
        } catch (IllegalArgumentException ex) {
            log.error("Invalid ID: {}", ex.getMessage());
            return ResponseEntity.badRequest().body(Collections.emptyList());
        } catch (Exception ex) {
            log.error("" + DefaultErrorsMessages.UNEXPECTED_ERROR.getMessage() + ": {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyAuthority('EDUCATION_EDIT')")
    public ResponseEntity<Void> updateEducationData(@RequestParam(required = true) Long idChild, @RequestBody List<EducationDataDto> educationDataDtoList) {
        try {
            educationService.updateEducationData(idChild, educationDataDtoList);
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
