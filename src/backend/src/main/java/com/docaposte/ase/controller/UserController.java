// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import org.apache.commons.lang3.BooleanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.aop.Track;
import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.enums.ApiTypeError;
import com.docaposte.ase.enums.EnumTrackingEvent;
import com.docaposte.ase.enums.UserStatus;
import com.docaposte.ase.exception.ForbiddenException;
import com.docaposte.ase.service.TrackingEventService;
import com.docaposte.ase.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/user", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    public static final String MDC_CHILD_ID = "child_id";

    private final UserService userService;
    private final TrackingEventService trackingEventService;

    @GetMapping("/info")
    @Track(code = "USER_INFO")
    public ResponseEntity<UserDto> getUserInfo(@RequestParam(required = false) Boolean isConnection) {
        UserDto user = SecurityContext.getUser();
        if(BooleanUtils.isTrue(isConnection)){
            log.info("Connexion successful for user : {}", user.getIdUser());
            trackingEventService.createAsync(EnumTrackingEvent.CONNECTION);
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            log.warn("User not allowed to get User Info because status is not active : " + user.getKeycloakId());
            throw new ForbiddenException("User status is not active", ApiTypeError.INACTIVE);
        }
        userService.fillNextcloudToken(user);
        userService.initNextcloudUserEnvironnement(user);
        if(BooleanUtils.isTrue(isConnection)){
            userService.updateLoginDate(user);
        }
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @PostMapping("/acceptCgu")
    public ResponseEntity<Void> acceptCgu(){
        userService.acceptCgu();
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
