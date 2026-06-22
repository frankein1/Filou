// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.ChildMappingDto;
import com.docaposte.ase.entity.ChildFamily;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.repository.ChildFamilyRepository;
import com.docaposte.ase.util.CommonUtils;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ChildFamilyService {

    private ChildFamilyRepository childFamilyRepository;

    public ChildFamily createChildFamily(ChildFamily childFamily) {
        return childFamilyRepository.save(childFamily);
    }

    public ChildFamily updateChildFamily(ChildFamily childFamily) {
        return childFamilyRepository.save(childFamily);
    }

    public ChildFamily findByChildIdAndFamilyId(Long childId, Long familyId) {
        return childFamilyRepository.findByChildIdAndFamilyId(childId, familyId);
    }

    public ChildDto findChildByChildIdAndFamilyId(Long childId, Long familyId) {
        return childFamilyRepository.findByChildIdAndFamilyId(childId, familyId)
                .getChild().toChildDto();
    }

    @Transactional
    public List<ChildFamily> findAllByFamilyIdAndParentalAuthority(Long familyId, Boolean parentalAuthority) {
        return removeIfChildAdult(childFamilyRepository.findAllByFamilyIdAndParentalAuthority(familyId, parentalAuthority));
    }

    private List<ChildFamily> removeIfChildAdult(List<ChildFamily> childFamilies) {
        return childFamilies.stream()
                .filter(childFamily -> !CommonUtils.isAdult(childFamily.getChild().getDateOfBirth()))
                .toList();
    }

    @Transactional
    public List<ChildFamily> findByFamilyId(Long familyId) {
        return removeIfChildAdult(childFamilyRepository.findByFamilyId(familyId));
    }

    public List<ChildFamily> findAllByFamilyIdAndChildId(Long familyId, Long childId) {
        return childFamilyRepository.findAllByFamilyIdAndChildId(familyId, childId);
    }

    public List<ChildFamily> findAllByChildId(Long childId) {
        return childFamilyRepository.findAllByChildId(childId);
    }

    @Transactional
    public void deleteByChildIdAndFamilyId(Long childId, Long familyId) {
        childFamilyRepository.deleteByChildIdAndFamilyId(childId, familyId);
    }

    public Boolean hasLeastOneParentalAuthority(Long familyId) {
        List<ChildFamily> childFamilies = findByFamilyId(familyId);
        AtomicBoolean isAuthorityParental = new AtomicBoolean(false);
        for (ChildFamily childFamily : childFamilies) {
            if (Boolean.TRUE.equals(childFamily.getParentalAuthority())) {
                isAuthorityParental.set(true);
                break;
            }
        }
        return isAuthorityParental.get();
    }

    public Boolean hasParentalAuthority(Long childId, Long familyId) {

        ChildFamily childFamily = findByChildIdAndFamilyId(childId, familyId);

        return childFamily.getParentalAuthority();
    }

    public List<ChildFamily> findAllBySourceDepartmentAndChildDepartment(boolean sourceDepartment,
                                                                         Department department) {
        return childFamilyRepository.findAllBySourceDepartmentAndChildDepartment(sourceDepartment, department);
    }

    public List<ChildFamily> findAllByChildDepartment(Department department) {
        return childFamilyRepository.findAllByChildDepartment(department);
    }

    public void deleteMappings(Department department, List<ChildMappingDto> mappingsToDelete) {
        mappingsToDelete.forEach(mapping ->
                childFamilyRepository.findByChildDepartmentAndChildExternalIdAndFamilyExternalId(
                                department, mapping.getChildExternalId(), mapping.getActorExternalId())
                        .ifPresent(childFamily -> {
                            childFamilyRepository.delete(childFamily);
                            childFamily.getChild().setNeedNextcloudUpdate(true);
                        }));
    }

}
