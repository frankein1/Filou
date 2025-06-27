// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.ProfessionalStructureDTO;
import com.docaposte.ase.dto.StructureDto;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.service.NextcloudUpdateService;
import com.docaposte.ase.service.ProfessionalStructureService;
import com.docaposte.ase.service.StructureService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/structure", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class StructureController {

    private final StructureService structureService;
    private final ProfessionalStructureService professionalStructureService;
    private final NextcloudUpdateService nextcloudUpdateService;

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @PutMapping("/update")
    public void updateStructure(@RequestBody StructureDto structureDto) {
        this.structureService.updateProfessionalStructure(structureDto);
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @GetMapping
    public Page<ProfessionalStructureDTO> getProfessionalStructures(
            @RequestParam(required = false) String searchValue,
            Pageable pageable
    ) {
        return structureService.getProfessionalStructures(searchValue, pageable);
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @GetMapping("/getChildByStructure")
    public List<ChildDto> getChildByStructure() {
        return this.structureService.getChildByStructure();
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @PutMapping("/edit-educateur-assist-famil")
    public ResponseEntity<String> addEducateurOrAssistantFamille(@Valid @RequestBody ProfessionalStructureDTO professionalStructureDTO)
            throws KeycloakException {
        ResponseEntity<String> response = professionalStructureService.ajouterOrUpdateEducateur(professionalStructureDTO);
        nextcloudUpdateService.doAsyncProfessionalUpdate(professionalStructureDTO.getProfessionalId());
        return response;
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @PostMapping("/delete-educator-assistant")
    public ResponseEntity<Void> deleteEducatorOrAssistant(@RequestParam String proId, @RequestParam String structId){
        professionalStructureService.deleteEducatorOrAssistant(Long.parseLong(proId), Long.parseLong(structId));
        return new ResponseEntity<>(HttpStatus.OK);
    }


}
