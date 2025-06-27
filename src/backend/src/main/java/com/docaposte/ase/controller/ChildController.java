// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.docaposte.ase.exception.ProfileWihoutPermissionException;
import org.json.simple.parser.ParseException;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.aop.Track;
import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.csv.dto.UserCreatedDto;
import com.docaposte.ase.dto.ChildProfileDto;
import com.docaposte.ase.dto.ChildUserDto;
import com.docaposte.ase.enums.EnumChildrenDisplayType;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.service.ChildService;
import com.docaposte.ase.service.NextcloudUpdateService;
import com.docaposte.ase.service.PermissionService;
import com.fasterxml.jackson.core.JsonProcessingException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/child", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class ChildController {

    private final ChildService childService;
    private final NextcloudUpdateService nextcloudUpdateService;
    private final PermissionService permissionService;


    @PreAuthorize("hasAnyAuthority('CHILD_CREATE')")
    @PostMapping("/create-user")
    @Track(code = "CREATE_CHILD_ACCOUNT", change = true)
    public ResponseEntity<UserCreatedDto> addUser(@RequestBody ChildUserDto childDto) throws KeycloakException, ParseException, IOException,
            ProfileWihoutPermissionException {
        permissionService.checkUserHasRightsOnChild(Objects.requireNonNull(SecurityContext.getUser()).getIdUser(), childDto.getChildId());
        UserCreatedDto userCreatedDto = childService.createUser(childDto);
        nextcloudUpdateService.doAsyncChildUpdate(childDto.getChildId());
        return new ResponseEntity<>(userCreatedDto, HttpStatus.OK);
    }

    @GetMapping("/profile")
    @Track(code = "GET_CHILD_PROFILE")
    public ResponseEntity<ChildProfileDto> getChild() throws JsonProcessingException {
        return new ResponseEntity<>(childService.getProfile(), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('CHILD_LIST_VIEW')")
    @GetMapping("/list")
    @Track(code = "GET_CHILDREN_LIST")
    public ResponseEntity<Map<EnumChildrenDisplayType, Page<List<Object>>>> list(@RequestParam int page, @RequestParam int size) {
        Map<EnumChildrenDisplayType, Page<List<Object>>> dto = childService.getChildrenData(page, size);
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }
}
