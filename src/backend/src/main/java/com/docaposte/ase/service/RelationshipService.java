// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import org.springframework.stereotype.Service;

import com.docaposte.ase.entity.Relationship;
import com.docaposte.ase.repository.RelationshipRepository;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Service
@AllArgsConstructor
@Slf4j
public class RelationshipService {


    private final RelationshipRepository relationShipRepository;

    public void createRelationShip(Relationship relationship){
        relationShipRepository.save(relationship);
    }

    public Relationship findByRelationCode(String code){
        return relationShipRepository.findByRelationCode(code);
    }

}
