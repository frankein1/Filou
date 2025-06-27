// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.EventDto;
import com.docaposte.ase.dto.EventHomeDto;
import com.docaposte.ase.dto.ProcedureDto;
import com.docaposte.ase.service.ProcedureService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/procedure", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class ProcedureController {

    private final ProcedureService procedureService;

    @PreAuthorize("hasAnyAuthority('TIMELINE_EDIT')")
    @PostMapping("/create")
    public ResponseEntity<Object> addEvent(@Valid @RequestBody ProcedureDto procedureDto, BindingResult bindingResult){
        List<String> errors =  procedureService.createProcedure(procedureDto, bindingResult);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }
        return new ResponseEntity<>("La démarche " + procedureDto.getProcedureTitle() + " a bien été créé." , HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('TIMELINE_VIEW')")
    @GetMapping("/list-last")
    public ResponseEntity<List<EventHomeDto>> listTwoLast() {
        return new ResponseEntity<>(procedureService.listLastTwoProcedure(SecurityContext.getChild().getChildId()), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('TIMELINE_EDIT')")
    @PostMapping("/update")
    public ResponseEntity<Void> updateProcedure(@RequestParam String procedureId, @RequestBody EventDto event){
        procedureService.updateProcedure(Long.parseLong(procedureId), event);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('TIMELINE_EDIT')")
    @PostMapping("/delete")
    public ResponseEntity<Void> deleteProcedure(@RequestParam String procedureId){
        procedureService.deleteProcedure(Long.parseLong(procedureId));
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
