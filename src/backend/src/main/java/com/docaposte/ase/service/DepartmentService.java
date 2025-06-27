// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.DepartmentDto;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.repository.DepartmentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    @Value("${app.default-permissions.department-code}")
    private String defaultPermissionDepartmentCode;

    private final DepartmentRepository departmentRepository;

    public Department findByCode(String code) {
        return departmentRepository.findByCode(code);
    }

    public List<DepartmentDto> getActiveDepartments() {
        return departmentRepository.findByEnabledTrue()
                .stream()
                .filter(dep -> !dep.getCode().equals(defaultPermissionDepartmentCode))
                .map(Department::toDto)
                .toList();
    }

    public DepartmentDto findDtoByCode(String code) {
        Department department = findByCode(code);
        return department == null ? null : department.toDto();
    }
}
