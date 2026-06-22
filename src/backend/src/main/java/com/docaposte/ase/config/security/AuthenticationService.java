// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.config.security;

import static com.docaposte.ase.enums.EnumPermission.*;

import java.time.LocalDate;
import java.util.*;

import com.docaposte.ase.dto.StructureDto;
import com.docaposte.ase.enums.EnumPermission;
import com.docaposte.ase.manager.StructureManager;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.docaposte.ase.dto.DepartmentDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Permission;
import com.docaposte.ase.entity.User;
import com.docaposte.ase.enums.ApiTypeError;
import com.docaposte.ase.exception.ForbiddenException;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.service.AnswerFormService;
import com.docaposte.ase.service.DepartmentService;
import com.docaposte.ase.service.PermissionService;
import com.docaposte.ase.service.UserService;
import com.docaposte.ase.util.CommonUtils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private static final String NEXTCLOUD_TOKEN = "Nextcloud-Token";
    private static final String CHILD_ID = "Child-Id";

    public static final String MDC_USER_ID = "user_id";
    public static final String MDC_CHILD_ID = "child_id";
    private static final String CLAIM_ID = "sub";
    private static final String CLAIM_CLIENT_ID = "client_id";
    private static final String CLAIM_AUTORIZED_PARTY = "azp";

    @Value("${app.admin.client-id:}")
    private String adminClientId;
    @Value("${app.default-department-code}")
    private String defaultPermissionDepartmentCode;

    private final ChildRepository childRepository;
    private final UserService userService;
    private final PermissionService permissionService;
    private final AnswerFormService answerFormService;
    private final DepartmentService departmentService;
    private final StructureManager structureManager;

 // Définir une liste de permissions
    private final static List<String> DOCUMENT_REQUIRED_PERMISSIONS = List.of(
            "DOC_ADMINISTRATIVE_VIEW", "DOC_ASE_VIEW", "DOC_ASE_VIEW", "DOC_EDUCATION_VIEW",
             "DOC_HEALTH_VIEW", "DOC_LEGAL_VIEW", "DOC_OTHER_VIEW", "SOUVENIR_VIEW");

    public SecurityUserDto createSecurityUser(Jwt jwt) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        MDC.clear();
        String azp = jwt.getClaimAsString(CLAIM_AUTORIZED_PARTY);
        String clientId = jwt.getClaimAsString(CLAIM_CLIENT_ID);

        if (azp != null && clientId != null && azp.equals(clientId)) {
            //Server token for client
            Set<String> permissions = null;
            if (StringUtils.isNoneBlank(adminClientId) && clientId.equalsIgnoreCase(adminClientId)) {
                permissions = Set.of(ADMIN_EDIT.name());
            } else {
                permissions = Set.of(CSV_IMPORT.name(), AUTONOMY_IMPORT.name(), CONTACT_IMPORT.name());
            }
            SecurityUserDto securityUser = new SecurityUserDto(jwt, permissions);

            securityUser.setClientId(azp);
            MDC.put(MDC_USER_ID, azp);
            return securityUser;
        } else {
            //UI User token
            String keycloakId = jwt.getClaimAsString(CLAIM_ID);

            // Set user_id in the log context
            MDC.put(MDC_USER_ID, keycloakId);

            //Get user and permission from database
            UserDto userDto = userService.getUser(keycloakId);

            checkDepartmentEnabled(userDto);

            //Nextcloud Token from headers
            userDto.setNextcloudToken(request.getHeader(NEXTCLOUD_TOKEN));

            //Child-Id from headers
            if (userDto.getChildId() == null) {
                //Don't need to read child-id from request if user is a child
                addAndValidateChildFromRequest(userDto, request);
            }

            addPermissions(userDto);
            addStructureInfos(userDto);

            SecurityUserDto securityUser = new SecurityUserDto(jwt, userDto.getPermissions());
            securityUser.setUserDto(userDto);
            securityUser.setClientId(azp);
            return securityUser;
        }
    }

    private void addStructureInfos(UserDto userDto) {
        List<StructureDto> structures = structureManager.getStructuresWithAdminRights(userDto.getIdUser());
        userDto.setStructures(structures);
    }

    private void checkDepartmentEnabled(UserDto user) {
        DepartmentDto userDepartment = user.getDepartment();
        if (!BooleanUtils.isTrue(userDepartment.getEnabled())) {
            log.warn("User department {} is not enabled for user id : {}", userDepartment.getCode(), user.getIdUser());
            throw new ForbiddenException("Department not enabled", ApiTypeError.DEPARTMENT);
        }
        DepartmentDto defaultDepartment = departmentService.findDtoByCode(defaultPermissionDepartmentCode);
        if (defaultDepartment == null ||
                (!BooleanUtils.isTrue(defaultDepartment.getEnabled())
                  && defaultDepartment.getId().equals(userDepartment.getPermissionDepartmentId()))) {
            //If department for permissions is the default one and it is not enabled
            //This use case happens when user department do not have its own permissions
            log.warn("User department {} is not enabled for user id : {}", user.getDepartment().getCode(), user.getIdUser());
            throw new ForbiddenException("Department not enabled", ApiTypeError.DEPARTMENT);
        }
    }

    private void addPermissions(UserDto userDto) {
        userDto.setPermissions(new HashSet<>());

        User user = userService.findByIdUser(userDto.getIdUser());

        if(user != null && user.getCguValidationDate() == null) {
            return;
        }

        // User permissions
        List<Permission> permissionsTypeUser = permissionService.getPermissionForUser(userDto.getIdUser());
        userDto.getPermissions().addAll(
                permissionsTypeUser
                .stream().map(Permission::getCodePermission).toList());

        // Child permissions
        if (userDto.getChild() != null) {
            userDto.getPermissions().addAll(
                    permissionService.getPermissionForUserAndChild(userDto.getIdUser(), userDto.getChild().getChildId())
                    .stream().map(Permission::getCodePermission).distinct().toList());
            processPermissionsAutonomy(userDto);
        }
        userDto.setPermissionsGroups(
                permissionService.getGroupsFromPermissionCodes(userDto.getPermissions())
                .stream().map(pg -> pg.getNavigationCode())
                .toList());
    }

    private void processPermissionsAutonomy(UserDto userDto) {
        if (userDto.getChild() != null && !CommonUtils.hasAgeForAutonomy(userDto.getChild())) {
            userDto.getPermissions().remove(AUTONOMY_LIST_VIEW.name());
            userDto.getPermissions().remove(AUTONOMY_MANAGE_VIEW.name());
        }
    }

    private void addAndValidateChildFromRequest(UserDto userDto, HttpServletRequest request) {
        String childIdRequest = request.getHeader(CHILD_ID);
        if (childIdRequest == null) {
            childIdRequest = CommonUtils.extractParameterFromRequest(request, "childId");
        }
        if (childIdRequest != null && StringUtils.isNumeric(childIdRequest)) {
            Long childId = Long.valueOf(childIdRequest);
            //Set childId in the log context
            MDC.put(MDC_CHILD_ID, String.valueOf(childId));
            Optional<Child> childOpt = childRepository.findById(childId);
            if (childOpt.isEmpty()) {
                throw new IllegalArgumentException("The child with id : " + childId + " does not exist");
            }
            permissionService.checkUserHasRightsOnChild(userDto.getIdUser(), childId);
            Child child = childOpt.get();
            userDto.setChild(child.toChildDto());
            userDto.setChildId(childId);
        }
    }

    public boolean hasDocumentPermissions(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(DOCUMENT_REQUIRED_PERMISSIONS::contains);
    }
}
