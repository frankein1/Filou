// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import com.docaposte.ase.csv.dto.UserCreatedDto;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.ChildUserDto;
import com.docaposte.ase.dto.CreateFamilyUserDto;
import com.docaposte.ase.enums.EnumTrackingEvent;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.exception.ProfileWihoutPermissionException;
import com.docaposte.ase.service.*;
import org.json.simple.parser.ParseException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.FamilyDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/family", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class FamilyController {

    private final FamilyService familyService;
    private final NextcloudUpdateService nextcloudUpdateService;
    private final PermissionService permissionService;
    private final TrackingEventService trackingEventService;
    private final ChildFamilyService childFamilyService;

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

    @PostMapping("/create-user")
    @PreAuthorize("hasAnyAuthority('FAMILY_PARENT_EDIT')")
    public void createFamilyAccount(@RequestBody CreateFamilyUserDto createFamilyUser) throws KeycloakException {
        ChildDto childDto = childFamilyService.findChildByChildIdAndFamilyId(
                createFamilyUser.getChildId(),
                createFamilyUser.getFamilyId());
        permissionService.checkUserHasRightsOnChild(Objects.requireNonNull(SecurityContext.getUser()).getIdUser(), childDto.getChildId());
        familyService.createUserForFamily(createFamilyUser.getFamilyId(), createFamilyUser.getEmail());
        nextcloudUpdateService.doAsyncChildFamily(createFamilyUser.getFamilyId());
        nextcloudUpdateService.doAsyncChildUpdate(childDto.getChildId());
        trackingEventService.createAsync(EnumTrackingEvent.CREATE_FAMILY_ACCOUNT, childDto.getChildId());
    }

}
