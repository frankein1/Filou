// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.dto.TrackingErrorDto;
import com.docaposte.ase.enums.EnumTrackingErrorType;
import com.docaposte.ase.service.TrackingErrorService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/error", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class TrackingErrorController {

    private final TrackingErrorService trackingErrorService;

    @Value("${app.error-tracking.enabled:true}")
    private boolean errorTrackingEnabled;

    @PostMapping
    public void error(@RequestBody TrackingErrorDto error) {
        if (errorTrackingEnabled) {
            trackingErrorService.create(EnumTrackingErrorType.FRONT, error.getCode(), null);
        }
    }
}
