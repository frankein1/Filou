// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.*;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.manager.StructureManager;
import com.docaposte.ase.service.NextcloudUpdateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/structure", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class StructureController {

    private final StructureManager structureManager;
    private final NextcloudUpdateService nextcloudUpdateService;

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @GetMapping
    public List<StructureDto> getStructures() {
        return structureManager.getStructuresWithAdminRights(SecurityContext.getUser().getIdUser());
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @GetMapping("/profiles")
    public List<ProfileDto> getProfiles() {
        return structureManager.getStructureProfiles();
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @PostMapping("/existing-professional")
    public ResponseEntity<CreateProfessionalResponse> getProfessionalStructures(
            @Valid @RequestBody ProfessionalStructureDTO professionalStructureDTO) {
        CreateProfessionalResponse createProfessionalResponse = structureManager.getExistingProfessional(professionalStructureDTO);
        return ResponseEntity.ok(createProfessionalResponse);
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @GetMapping("/professionals")
    public Page<ProfessionalStructureDTO> getProfessionalStructures(
            @RequestParam(required = false) String searchValue,
            @RequestParam(required = true) Long structureId,
            Pageable pageable) {
        return structureManager.getProfessionalStructures(structureId, searchValue, pageable);
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @GetMapping("/getChildByStructure")
    public List<ChildDto> getChildByStructure(@RequestParam Long structId) {
        return this.structureManager.getChildByStructure(structId);
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @PutMapping("/add-update-professional")
    public ResponseEntity<CreateProfessionalResponse> addProfessional(
            @Valid @RequestBody ProfessionalStructureDTO professionalStructureDTO)
            throws KeycloakException {
        CreateProfessionalResponse response = structureManager.createUpdateProfessional(professionalStructureDTO);
        nextcloudUpdateService.doAsyncProfessionalUpdate(professionalStructureDTO.getProfessionalId());
        return ResponseEntity.ok().body(response);
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @PostMapping("/delete-professional")
    public void deleteProfessional(@RequestParam String proId, @RequestParam String structId){
        structureManager.deleteProfessional(Long.parseLong(proId), Long.parseLong(structId));
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @PostMapping("/unit/create")
    public StructureDto createUnit(@Valid @RequestBody ProfessionalStructureDTO professionalStructureDTO){
        StructureDto structureDto = structureManager.createStructureUnit(professionalStructureDTO, SecurityContext.getUser());
        return structureDto;
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @PostMapping("/unit/delete")
    public void delete(@RequestParam Long structureId){
        structureManager.deleteStructureUnit(structureId, SecurityContext.getUser());
    }

    @PreAuthorize("hasAnyAuthority('STRUCTURE_EDIT')")
    @PostMapping("/unit/update")
    public void update(@Valid @RequestBody ProfessionalStructureDTO professionalStructureDTO){
        structureManager.updateStructureUnit(professionalStructureDTO, SecurityContext.getUser());
    }
}
