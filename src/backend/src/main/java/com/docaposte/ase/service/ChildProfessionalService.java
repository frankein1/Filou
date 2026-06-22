// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.Arrays;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class ChildProfessionalService {

    private ChildProfessionalRepository childProfessionalRepository;

    public ChildProfessional createChildPro(ChildProfessional childPro) {
        return childProfessionalRepository.save(childPro);
    }

    public ChildProfessional findByChildIdAndProfessionalId(Long childId, Long proId) {
        return childProfessionalRepository.findByChildIdAndProfessionalId(childId, proId);
    }

    public ChildProfessional findByProfessionalIdAndChildId(Long proId, Long childId){
        return childProfessionalRepository.findByProfessionalIdAndChildId(proId, childId);
    }

    @Modifying
    @Transactional
    public void deleteByProfessionalId(Long proId) {
        childProfessionalRepository.deleteByProfessionalId(proId);
    }

    @Modifying
    @Transactional
    public void deleteByProIdAndSourceDepartment(Long proId, boolean sourceDepartment) {
        childProfessionalRepository.deleteByProfessionalIdAndSourceDepartment(proId, sourceDepartment);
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

    public List<ChildProfessional> findAllByChildDepartment(Department department) {
        return childProfessionalRepository.findAllByChildDepartment(department);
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

    public void delete(ChildProfessional childProfessional) {
        childProfessionalRepository.delete(childProfessional);
    }

    public List<ChildProfessional> findChildrenByProfessionalAndStructure(Long id, Long structureId) {
        return childProfessionalRepository.findChildrenByProfessionalAndStructure(id, structureId);
    }

    public List<ChildProfessional> findByProfessionalIdAndSourceDepartment(Long proId, boolean sourceDepartment) {
        return childProfessionalRepository.findByProfessionalIdAndSourceDepartment(proId, sourceDepartment);
    }

    public void createChildPro(Child child, Professional pro, boolean sourceDepartment) {
        if(findByProfessionalIdAndChildId(pro.getId(), child.getChildId()) == null){
            log.info("Creating link child professional, child={} - pro={}", child.getChildId(), pro.getId());
            childProfessionalRepository.save(new ChildProfessional(child.getChildId(), pro.getId(), sourceDepartment));
        } else {
            log.info("Link already existing between child={} and pro={}", child.getChildId(), pro.getId());
        }
    }
}
