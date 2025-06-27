// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.FamilyDto;
import com.docaposte.ase.service.FamilyService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/family", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class FamilyController {


    private final FamilyService familyService;

    @GetMapping("/get-by-child")
    @PreAuthorize("hasAnyAuthority('FAMILY_SIBLING_VIEW','FAMILY_OTHER_VIEW')")
    public ResponseEntity<List<FamilyDto>> getFamilyByChildId() {
        return new ResponseEntity<>(familyService.getFamilyByChildId(SecurityContext.getChild().getChildId()), HttpStatus.OK);
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyAuthority('FAMILY_OTHER_EDIT')")
    public ResponseEntity<Void> addFamily(@RequestBody List<FamilyDto> otherFamilyMembreDto) {
        familyService.updateFamily(otherFamilyMembreDto, SecurityContext.getChild().getChildId());
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
