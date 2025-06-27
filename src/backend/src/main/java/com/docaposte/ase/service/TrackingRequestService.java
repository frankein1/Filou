// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import org.springframework.stereotype.Service;

import com.docaposte.ase.entity.TrackingRequest;
import com.docaposte.ase.repository.TrackingRequestRepository;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class TrackingRequestService {

    private final TrackingRequestRepository requestInfoRepository;

    public void save(TrackingRequest requestInfo) {
        requestInfoRepository.save(requestInfo);
    }

}
