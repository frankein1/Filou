// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.LocalDate;
import java.util.List;

import com.docaposte.ase.dto.ProfessionalStructureDTO;
import com.docaposte.ase.entity.*;
import com.docaposte.ase.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class ProfessionalStructureService {
    public static final String STRUCTURE_TYPE = "STRUCTURE";
    private final ProfessionalRepository professionalRepository;
    private final StructureRepository structureRepository;
    private final ProfessionalService professionalService;
    private final ProfessionalStructureRepository professionalStructureRepository;
    private final ChildProfessionalService childProfessionalService;
    private final PersonRepository personRepository;
    private final StructureService structureService;
    private final UserRepository userRepository;
    private final NextcloudUpdateService nextcloudUpdateService;
    private final PermissionService permissionService;
    private final PermissionUserOverrideRepository permissionUserOverrideRepository;
    private final ChildProfessionalRepository childProfessionalRepository;
    private final ProfileRepository profileRepository;

    public void deleteAllByProfessionalIdAndStructureId(Long proId, Long structId) {
        professionalStructureRepository.deleteAllByProfessionalIdAndStructureId(proId, structId);
    }

    public ProfessionalStructure findByStructureIdAndProfessionalId(Long structureId, Long proId) {
        return professionalStructureRepository.findByStructureIdAndProfessionalId(structureId, proId);
    }

    public void save(ProfessionalStructure proStruct) {
        professionalStructureRepository.save(proStruct);
    }

    public List<ProfessionalStructure> findAllByStructureId(Long structureId) {
        return professionalStructureRepository.findAllByStructureId(structureId);
    }

    public void delete(ProfessionalStructure proStructure) {
        professionalStructureRepository.delete(proStructure);
    }

    public Page<ProfessionalStructureDTO> findByTypeStructure(String searchValue, Long id, Pageable pageable) {
        return  professionalStructureRepository.findByTypeStructure(searchValue, id, pageable);
    }

    public List<ProfessionalStructure> findAllByProfessionalId(Long proId) {
        return professionalStructureRepository.findByProfessionalId(proId);
    }

    public List<ProfessionalStructure> findAllByUserId(Long userId) {
        return professionalStructureRepository.findAllByUserId(userId);
    }

    public void assignProfessionalWithStructure(Structure structure, Professional pro, boolean sourceDepartment) {
        professionalStructureRepository.save(ProfessionalStructure.builder()
                .structureId(structure.getId())
                .professionalId(pro.getId())
                .professional(pro)
                .structure(structure)
                .sourceDepartment(sourceDepartment)
                .startDate(LocalDate.now())
                .manageRight(true)
                .build());
        log.info("Professional {} linked with structure {}", pro.getId(),structure.getId());
    }
}
