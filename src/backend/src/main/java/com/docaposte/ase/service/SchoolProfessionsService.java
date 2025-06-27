// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import com.docaposte.ase.entity.SchoolProfessions;
import com.docaposte.ase.repository.SchoolProfessionsRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Slf4j
public class SchoolProfessionsService {

    private final SchoolProfessionsRepository repository;

    public List<String> getProfessions() {
        return repository.findAll().stream()
                .map(SchoolProfessions::getName)
                .collect(Collectors.toList());
    }
}
