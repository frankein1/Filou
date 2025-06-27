// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.aop;

import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import com.docaposte.ase.enums.EnumTrackingErrorType;
import com.docaposte.ase.service.TrackingEventService;
import com.docaposte.ase.service.TrackingErrorService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class TrackingAspect {

    private final TrackingErrorService trackingErrorService;
    private final TrackingEventService trackingEventService;

    @Pointcut("@annotation(track)")
    public void track(Track track) {}

    @After("track(track)")
    public void after(Track track) {
        try {
            if (track.change()) {
                trackingEventService.create(track.code());
            }
        } catch (Exception e) {
            log.error("Error while saving error tracking", e);
        }
    }

    @AfterThrowing(pointcut = "track(track)", throwing = "ex")
    public void logException(Track track, Exception ex) {
        try {
            String message = ex.getMessage();
            trackingErrorService.create(EnumTrackingErrorType.BACKEND, track.code(), message);
        } catch (Exception e) {
            log.error("Error while saving error tracking", e);
        }
    }

}

