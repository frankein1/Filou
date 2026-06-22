// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.*;
import java.util.stream.Collectors;

import com.docaposte.ase.enums.*;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Service;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.ChildUserPermissionDto;
import com.docaposte.ase.dto.ChildUserPermissionResponse;
import com.docaposte.ase.dto.ChildUserProjection;
import com.docaposte.ase.dto.DepartmentDto;
import com.docaposte.ase.dto.PermissionDto;
import com.docaposte.ase.dto.PermissionGroupDto;
import com.docaposte.ase.dto.PermissionLevelSummaryDto;
import com.docaposte.ase.dto.PermissionProfileSummaryDto;
import com.docaposte.ase.dto.PermissionSummaryDto;
import com.docaposte.ase.dto.ProfileDto;
import com.docaposte.ase.dto.ProfilePermissionLevelDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.dto.UserPermissionDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Permission;
import com.docaposte.ase.entity.PermissionGroup;
import com.docaposte.ase.entity.PermissionUserOverride;
import com.docaposte.ase.entity.Profile;
import com.docaposte.ase.entity.User;
import com.docaposte.ase.exceptions.groupFolders.BadRequestArgumentsException;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.DepartmentRepository;
import com.docaposte.ase.repository.PermissionRepository;
import com.docaposte.ase.repository.PermissionUserOverrideRepository;
import com.docaposte.ase.repository.ProfileRepository;
import com.docaposte.ase.repository.UserRepository;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.ForbiddenException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class PermissionService {

    private static final Integer MIN_LEVEL_PERMISSION = 0;
    private static final String CSV_SEPARATOR = ";";
    private static final String PERMISSION_GRANTED_LABEL = "1";
    private final ChildRepository childRepository;
    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;
    private final ProfileRepository profileRepository;
    private final DepartmentRepository departmentRepository;
    private final PermissionUserOverrideRepository permissionUserOverrideRepository;

    @Transactional
    public ChildUserPermissionResponse getChildrenPermissions() {
        ChildUserPermissionResponse childUserPermissionResponse = new ChildUserPermissionResponse();
        UserDto currentUser = SecurityContext.getUser();

        //Get all children related to current user
        Map<Long, Child> mapChildId = childRepository.getChildrenRelatedToUserId(currentUser.getIdUser())
                .stream().collect(Collectors.toMap(Child::getChildId, c -> c));

        //Get Users related to the previous children list and group by Child Id
        Map<Long, List<ChildUserProjection>> mapChildIdProjection =
                userRepository.getUsersRelatedToChildrenList(mapChildId.keySet())
                .stream()
                .filter(projection -> projection.getUserProfileType() != EnumProfileType.PROFESSIONAL)
                .collect(Collectors.groupingBy(ChildUserProjection::getChildId));

        List<PermissionGroupDto> visiblePermissionGroups =  getVisiblePermissionGroups();
        List<ChildUserPermissionDto> childUserPermissions = mapChildIdProjection.keySet().stream().map(childId -> {
            List<ChildUserProjection> userProjections = mapChildIdProjection.get(childId);
            Child child = mapChildId.get(childId);
            List<UserPermissionDto> userPermissions = userProjections.stream().map(userProjection -> {

                List<PermissionGroupDto> groupPermissions =
                        getGroupPermissions(userProjection.getUserId(), userProjection.getUserProfileId() ,child.getChildId(),
                                currentUser.getPermissionDepartementId());

                return UserPermissionDto.builder()
                        .lastName(userProjection.getUserFamilyName())
                        .firstName(userProjection.getUserFirstName())
                        .idUser(userProjection.getUserId())
                        .editable(!userProjection.getUserId().equals(currentUser.getIdUser()))
                        .permissionGroups(groupPermissions)
                        .profile(ProfileDto.builder().label(userProjection.getUserProfileLabel()).build())
                        .build();
            }).toList();

            return ChildUserPermissionDto.builder()
                    .child(child.toChildDto())
                    .profile(child.getUser() == null ? null : child.getUser().getProfile().toDto())
                    .userPermissions(userPermissions)
                    .build();
        }).toList();

        childUserPermissionResponse.setChildUserPermissions(childUserPermissions);
        childUserPermissionResponse.setPermissionGroups(visiblePermissionGroups);
        return childUserPermissionResponse;
    }

    private List<PermissionGroupDto> getVisiblePermissionGroups() {
        return permissionRepository.getAllPermissionGroups()
                .stream()
                .map(PermissionGroup::toDto)
                .filter(pg -> pg.isVisible())
                .toList();
    }

    private List<PermissionGroupDto> getGroupPermissions(Long userId, Long userProfileId, Long childId, Long idDepartment) {
        List<PermissionGroupDto> permissionGroups = new ArrayList<>();
        Map<String, List<Permission>> mapGroupPermissions = getPermissionForUserAndChild(userId, childId)
                .stream()
                .filter(p -> p.getGroup() != null)
                .collect(Collectors.groupingBy(perm -> perm.getGroup().getGroupCode()));

        List<PermissionGroupDto> visiblePermissionGroups = getVisiblePermissionGroups();
        for (PermissionGroupDto permGroup : visiblePermissionGroups) {
            String groupCode = permGroup.getGroupCode();
            List<Permission> permissions = mapGroupPermissions.get(groupCode);
            Integer maxUserLevel = null;
            if (permissions == null) {
                maxUserLevel = MIN_LEVEL_PERMISSION;
            } else {
                Optional<Permission> maxLevelPermOpt = permissions.stream().max(Comparator.comparingInt(Permission::getLevelPermission));
                if (maxLevelPermOpt.isPresent()) {
                    maxUserLevel = maxLevelPermOpt.get().getLevelPermission();
                } else {
                    maxUserLevel = MIN_LEVEL_PERMISSION;
                }
            }
            Integer maxProfileLevel = getMaxPermissionLevelForGroupAndProfile(userProfileId, groupCode, idDepartment);
            permissionGroups.add(PermissionGroupDto.builder()
                    .groupCode(groupCode)
                    .id(permGroup.getId())
                    .maxUserLevel(maxUserLevel)
                    .maxProfileLevel(maxProfileLevel)
                    .build());
        }
        return permissionGroups;
    }

    private Integer getMaxPermissionLevelForGroupAndProfile(Long userProfileId, String groupCode, Long idDepartment) {
        Optional<ProfilePermissionLevelDto> profilePermLevel = permissionRepository.getAllProfilesMaxPermissionLevel(idDepartment)
                .stream()
                .filter(p -> p.getPermissionGroupCode().equals(groupCode) &&
                        p.getProfileId().equals(userProfileId))
                .findFirst();
        if (profilePermLevel.isPresent()) {
            return profilePermLevel.get().getPermissionMaxLevel();
        }
        return MIN_LEVEL_PERMISSION;
    }

    public List<Permission> getPermissionForUser(Long idUser) {
        return permissionRepository.getPermissionsByUser(idUser, null,
                List.of(EnumPermissionType.USER.name(), EnumPermissionType.USER_CHILD.name()));
    }

    public List<Permission> getPermissionForUserAndChild(Long idUser, Long childId) {
        return  permissionRepository.getPermissionsByUser(idUser, childId,
                List.of(EnumPermissionType.CHILD.name(), EnumPermissionType.USER_CHILD.name()));
    }

    @Transactional
    public void updatePermissions(ChildUserPermissionDto childUserPermissionDto) {
        log.info("Updating permissions for child [childId : {}]", childUserPermissionDto.getChild().getChildId());
        ChildDto childDto = childUserPermissionDto.getChild();
        Child child = childRepository.getReferenceById(childDto.getChildId());
        UserDto currentUser = SecurityContext.getUser();

        //Check user has rights on child
        checkUserHasRightsOnChild(currentUser.getIdUser(), childDto.getChildId());

        childUserPermissionDto.getUserPermissions()
            .stream()
            .forEach(userPermission -> {
                Long idUserPerm = userPermission.getIdUser();
                User user = userRepository.findByIdUser(idUserPerm);
                //Check user has rights on child
                checkUserHasRightsOnChild(idUserPerm, childDto.getChildId());
                //Permission received
                List<PermissionGroupDto> updatedPermGroups = userPermission.getPermissionGroups();
                //Permissions from database
                List<PermissionGroupDto> existingPermGroups =
                        getGroupPermissions(idUserPerm, user.getProfile().getId(), childDto.getChildId(), currentUser.getPermissionDepartementId());

                updatePermissions(idUserPerm, childDto.getChildId(), existingPermGroups, updatedPermGroups);
            });
        child.setNeedNextcloudUpdate(true);
    }

    private void updatePermissions(Long idUser, Long idChild,
            List<PermissionGroupDto> existingPermGroups, List<PermissionGroupDto> updatedPermGroups) {
        existingPermGroups.forEach(existingPermGroup -> {
            Optional<PermissionGroupDto> updatedPermGroupOpt =
                    updatedPermGroups.stream().filter(pg -> pg.getGroupCode().equals(existingPermGroup.getGroupCode())).findFirst();
            if (updatedPermGroupOpt.isPresent()) {
                PermissionGroupDto updatedPermGroup = updatedPermGroupOpt.get();
                if (updatedPermGroup.getMaxUserLevel().equals(existingPermGroup.getMaxProfileLevel())) {
                    //User should have the same permissions as defined by its profile
                    deletePermissionsOverride(idUser, idChild, updatedPermGroup.getId());
                } else if (updatedPermGroup.getMaxUserLevel() < existingPermGroup.getMaxProfileLevel()){
                    deletePermissionsOverride(idUser, idChild, updatedPermGroup.getId());
                    createPermissionsOverride(idUser, idChild, existingPermGroup.getId(),
                            updatedPermGroup.getMaxUserLevel(), existingPermGroup.getMaxProfileLevel());
                } else {
                    throw new IllegalArgumentException("Rights level should not be higher than profile level, impossible to continue");
                }
            }
            //Do not do anything if missing
        });
    }

    private void createPermissionsOverride(Long idUser, Long idChild, Long groupId, Integer selecteUserLevel, Integer profilLevel) {
        List<Permission> permissionsByGroup = permissionRepository.getByGroupId(groupId);
        permissionsByGroup
            .stream()
            .filter(perm -> perm.getLevelPermission() > selecteUserLevel && perm.getLevelPermission() <= profilLevel)
            .forEach(permission -> {
                // Creating deny override permission for levels above selected user level
                PermissionUserOverride override = new PermissionUserOverride();
                override.setChild(childRepository.findByChildId(idChild));
                override.setUser(userRepository.findByIdUser(idUser));
                override.setPermission(permission);
                override.setOverrideType(PermissionOverrideType.DENY);
                permissionUserOverrideRepository.save(override);
            });
    }

    private void deletePermissionsOverride(Long idUser, Long idChild, Long permissionGroupId) {
        permissionRepository.deletePermissionOverride(idUser, idChild, permissionGroupId);
    }

    public void checkUserHasRightsOnChild(Long idUser, String childId) {
        if (NumberUtils.isCreatable(childId)) {
            checkUserHasRightsOnChild(idUser, Long.valueOf(childId));
        }
    }

    public void checkUserHasRightsOnChild(Long idUser, Long childId) {
        List<Long> childrenIds = childRepository.getChildrenRelatedToUserId(idUser)
                .stream().map(Child::getChildId).toList();
        if (!childrenIds.contains(childId)) {
            throw new IllegalArgumentException("User " + idUser + " has not right on the child id : " + childId);
        }
    }

    public List<PermissionGroupDto> getGroupsFromPermissionCodes(Set<String> permissionsCode) {
        return permissionRepository.
                getPermissionGroupsFromPermissionsCode(permissionsCode)
                .stream()
                .map(PermissionGroup::toDto)
                .toList();
    }

    public PermissionSummaryDto getPermissionsSummary(Long departmentId) {
        PermissionSummaryDto permissionSummaryDto = new PermissionSummaryDto();
        List<ProfileDto> profiles = profileRepository.findAllByOrderBySortOrderAsc()
                .stream()
                .filter(p -> !p.getProfileCode().equals(EnumProfile.ADMIN.name()))
                .map(Profile::toDto).toList();
        permissionSummaryDto.setProfiles(profiles);
        permissionSummaryDto.setPermissionProfileSummaryList(new ArrayList<>());
        Map<EnumProfile, List<Permission>> mapProfilePermissions =
                profiles.stream()
                .collect(Collectors.toMap(
                        p -> p.getCode(),
                        p -> permissionRepository.getPermissionsByProfile(p.getCode().name(), departmentId)));

        List<Permission> allPermissions = permissionRepository.findByDisplayTrueOrderBySortOrderAsc();
        Map<String, List<Permission>> mapPermissionsGathered = allPermissions.stream()
                .collect(Collectors.groupingBy(perm -> removeLastPart(perm.getCodePermission())));

        mapPermissionsGathered.keySet().forEach(permissionCode -> {
            PermissionProfileSummaryDto permissionProfileSummaryDto = new PermissionProfileSummaryDto();
            permissionSummaryDto.getPermissionProfileSummaryList().add(permissionProfileSummaryDto);
            List<Permission> featurePermissions = mapPermissionsGathered.get(permissionCode);
            List<PermissionDto> featurePermissionsDto = featurePermissions.stream().map(p -> p.toDto()).toList();
            permissionProfileSummaryDto.setPermissions(featurePermissionsDto);

            permissionProfileSummaryDto.setSortOrder(featurePermissions.get(0).getSortOrder());
            Map<String, PermissionLevelSummaryDto> mapRights = new HashMap<>();
            permissionProfileSummaryDto.setMapRightLevels(mapRights);
            profiles.stream().forEach(profile -> {
                List<Permission> permissionsForProfile = mapProfilePermissions.get(profile.getCode());
                List<Permission> featurePermissionsForProfile = new ArrayList<>(featurePermissions);
                featurePermissionsForProfile.retainAll(permissionsForProfile);
                PermissionLevelSummaryDto permissionLevelSummary = PermissionLevelSummaryDto.builder()
                        .view(containsPermissionWithLevel(featurePermissionsForProfile, EnumPermissionLevel.VIEW))
                        .edit(containsPermissionWithLevel(featurePermissionsForProfile, EnumPermissionLevel.EDIT))
                        .delete(containsPermissionWithLevel(featurePermissionsForProfile, EnumPermissionLevel.DELETE))
                        .build();
                mapRights.put(profile.getCode().name(), permissionLevelSummary);
            });
        });
        permissionSummaryDto.getPermissionProfileSummaryList().sort(Comparator.comparing(PermissionProfileSummaryDto::getSortOrder));
        return permissionSummaryDto;
    }


    private boolean containsPermissionWithLevel(List<Permission> permissions, EnumPermissionLevel level) {
        return permissions.stream().anyMatch(p -> EnumPermissionLevel.fromId(p.getLevelPermission()) == level);
    }

    public String removeLastPart(String permission) {
        int lastUnderscoreIndex = permission.lastIndexOf("_");
        if (lastUnderscoreIndex != -1) {
            return permission.substring(0, lastUnderscoreIndex);
        }
        return permission;
    }

    public String keepLastPart(String permission) {
        int lastUnderscoreIndex = permission.lastIndexOf("_");
        if (lastUnderscoreIndex != -1) {
            return permission.substring(lastUnderscoreIndex + 1, permission.length());
        }
        return permission;
    }

    public List<DepartmentDto> getDepartmentsWithPermission() {
        return permissionRepository.getDepartmentsWithPermission()
                .stream()
                .map(Department::toDto)
                .toList();
    }


    public Permission findByPermissionCode(String permission){
        return permissionRepository.findByCodePermission(permission);
    }

    public void checkClientHasRightOnDepartment(String clientId, String codeDepartement) {
        Department department = departmentRepository.findByCode(codeDepartement);
        if (department == null) {
            throw new BadRequestArgumentsException("Unkonwn department with code " + codeDepartement);
        }
        if (department.getKeycloakClientId() == null) {
            throw new ForbiddenException("Client ID is not configured for department " + codeDepartement);
        }
        if (clientId == null || !clientId.equals(department.getKeycloakClientId())) {
            throw new ForbiddenException("Client ID is not configured or does not match the one in the request "
                    + clientId + " != " + department.getKeycloakClientId());
        }
    }

    public String getPermissionsSummaryAsCsv(String departmentCode) {
        Department department = departmentRepository.findByCode(departmentCode);
        if (department == null) {
            throw new BadRequestArgumentsException("Unkonwn department with code " + departmentCode);
        }
        PermissionSummaryDto summary = getPermissionsSummary(department.getId());
        List<String> profiles = summary.getProfiles()
                .stream()
                .map(p -> p.getProfileCsvColumn())
                .toList();
        StringBuilder sb = new StringBuilder("Permission" + CSV_SEPARATOR);
        sb.append(String.join(CSV_SEPARATOR, profiles)).append(System.lineSeparator());


        for (PermissionProfileSummaryDto summaryProfile : summary.getPermissionProfileSummaryList()) {
            for (PermissionDto perm : summaryProfile.getPermissions()) {
                EnumPermissionLevel level = EnumPermissionLevel.fromId(perm.getLevel());
                sb.append(perm.getCode()).append(CSV_SEPARATOR);
                for (ProfileDto profile : summary.getProfiles()) {
                    PermissionLevelSummaryDto dto = summaryProfile.getMapRightLevels().get(profile.getCode().name());
                    if (dto.isView() && level == EnumPermissionLevel.VIEW
                            || dto.isEdit() && level == EnumPermissionLevel.EDIT
                            || dto.isDelete() && level == EnumPermissionLevel.DELETE) {
                        sb.append(PERMISSION_GRANTED_LABEL);
                    }
                    sb.append(CSV_SEPARATOR);
                }
                sb.deleteCharAt(sb.length() - 1);

                sb.append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    public PermissionUserOverride findByUserAndPermission(User user, Permission permission) {
        return permissionUserOverrideRepository.findByUserAndPermission(user, permission);
    }

    public void save(PermissionUserOverride permOverride) {
        permissionUserOverrideRepository.save(permOverride);
    }

    public void delete(PermissionUserOverride override) {
        permissionUserOverrideRepository.delete(override);
    }
}
