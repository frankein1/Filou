// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.docaposte.ase.dto.AclDto;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.ChildUserProjection;
import com.docaposte.ase.dto.DocumentDto;
import com.docaposte.ase.dto.DocumentGroupDto;
import com.docaposte.ase.dto.FamilyDto;
import com.docaposte.ase.dto.FolderDto;
import com.docaposte.ase.dto.GroupToAssignDto;
import com.docaposte.ase.dto.ProfessionalDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.DocumentCategory;
import com.docaposte.ase.entity.Permission;
import com.docaposte.ase.enums.EnumNextcloudAcl;
import com.docaposte.ase.enums.EnumNextcloudAclType;
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.nextcloud.NextcloudFileContext;
import com.docaposte.ase.repository.DocumentCategoryRepository;
import com.docaposte.ase.service.nextcloud.NextcloudFileService;
import com.docaposte.ase.service.nextcloud.NextcloudUserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class NextcloudUpdateService {

    private static final String GROUP_DEFAULT_PERMISSIONS = "wsd";
    private static final String SOUVENIRS_CATEGORY = "Souvenirs";

    private final ChildService childService;
    private final ChildProfessionalService childProfessionalService;
    private final ProfessionalService professionalService;
    private final FamilyService familyService;
    private final ChildFamilyService childFamilyService;
    private final NextcloudUserService nextcloudUserService;
    private final NextcloudFileService nextcloudFileService;
    private final DocumentCategoryRepository documentCategoryRepository;
    private final UserService userService;
    private final PermissionService permissionService;
    protected final TransactionTemplate transactionTemplate;

    @Value("${app.nextcloud.user}")
    protected String nextcloudAdmin;

    @Value("${app.nextcloud.extra-users:}")
    protected String[] nextcloudExtraAdmins;

    public void doNextcloudUpdate(ProfessionalDto pro) {
        log.info("Start processing pro {}", pro.getId());
        UserDto userDto = pro.getUserDto();

        // Skip Keycloak/Nextcloud if no email
        if (pro.getPerson() == null || StringUtils.isBlank(pro.getPerson().getEmail())) {
            log.info("Pro {} has no email, skipping Keycloak/Nextcloud creation", pro.getExternalId());
            professionalService.setUpdateNextcloudDone(pro);
            return;
        }

        // Create user in Keycloak if not already done (e.g. created via CSV import)
        if (userDto.getKeycloakId() == null) {
            log.info("Pro {} has no Keycloak account, creating it now", pro.getExternalId());
            try {
                userService.createUserInKeycloak(userDto.getIdUser(), pro.getPerson());
            } catch (Exception e) {
                log.error("Error creating user in Keycloak for pro {}", pro.getExternalId(), e);
                return;
            }
        } else {
            // User already has a Keycloak account – verify email is in sync (may have changed via CSV)
            try {
                userService.syncEmailWithKeycloakIfNeeded(userDto.getIdUser());
            } catch (Exception e) {
                log.error("Error syncing email with Keycloak for pro {}", pro.getExternalId(), e);
            }
        }

        // Reload user to get up-to-date nextcloudId (may have just been set)
        String nextcloudId = userDto.getNextcloudId();
        if (nextcloudId == null) {
            nextcloudId = userService.findByIdUser(userDto.getIdUser()).getNextcloudId();
        }

        nextcloudUserService.createUser(nextcloudId, pro.getPerson(), true);
        professionalService.setUpdateNextcloudDone(pro);
        log.info("Finished processing pro {}", pro.getExternalId());
    }

    public void doNextcloudUpdateForFamily(FamilyDto familyDto) {
        log.info("Start processing family {}", familyDto.getIdFamily());

        Boolean isEnableToCreate = familyService.shouldCreateUserForFamily(familyDto.getRelationCode());

        if (familyDto.getPerson().getEmail() != null && !familyDto.getPerson().getEmail().isEmpty()
                && familyDto.getUser() != null) {

            UserDto userDto = familyDto.getUser();

            // Create user in Keycloak if not already done (e.g. created via CSV import)
            if (userDto.getKeycloakId() == null) {
                log.info("Family {} has no Keycloak account, creating it now", familyDto.getIdFamily());
                try {
                    userService.createUserInKeycloak(userDto.getIdUser(), familyDto.getPerson());
                } catch (Exception e) {
                    log.error("Error creating user in Keycloak for family {}", familyDto.getIdFamily(), e);
                    return;
                }
            } else {
                // User already has a Keycloak account – verify email is in sync (may have changed via CSV)
                try {
                    userService.syncEmailWithKeycloakIfNeeded(userDto.getIdUser());
                } catch (Exception e) {
                    log.error("Error syncing email with Keycloak for family {}", familyDto.getIdFamily(), e);
                }
            }

            if (isEnableToCreate || childFamilyService.hasLeastOneParentalAuthority(familyDto.getIdFamily())) {
                // Reload nextcloudId (may have just been set during Keycloak creation)
                String nextcloudId = userDto.getNextcloudId();
                if (nextcloudId == null) {
                    nextcloudId = userService.findByIdUser(userDto.getIdUser()).getNextcloudId();
                }
                nextcloudUserService.createUser(nextcloudId, familyDto.getPerson(), true);
            } else {
                log.info("Family {} has no parental authority", familyDto.getIdFamily());
            }
        } else {
            log.info("User for family ID {} not created", familyDto.getIdFamily());
        }
        familyService.setUpdateNextcloudDone(familyDto);
        log.info("Finished processing family {}", familyDto.getIdFamily());
    }

    public void doNextcloudUpdate(ChildDto childDto) throws IOException, ParseException {
        log.info("Start processing child {}", childDto.getChildId());
        nextcloudUserService.createGroupFolders(childDto.getNextcloudGroup(), true);
        nextcloudUserService.createGroupUsers(childDto.getNextcloudGroup(), true);
        nextcloudUserService.assignGroupFolder(GroupToAssignDto.builder()
                .groupFolder(childDto.getNextcloudGroup())
                .skipAlreadyExists(true)
                .groupUser(childDto.getNextcloudGroup())
                .privileges(GROUP_DEFAULT_PERMISSIONS)
                .build());

        assignAdvancedPersmissions(childDto);

        //Create subfolders
        String nameGroupFolder = childDto.getNextcloudGroup();

        createFoldersAndDocuments(nameGroupFolder, childDto, false);

        setPermissionsOnFolders(childDto);

        childService.setNeedNextcloudUpdate(childDto, false);


        log.info("Finished processing child {}", childDto.getChildId());
    }

    private void assignAdvancedPersmissions(ChildDto childDto) {
        try {
            // Assign advanced permissions to all admin accounts
            nextcloudUserService.assignGroupFolderAdvancedPersmissions(childDto.getNextcloudGroup(), nextcloudAdmin);
            if (nextcloudExtraAdmins != null) {
                for (String extraAdmin : nextcloudExtraAdmins) {
                    nextcloudUserService.assignGroupFolderAdvancedPersmissions(childDto.getNextcloudGroup(), extraAdmin);
                }
            }
            userService.getUsersRelatedToChild(childDto.getChildId())
                .stream()
                .filter(u -> u.getUserProfileCode().equals(EnumProfile.REFERENT.name()))
                .forEach(u -> {
                    nextcloudUserService.assignGroupFolderAdvancedPersmissions(childDto.getNextcloudGroup(), u.getNextcloudId());
                });
        } catch (Exception e) {
            log.error("Error setting advanced persmissions", e);
        }
    }

    private void setPermissionsOnFolders(ChildDto childDto) throws IOException, ParseException {
        List<ChildUserProjection> usersRelatedToChild = userService.getUsersRelatedToChild(childDto.getChildId());

        List<UserDto> users = usersRelatedToChild.stream().map(userProjection -> {
            List<Permission> permissions = permissionService.getPermissionForUserAndChild(userProjection.getUserId(), userProjection.getChildId());
            return UserDto.builder()
                    .nextcloudId(userProjection.getNextcloudId())
                    .idUser(userProjection.getUserId())
                    .permissions(permissions.stream().map(Permission::getCodePermission).collect(Collectors.toSet()))
                    .build();
        })
            .filter(u -> nextcloudUserService.userExists(u.getNextcloudId()))
            .toList();

        List<String> usersAlreadyInGroup = nextcloudUserService.listUsersOfGroup(childDto.getNextcloudGroup());
        // Add users in the child group
        users.forEach(user -> {
            nextcloudUserService.addUserToGroup(user.getNextcloudId(), childDto.getNextcloudGroup());
            usersAlreadyInGroup.remove(user.getNextcloudId());
        });
        usersAlreadyInGroup.forEach(id -> nextcloudUserService.removeUserFromGroup(id, childDto.getNextcloudGroup()));

        //Give specific rights for each user on each sub folder
        List<DocumentGroupDto> documentCategories =  documentCategoryRepository.findAll().stream()
                .map(DocumentCategory::toDocumentGroup)
                .distinct()
                .toList();
        for(DocumentGroupDto documentGroup : documentCategories) {
            List<AclDto> aclList = new ArrayList<>();
            users.forEach(user -> {
                EnumNextcloudAcl acl = findAclFromPermission(documentGroup, user.getPermissions());
                log.info("User {} and child {} - setting Nextcloud permission {} on folder {}",
                        user.getIdUser(), childDto.getChildId(), acl, documentGroup.getCategory());
                aclList.add(AclDto.builder()
                        .groupOrUser(user.getNextcloudId())
                        .permission(acl)
                        .type(EnumNextcloudAclType.USER)
                        .build());

            });
            nextcloudFileService.setPermissions(new NextcloudFileContext(childDto), aclList, documentGroup.getCategory());
        }
    }

    private EnumNextcloudAcl findAclFromPermission(DocumentGroupDto documentGroup, Set<String> permissions) {
        String permissionPrefix = documentGroup.getPermissionCode();
        List<String> permsForCategory = permissions.stream()
                .filter(perm -> perm.startsWith(permissionPrefix))
                .toList();
        if (permsForCategory.contains(permissionPrefix + "_DELETE")) {
            return EnumNextcloudAcl.WRITE_DELETE;
        } else if (permsForCategory.contains(permissionPrefix + "_EDIT")) {
            return EnumNextcloudAcl.WRITE;
        } else if (permsForCategory.contains(permissionPrefix + "_VIEW")) {
            return EnumNextcloudAcl.READ_ONLY;
        }
        return EnumNextcloudAcl.NO_RIGHT;
    }

    public void createFoldersAndDocuments(String nameGroupFolder, ChildDto childDto, boolean createDocuments) throws IOException {
        Map<String, List<DocumentCategory>> mapCategoryDocument =
                documentCategoryRepository.findAll().stream().collect(Collectors.groupingBy(cat -> cat.getCategoryLabel()));
        List<DocumentDto> existingDocuments = nextcloudFileService.listDocuments(new NextcloudFileContext(childDto));
        mapCategoryDocument.keySet().forEach(category -> {
            try {
                FolderDto folder = FolderDto.builder()
                        .path(nameGroupFolder)
                        .skipAlreadyExists(true)
                        .name(category)
                        .build();
                if (!nextcloudFileService.isFolderAlreadyExists(folder, existingDocuments)) {
                    nextcloudFileService.createSubFolders(folder, new NextcloudFileContext(childDto));
                }
                List<DocumentCategory> documents = mapCategoryDocument.get(category);
                if (createDocuments || category.equals(SOUVENIRS_CATEGORY)) {
                    for (DocumentCategory document : documents) {
                        FolderDto subFolder = FolderDto.builder()
                                .path(Path.of(nameGroupFolder, category).toString())
                                .skipAlreadyExists(true)
                                .name(document.getDocumentName())
                                .build();
                        if (!nextcloudFileService.isFolderAlreadyExists(subFolder, existingDocuments)) {
                            nextcloudFileService.createSubFolders(subFolder, new NextcloudFileContext(childDto));
                        }
                    }
                }
            } catch (Exception e) {
                log.error("Error creating folder for child " + childDto.getChildId(), e);
            }
        });
    }

    @Transactional
    public void updateProChildren(Long professionalId) {
        List<Child> children = childProfessionalService.getByChildrenProfessional(professionalId);
        children.forEach(child -> {
            child.setNeedNextcloudUpdate(true);
            childService.save(child);
        });
    }

    @Async
    public void doAsyncProfessionalUpdate(Long professionalId) {
        if (professionalId == null) {
            log.warn("Impossible to proceed Nextcloud update for Professionals because professional id is null");
            return;
        }
        log.info("Processing Nextcloud update for professional " + professionalId);
        ProfessionalDto proDto = professionalService.findDtoById(professionalId);
        doNextcloudUpdate(proDto);
        List<Child> children = childProfessionalService.getByChildrenProfessional(professionalId);
        children.forEach(child -> {
            try {
                doAsyncChildUpdate(child.getChildId());
            } catch (Exception e) {
                log.error("Error doing Nextcloud Update for child " + child.getChildId(), e);
            }
        });
    }

    @Async
    public void doAsyncChildFamily(Long familyId) {
        transactionTemplate.execute(status -> {
            FamilyDto familyDto = familyService.findByFamilyId(familyId).toFamilyDto();
            log.info("Processing Nextcloud update for family " + familyDto.getIdFamily());
            try {
                doNextcloudUpdateForFamily(familyDto);
            } catch (Exception e) {
                log.error("Error doing Nextcloud Update for child " + familyDto.getIdFamily(), e);
                status.setRollbackOnly();
            }
            return null;
        });
    }

    @Async
    public void doAsyncChildUpdate(Long childId) {
        transactionTemplate.execute(status -> {
            ChildDto child = childService.findByChildId(childId).toChildDto();
            log.info("Processing Nextcloud update for child " + child.getChildId());
            try {
                doNextcloudUpdate(child);
            } catch (Exception e) {
                log.error("Error doing Nextcloud Update for child " + child.getChildId(), e);
                status.setRollbackOnly();
            }
            return null;
        });
    }
}
