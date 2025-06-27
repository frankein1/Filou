// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv.permissions;

import com.docaposte.ase.dto.CreatePermissionDto;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Permission;
import com.docaposte.ase.entity.Profile;
import com.docaposte.ase.entity.ProfilePermission;
import static com.docaposte.ase.enums.EnumPermission.*;

import com.docaposte.ase.enums.EnumPermissionGroup;
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.exceptions.groupFolders.BadRequestArgumentsException;
import com.docaposte.ase.repository.*;
import com.docaposte.ase.service.DepartmentService;
import com.docaposte.ase.util.CsvExtractorUtils;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class CsvPermissionService {

    private final DepartmentService departmentService;
    private final PermissionRepository permissionRepository;
    private final ProfileRepository profileRepository;
    private final ProfilePermissionRepository profilePermissionRepository;

    public CsvPermissionService(DepartmentService departmentService,
                                PermissionRepository permissionRepository,
                                ProfileRepository profileRepository,
                                ProfilePermissionRepository profilePermissionRepository) {
        this.departmentService = departmentService;
        this.permissionRepository = permissionRepository;
        this.profileRepository = profileRepository;
        this.profilePermissionRepository = profilePermissionRepository;
    }

    @Transactional
    public CreatePermissionDto readPermissionCsv(MultipartFile file, String departmentCode, String keycloakClientId)  {
        log.info("Starting permissions CSV import for department: {}", departmentCode);
        try {
            Department department = departmentService.findByCode(departmentCode);


            checkDepartment(department, departmentCode, keycloakClientId);

            CsvExtractorUtils.CsvData csvData = CsvExtractorUtils.extractHeadersAndFirstColumn(file);

            checkProfile(csvData.getHeaders());
            checkPermission(csvData.getFirstColumnValues());

            long nbPermissionsBefore = countPermissions(department);

            profilePermissionRepository.deleteAllByDepartment(department);

            Map<String, List<String>> permissionMap = CsvExtractorUtils.getAllProfilePermissions(file);

            permissionMap.forEach((profileCsvColumn, permissions) -> {
                permissions.forEach(permissionCode -> {
                    Permission permission = permissionRepository.findByCodePermission(permissionCode);
                    validatePermission(permission);
                    Profile profile = profileRepository.findByProfileCsvColumnIsNotNullAndProfileCsvColumn(profileCsvColumn);
                    addProfilePermission(department ,permission, profile);
                });
            });

            addAdminProfilePermissions(department);
            //Department is now responsible for its own permissions
            department.setPermissionDepartementId(department.getId());
            department.setEnabled(true);

            long nbPermissionsAfter = countPermissions(department);

            log.info("Finished permissions CSV import for department: {}", departmentCode);
            return CreatePermissionDto.builder()
                    .nbPermissionsBefore(nbPermissionsBefore)
                    .nbPermissionsAfter(nbPermissionsAfter)
                    .build();
        } catch (Exception e) {
            log.error("Error while reading permission CSV: ", e);
            throw new BadRequestArgumentsException("Error while reading permission CSV: " + e.getMessage());
        }
    }

    private void validatePermission(Permission permission) {
        if (isAdminPermission(permission)) {
            throw new BadRequestArgumentsException("Permission " + permission.getCodePermission() + " is not valid");
        }
    }

    private boolean isAdminPermission(Permission permission) {
        return permission.getGroup() != null &&
                StringUtils.equals(permission.getGroup().getGroupCode(), EnumPermissionGroup.ADMIN.name());
    }

    private long countPermissions(Department department) {
        return profilePermissionRepository.findAllByDepartment(department)
                .stream()
                .filter(pp -> !isAdminPermission(pp.getPermission()))
                .count();
    }

    private void addAdminProfilePermissions(Department department) {
        List<String> excludedAdminPermissioons = List.of(STRUCTURE_EDIT.name());
        Profile adminProfil = profileRepository.findByProfileCode(EnumProfile.ADMIN.name());
        permissionRepository.findAll()
            .stream()
            .filter(perm -> !excludedAdminPermissioons.contains(perm.getCodePermission()))
            .forEach(perm -> {
                addProfilePermission(department, perm, adminProfil);
            });
    }

    private void addProfilePermission(Department department, Permission permission, Profile profile) {
        ProfilePermission profilePermission = ProfilePermission.builder()
                .profile(profile)
                .permission(permission)
                .department(department)
                .build();
        // Ajoutez ici la logique pour sauvegarder ou traiter l'objet profilePermission
        profilePermissionRepository.save(profilePermission);
    }

    public void checkDepartment(Department department, String departmentCode, String keycloakClientId) {
        if (department == null) {
            throw new IllegalArgumentException(String.format("Department with code %s not found", departmentCode));
        }
        if (StringUtils.isBlank(department.getKeycloakClientId())) {
            throw new IllegalArgumentException("Department with code " + departmentCode + " is not configured with a client_id");
        }
        if (!StringUtils.equals(keycloakClientId, department.getKeycloakClientId())) { //KeycloakId = SecurityContext.getSecurityUser().getClientId()
            throw new IllegalArgumentException("Department with code " + departmentCode + " does not match client_id : "
                    + keycloakClientId + " != " + department.getKeycloakClientId());
        }
    }

    public void checkProfile(List<String> headers) {
        List<String> profileColumns = profileRepository.findAll()
                .stream()
                .map(Profile::getProfileCsvColumn)
                .toList();

        Optional<String> wrongProfile = headers.stream().filter(header -> !profileColumns.contains(header)).findAny();
        if (wrongProfile.isPresent()) {
            throw new BadRequestArgumentsException("At least one profile is not a valid profile : " + wrongProfile.get());
        }
    }

    public void checkPermission(List<String> rowsHeader) {
        List<String> permissionsCode = permissionRepository.findAll()
                .stream()
                .map(Permission::getCodePermission)
                .toList();

        Optional<String> wrongPermission = rowsHeader.stream().filter(permissionCode -> !permissionsCode.contains(permissionCode)).findAny();
        if (wrongPermission.isPresent()) {
            throw new BadRequestArgumentsException("At least one permission is not a valid permission : " + wrongPermission.get());
        }
    }
}

