// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.dto.ChildUserPermissionDto;
import com.docaposte.ase.dto.ChildUserPermissionResponse;
import com.docaposte.ase.service.NextcloudUpdateService;
import com.docaposte.ase.service.PermissionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(value = "/permission", produces = "application/json")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;
    private final NextcloudUpdateService nextcloudUpdateService;


    @GetMapping("/children")
    @PreAuthorize("hasAnyAuthority('RIGHTS_MANAGEMENT_VIEW')")
    public ResponseEntity<ChildUserPermissionResponse> getChildrenPermissions() {
        return new ResponseEntity<>(permissionService.getChildrenPermissions(), HttpStatus.OK);
    }

    @PostMapping("/update")
    @PreAuthorize("hasAnyAuthority('RIGHTS_MANAGEMENT_EDIT')")
    public ResponseEntity<Void> updatePermissions(@Valid @RequestBody ChildUserPermissionDto childUserPermissionDto) {
        permissionService.updatePermissions(childUserPermissionDto);
        nextcloudUpdateService.doAsyncChildUpdate(childUserPermissionDto.getChild().getChildId());
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
