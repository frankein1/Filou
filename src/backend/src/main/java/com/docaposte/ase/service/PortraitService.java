// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.Optional;
import java.util.function.Consumer;

import org.apache.commons.lang3.SerializationUtils;
import org.springframework.stereotype.Service;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.CaratereChildDto;
import com.docaposte.ase.dto.CenterOfInterestDto;
import com.docaposte.ase.dto.MyCaratereDto;
import com.docaposte.ase.dto.PortraitDataDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Portrait;
import com.docaposte.ase.enums.EnumPermission;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.PortraitRepository;
import com.docaposte.ase.util.PermissionUtils;
import com.fasterxml.jackson.core.JsonProcessingException;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class PortraitService {

    private final PortraitRepository portraitRepository;
    private final ChildRepository childRepository;

    public PortraitDataDto getPortraitData(Long idChild, UserDto userDto) {
        if (idChild == null || idChild <= 0) {
            log.warn("Invalid child ID: {}", idChild);
            throw new IllegalArgumentException("Invalid child ID.");
        }

        Optional<Child> childOpt = Optional.ofNullable(childRepository.findByChildId(idChild));
        if (childOpt.isEmpty()) {
            log.warn("Child with ID {} not found.", idChild);
            throw new IllegalArgumentException("Child not found.");
        }

        Portrait portrait = portraitRepository.findByChild(childOpt.get());
        if (portrait == null) {
            log.debug("No portrait found for child with ID {}.", idChild);
            return new PortraitDataDto();
        }
        PortraitDataDto portraitData = SerializationUtils.clone(portrait.getPortraitData());
        if (!PermissionUtils.hasPermission(userDto, EnumPermission.ADULT_CHARACTER_VIEW)) {
            portraitData.setCaratereChildDto(null);
        }
        if (!PermissionUtils.hasPermission(userDto, EnumPermission.CHARACTER_VIEW)) {
            portraitData.setMyCaratereDto(null);
        }
        if (!PermissionUtils.hasPermission(userDto, EnumPermission.INTEREST_VIEW)) {
            portraitData.setCenterOfInterestDto(null);
        }
        return portraitData;
    }

    public void updatePortraitData(Long idChild, Consumer<PortraitDataDto> updateFunction, String logMessage) throws JsonProcessingException {
        if (idChild == null || idChild <= 0) {
            throw new IllegalArgumentException("Invalid child ID.");
        }

        Child child = Optional.ofNullable(childRepository.findByChildId(idChild))
                .orElseThrow(() -> new IllegalArgumentException("Child with ID " + idChild + " not found"));

        Portrait existingPortrait = portraitRepository.findByChild(child);
        PortraitDataDto portraitDataDto = existingPortrait != null && existingPortrait.getPortraitData() != null
                ? existingPortrait.getPortraitData()
                : new PortraitDataDto();
        updateFunction.accept(portraitDataDto);
        if (existingPortrait == null) {
            log.warn("Portrait for child with ID {} not found. Creating a new one.", idChild);
            existingPortrait = new Portrait();
            existingPortrait.setChild(child);
        }
        existingPortrait.setPortraitData(portraitDataDto);
        portraitRepository.save(existingPortrait);
        log.info(logMessage, idChild);
    }

    public void putCenterOfInterest(CenterOfInterestDto centerOfInterestDto) throws JsonProcessingException {
        log.info("Adding CenterOfInterest data for child with ID {}", SecurityContext.getChild().getChildId());
        updatePortraitData(
                SecurityContext.getChild().getChildId(),
                portraitDataDto -> portraitDataDto.setCenterOfInterestDto(centerOfInterestDto),
                "Updated CenterOfInterest data for child with ID {}"
        );
    }

    public void putCaractereOfChild(CaratereChildDto caratereChildDto) throws JsonProcessingException {
        log.info("Adding CaratereOfChild data for child with ID {}", SecurityContext.getChild().getChildId());
        updatePortraitData(
                SecurityContext.getChild().getChildId(),
                portraitDataDto -> portraitDataDto.setCaratereChildDto(caratereChildDto),
                "Updated CaratereOfChild data for child with ID {}"
        );
    }

    public void putMyCaractere(MyCaratereDto myCaratereDto) throws JsonProcessingException {
        log.info("Adding MyCaratereDto data for child with ID {}", SecurityContext.getChild().getChildId());
        updatePortraitData(
                SecurityContext.getChild().getChildId(),
                portraitDataDto -> portraitDataDto.setMyCaratereDto(myCaratereDto),
                "Updated MyCaratereDto data for child with ID {}"
        );
    }

}

