// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.List;
import java.util.Objects;

import com.docaposte.ase.entity.Child;
import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.ChildMappingDto;
import com.docaposte.ase.entity.ChildStructure;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.repository.ChildStructureRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ChildStructureService {

    private ChildStructureRepository childStructureRepository;


    public ChildStructure createChildStructure(ChildStructure childStructure){
        return childStructureRepository.save(childStructure);
    }

    public ChildStructure findByChildIdAndStructureId(Long structureId , Long childId){
        return childStructureRepository.findByChildIdAndStructureId(structureId,childId);
    }

    public List<ChildStructure> findByChildId(Long childId){
        return childStructureRepository.findByChildId(childId);
    }

    public List<ChildStructure> findByStructureId(Long structureId){
        return childStructureRepository.findByStructureId(structureId);
    }

    public List<ChildStructure> findAllBySourceDepartmentAndChildDepartment(boolean sourceDep, Department department) {
        return childStructureRepository.findAllBySourceDepartmentAndChildDepartment(sourceDep, department);
    }


    public List<ChildStructure> getMappings(Department department, List<ChildMappingDto> mappingsToDelete) {
        return mappingsToDelete.stream()
            .map(mapping ->  childStructureRepository.findByChildDepartmentAndChildExternalIdAndStructureExternalId(
                department, mapping.getChildExternalId(), mapping.getActorExternalId()).orElse(null))
            .filter(Objects::nonNull)
            .toList();
    }

    public void delete(ChildStructure childStructure) {
        childStructureRepository.delete(childStructure);
    }

    public void save(ChildStructure childStructure) {
        childStructureRepository.save(childStructure);
    }

    public List<Child> findChildrenByStructureId(Long foundStructureId) {
        return childStructureRepository.findChildrenByStructureId(foundStructureId);
    }
}
