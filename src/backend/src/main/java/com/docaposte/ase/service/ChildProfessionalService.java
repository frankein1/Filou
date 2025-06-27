// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.ChildMappingDto;
import com.docaposte.ase.dto.ProfessionalDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.ChildProfessional;
import com.docaposte.ase.entity.ChildStructure;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.repository.ChildProfessionalRepository;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ChildProfessionalService {

    private ChildProfessionalRepository childProfessionalRepository;

    public ChildProfessional createChildPro(ChildProfessional childPro) {
        return childProfessionalRepository.save(childPro);
    }

    public ChildProfessional findByChildIdAndProfessionalId(Long childId, Long proId) {
        return childProfessionalRepository.findByChildIdAndProfessionalId(childId, proId);
    }

    public List<ChildProfessional> findAllByProfessionalIdAndChildId(Long proId, Long childId){
        return childProfessionalRepository.findAllByProfessionalIdAndChildId(proId, childId);
    }

    @Modifying
    @Transactional
    public void deleteByProfessionalId(Long proId) {
        childProfessionalRepository.deleteByProfessionalId(proId);
    }

    public List<ChildProfessional> findByProfessionalId(Long proId) {
        return childProfessionalRepository.findByProfessionalId(proId);
    }

    public List<ProfessionalDto> findByChildId(ChildDto childDto) {
        return childProfessionalRepository.findByChildId(childDto.getChildId())
                .stream()
                .map(childPro -> childPro.getProfessional().toProfessionalDto())
                .toList();
    }

    public void createAllChildPro(List<ChildProfessional> childProfessionals) {
        childProfessionalRepository.saveAll(childProfessionals);
    }

    public void deleteAllByProfessionalId(Long proId){
        childProfessionalRepository.deleteAllByProfessionalId(proId);
    }

    public List<Child> getByChildrenProfessional(Long professionalId) {
        return childProfessionalRepository.findChildrenByProfessionalId(professionalId);
    }

    public List<ChildProfessional> findAllBySourceDepartmentAndChildDepartment(boolean sourceDepartment,
            Department department) {
        return childProfessionalRepository.findAllBySourceDepartmentAndChildDepartment(sourceDepartment, department);
    }

    public void deleteMappings(Department department, List<ChildMappingDto> mappingsToDelete) {
        mappingsToDelete.forEach(mapping ->
            childProfessionalRepository.findByChildDepartmentAndChildExternalIdAndProfessionalExternalId(
                department, mapping.getChildExternalId(), mapping.getActorExternalId())
            .ifPresent(childPro -> {
                childProfessionalRepository.delete(childPro);
                childPro.getChild().setNeedNextcloudUpdate(true);
            }));
    }

    public void deleteFromChildStructure(ChildStructure childStructure) {
        childProfessionalRepository.findAllByChildAndStructure(childStructure.getChild().getChildId(), childStructure.getStructure().getId())
            .forEach(childProfessionalRepository::delete);
    }

    public List<ChildProfessional> findAllByChildId(Long childId) {
        return childProfessionalRepository.findAllByChildId(childId);
    }

    public void removeChildProfessional(Long childId, Professional professional) {
        ChildProfessional childPro = childProfessionalRepository.findByChildIdAndProfessionalId(childId, professional.getId());
        if (childPro != null) {
            childProfessionalRepository.delete(childPro);
        }
    }
}
