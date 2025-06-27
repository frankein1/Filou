// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.ProfessionalStructureDTO;
import com.docaposte.ase.dto.StructureDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.ProfessionalStructure;
import com.docaposte.ase.entity.Structure;
import com.docaposte.ase.enums.TypeStructure;
import com.docaposte.ase.repository.ChildProfessionalRepository;
import com.docaposte.ase.repository.ChildStructureRepository;
import com.docaposte.ase.repository.ProfessionalRepository;
import com.docaposte.ase.repository.ProfessionalStructureRepository;
import com.docaposte.ase.repository.StructureRepository;
import com.docaposte.ase.repository.UserRepository;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class StructureService {

    private final UserRepository userRepository;
    private StructureRepository structureRepository;
    private final ProfessionalStructureRepository professionalStructureRepository;
    private ProfessionalRepository professionalRepository;
    private final ChildProfessionalRepository childProfessionalRepository;
    private ChildStructureRepository childStructureRepository;


    public Structure createStructure(Structure structure) {
        return structureRepository.save(structure);
    }

    public Structure updateStructure(Structure structure) {
        return structureRepository.save(structure);
    }

    public Optional<Structure> findById(Long id){
        return Optional.ofNullable(structureRepository.findById(id).orElseThrow(() -> new RuntimeException("Structure not found")));
    }

    public Structure findByStructureIdAndDepartment(String id, Department department) {
        return structureRepository.findByExternalIdAndDepartment(id, department);
    }

    public List<ChildDto> getChildByStructure() {
        Long userId = SecurityContext.getUser().getIdUser();
        Structure structure = getStructureByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Structure not found for user ID: " + userId));
        return childStructureRepository.findChildrenByStructureId(structure.getId())
                .stream()
                .map(Child::toChildDto)
                .toList();
    }

    public void updateProfessionalStructure(StructureDto structureDto) {
        Structure structure = getStructureByUserId(structureDto.getIdUser())
                .orElseThrow(() -> new RuntimeException("Structure not found for user ID: " + structureDto.getIdUser()));

        structure.setTypeStructure(TypeStructure.valueOf(structureDto.getTypeStructure().toUpperCase()));
        structureRepository.save(structure);
    }

    private Optional<Structure> getStructureByUserId(Long userId) {
        return Optional.ofNullable(userRepository.findByIdUser(userId))
                .map(professionalRepository::findByUser)
                .map(Professional::getId)
                .map(professionalStructureRepository::findByProfessionalId)
                .map(ProfessionalStructure::getStructureId)
                .flatMap(structureRepository::findById);
    }

    public Page<ProfessionalStructureDTO> getProfessionalStructures(String searchValue, Pageable pageable) {
        UserDto currentUser = SecurityContext.getUser();
        Page<ProfessionalStructureDTO> professionalStructures = professionalStructureRepository.
                findByTypeStructure(searchValue , currentUser.getStructureId(), pageable);

        professionalStructures.forEach(dto -> {
            List<ChildDto> children = childProfessionalRepository.findChildrenByProfessionalId(dto.getProfessionalId())
                    .stream()
                    .map(Child::toChildDto)
                    .toList();
            dto.setChildren(children);
        });

        return professionalStructures;
    }

}
