// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import com.docaposte.ase.dto.StructureDto;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Structure;
import com.docaposte.ase.enums.EnumStructureType;
import com.docaposte.ase.repository.StructureRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Slf4j
public class StructureService {

    private final StructureRepository structureRepository;

    public Structure createStructure(Structure structure) {
        return structureRepository.save(structure);
    }

    public Structure updateStructure(Structure structure) {
        return structureRepository.save(structure);
    }

    public Structure findById(Long id) {
        return structureRepository.getReferenceById(id);
    }

    public Structure findByStructureIdAndDepartment(String id, Department department) {
        return structureRepository.findByExternalIdAndDepartment(id, department);
    }

    public List<Structure> getByUserId(Long userId) {
        return structureRepository.getByUserId(userId);
    }

    public void save(Structure structure) {
        structureRepository.save(structure);
    }

    public void delete(Structure structure) {
        structureRepository.delete(structure);
    }

    public List<Structure> getByParentStructureId(Long id) {
        return structureRepository.getByParentStructureId(id);
    }
}
