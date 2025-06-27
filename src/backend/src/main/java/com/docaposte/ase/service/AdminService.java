// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.Instant;
import java.util.List;

import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.docaposte.ase.csv.dto.ProfessionalCsvDto;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.ChildLine;
import com.docaposte.ase.dto.ChildSearchDto;
import com.docaposte.ase.dto.DepartmentDto;
import com.docaposte.ase.dto.UserCreationDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.ChildProfessional;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.Profile;
import com.docaposte.ase.entity.ProfilePermission;
import com.docaposte.ase.entity.User;
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.exception.ProfileWihoutPermissionException;
import com.docaposte.ase.exceptions.groupFolders.BadRequestArgumentsException;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.ProfilePermissionRepository;
import com.docaposte.ase.service.specification.ChildSpecifications;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private static final int MAX_CHILD_SEARCH_RESULTS = 50;
    private final ProfessionalService professionalService;
    private final ChildProfessionalService childProfessionalService;
    private final DepartmentService departmentService;
    private final ProfileService profileService;
    private final UserService userService;
    private final ChildRepository childRepository;
    private final NextcloudUpdateService nextcloudUpdateService;
    private final ProfilePermissionRepository profilePermissionRepository;

    @Value("${app.default-permissions.department-code}")
    private String defaultPermissionDepartmentCode;

    @Transactional
    public void createAdmin(UserCreationDto accountDto) throws KeycloakException, ProfileWihoutPermissionException {
        Department department = departmentService.findByCode(accountDto.getDepartmentCode());
        if (department == null) {
            throw new BadRequestArgumentsException("Department " + accountDto.getDepartmentCode() + " is not valid");
        }
        if (department.getCode().equals(defaultPermissionDepartmentCode)) {
            throw new BadRequestArgumentsException("Default department " + accountDto.getDepartmentCode() + " is not valid");
        }
        if (!hasAdminRights(department.toDto())) {
            throw new BadRequestArgumentsException("Department " + accountDto.getDepartmentCode() + " has no admin right");
        }
        Profile adminProfile = profileService.findByProfileCode(EnumProfile.ADMIN);
        ProfessionalCsvDto csvDto = ProfessionalCsvDto.builder()
                .firstName(accountDto.getFirstName())
                .lastName(accountDto.getLastName())
                .externalId(accountDto.getEmail())
                .email(accountDto.getEmail())
                .build();
        professionalService.createProfessional(csvDto, adminProfile, department, true);
        log.info("New super admin user created");
    }

    @Transactional
    public void changeUserDepartment(UserDto userDto, String departmentCode) {
        Department department = departmentService.findByCode(departmentCode);
        if (department == null) {
            throw new BadRequestArgumentsException("Department " + departmentCode + " is not valid");
        }
        if (department.getCode().equals(defaultPermissionDepartmentCode)) {
            throw new BadRequestArgumentsException("Default department " + departmentCode + " is not valid");
        }
        User user = userService.findByIdUser(userDto.getIdUser());
        user.getPerson().setDepartment(department);
        Professional professional = professionalService.findByUser(user);
        professional.setDepartment(department);
    }

    @Transactional
    public List<ChildLine> searchChildAndShowAssociation(ChildSearchDto childSearch, UserDto userDto) {
        if (BooleanUtils.isTrue(childSearch.getChildAssociationOnly())) {
            return searchChild(childSearch, userDto, MAX_CHILD_SEARCH_RESULTS).stream()
                    .map(line -> {
                        line.setChildAssociation(true);
                        return line;
                    }).toList();
        } else {
            List<ChildLine> childrenWithAssociation = searchChild(new ChildSearchDto(childSearch.getName(), true), userDto, Integer.MAX_VALUE);
            List<ChildLine> childrenNoAssociationOnly =  searchChild(new ChildSearchDto(childSearch.getName(), false), userDto, MAX_CHILD_SEARCH_RESULTS);
            childrenNoAssociationOnly.forEach(childResult -> {
                boolean isAssociatedWithPro = childrenWithAssociation.contains(childResult);
                childResult.setChildAssociation(isAssociatedWithPro);
            });
            return childrenNoAssociationOnly;
        }
    }

    @Transactional
    private List<ChildLine> searchChild(ChildSearchDto childSearch, UserDto userDto, int maxResults) {
        User user = userService.findByIdUser(userDto.getIdUser());
        Professional professional = professionalService.findByUser(user);
        String name = childSearch.getName();

        Specification<Child> spec = ChildSpecifications.hasDepartmentCode(user.getDepartment().getCode());

        if (name != null && !name.isBlank()) {
            spec = spec.and(ChildSpecifications.hasFirstNameOrLastNameLike(name));
        }

        if (professional != null && BooleanUtils.isTrue(childSearch.getChildAssociationOnly())) {
            spec = spec.and(ChildSpecifications.isLinkedToProfessional(professional.getId()));
        }

        PageRequest limit = PageRequest.of(0, maxResults);

        return childRepository.findAll(spec, limit)
                .get()
                .map(c -> ChildLine.builder()
                        .id(c.getChildId())
                        .firstName(c.getFirstName())
                        .lastName(c.getLastName())
                        .birthDate(c.getDateOfBirth().toString())
                        .build())
                .toList();
    }

    @Transactional
    public void createLinkChildAdmin(ChildDto child, UserDto userDto) {
        User user = userService.findByIdUser(userDto.getIdUser());
        ChildProfessional childPro = ChildProfessional.builder()
                .childId(child.getChildId())
                .professionalId(professionalService.findByUser(user).getId())
                .createdDate(Instant.now())
                .sourceDepartment(false)
                .build();
        childProfessionalService.createChildPro(childPro);
        nextcloudUpdateService.doAsyncChildUpdate(child.getChildId());
        log.info("Creating association between admin user {} and child {}", user.getIdUser(), child.getChildId());
    }

    @Transactional
    public void removeLinkChildAndPro(ChildDto child, UserDto userDto) {
        User user = userService.findByIdUser(userDto.getIdUser());
        childProfessionalService.removeChildProfessional(child.getChildId(), professionalService.findByUser(user));
        nextcloudUpdateService.doAsyncChildUpdate(child.getChildId());
        log.info("Removing association between admin user {} and child {}", user.getIdUser(), child.getChildId());
    }

    public List<DepartmentDto> getDepartmentWithAdminRights() {
        return departmentService.getActiveDepartments()
                .stream()
                .filter(this::hasAdminRights)
                .toList();
    }

    private boolean hasAdminRights(DepartmentDto dep) {
        Long permissionDepartmentId = dep.getPermissionDepartementId();
        Profile adminProfil = profileService.findByProfileCode(EnumProfile.ADMIN);
        List<ProfilePermission> adminProfilPermissions =
                profilePermissionRepository.findAllByProfileAndDepartmentId(adminProfil, permissionDepartmentId);
        return !adminProfilPermissions.isEmpty();
    }

}
