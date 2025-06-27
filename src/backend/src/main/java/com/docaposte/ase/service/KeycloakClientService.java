// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.net.URI;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.jboss.resteasy.client.jaxrs.ResteasyClientBuilder;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.ClientResource;
import org.keycloak.admin.client.resource.GroupResource;
import org.keycloak.admin.client.resource.GroupsResource;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleScopeResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.GroupRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.UserCreationDto;
import com.docaposte.ase.dto.KeycloakGroupDto;
import com.docaposte.ase.dto.PersonDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.exceptions.UserNotFoundInKeycloackException;
import com.docaposte.ase.http.interceptor.RateLimiterInterceptor;
import com.docaposte.ase.mail.PasswordGen;

import jakarta.annotation.PostConstruct;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakClientService {

    public static final String GROUP_DEPT_PREFIX = "DEPT_";
    private static final Map<Integer, String> STATUS_MESSAGES = Map.of(409, "User already exists in Keycloak", 400,
            "Wrong request format", 403, "Rights are not sufficient to create user");
    public static final String NEXTCLOUD_USERS_GROUP = "nextcloud-users";
    public static final String NEXTCLOUD_ADMINS_GROUP = "nextcloud-admins";

    @Value("${app.proxy.host:}")
    private String proxyHost;

    @Value("${app.proxy.port:0}")
    private Integer proxyPort;

    @Value("${app.proxy.enabled:false}")
    private Boolean proxyEnabled;

    @Value("${app.keycloak.client-secret}")
    private String clientSecret;

    @Value("${app.keycloak.client-id}")
    private String clientId;

    @Value("${app.keycloak.server-url}")
    private String serverUrl;

    @Value("${app.keycloak.realm}")
    private String realm;

    @Value("${app.keycloak.grant-type}")
    private String grantType;

    @Value("${app.keycloak.default-role}")
    private String defaultRole;

    @Value("${app.user.default-password:}")
    private String userDefaultPassword;

    @Value("${app.keycloak.temporary-password}")
    private Boolean temporaryPassword;

    @Value("${app.keycloak.required-actions}")
    private List<String> requiredActions;

    @Value("${app.keycloak.allow-admin-group}")
    private boolean allowAdminGroup;

    private Keycloak keycloak;
    private final RateLimiterInterceptor rateLimiterInterceptor;

    @PostConstruct
    public void init() {
        ClientBuilder builder = ClientBuilder.newBuilder();
        if (Boolean.TRUE.equals(proxyEnabled) && builder instanceof ResteasyClientBuilder resteasyClientBuilder) {
            resteasyClientBuilder.defaultProxy(proxyHost, proxyPort);
        }
        builder.register(rateLimiterInterceptor);
        keycloak = KeycloakBuilder.builder().grantType(grantType).serverUrl(serverUrl).realm(realm).clientId(clientId)
                .resteasyClient(builder.build()).clientSecret(clientSecret).build();
    }

    public Keycloak getKeycloakInstance() {
        return keycloak;
    }

    public List<RoleRepresentation> getAllRealmRoles() {
        return keycloak.realm(realm).roles().list();
    }

    public List<String> getClientRoles(String clientId) {
        ClientResource clientResource = getClientById(clientId);
        return clientResource.roles().list().stream().map(role -> role.getName()).toList();
    }

    private ClientResource getClientById(String clientId) {
        String clientUUID = keycloak.realm(realm).clients().findByClientId(clientId).get(0).getId();
        return keycloak.realm(realm).clients().get(clientUUID);
    }

    private String getClientUUID(String clientId) {
        return keycloak.realm(realm).clients().findByClientId(clientId).get(0).getId();
    }

    public List<String> getAllGroups() {
        return keycloak.realm(realm).groups().groups().stream().map(c -> c.getName()).toList();
    }

    public RoleRepresentation findRealmRoleByName(String roleName) {
        return keycloak.realm(realm).roles().get(roleName).toRepresentation();
    }

    public List<UserRepresentation> findAllUsers() {
        return keycloak.realm(realm).users().list();
    }

    public List<UserRepresentation> findUserByEmail(String email) {
        List<UserRepresentation> users = null;
        try {
            users = keycloak.realm(realm).users().searchByEmail(email, true);
        } catch (Exception _) {
            throw new UserNotFoundInKeycloackException();
        }
        if (users == null) {
            throw new UserNotFoundInKeycloackException();
        }
        return users;
    }

    public UserRepresentation findUserById(String id) {
        try {
            return keycloak.realm(realm).users().get(id).toRepresentation();
        } catch (NotFoundException _) {
            log.debug("User does not exist");
            return null;
        }
    }

    public void deleteUser(String id) {
        keycloak.realm(realm).users().delete(id);
    }

    public void deleteUserFromKeycloakId(String keycloakId) {
        UserRepresentation userKeycloak = findUserById(keycloakId);
        if (userKeycloak == null) {
            log.warn("User does not exist in Keycloak, it can not be deleted");
        } else {
            String id = userKeycloak.getId();
            deleteUser(id);
            log.info("Deleting user in Keycloak {}", id);
        }
    }

    public void enableDisableUser(String email, boolean enable) {
        UserRepresentation user = findUserByEmail(email).get(0);
        user.setEnabled(enable);
        keycloak.realm(realm).users().get(user.getId()).update(user);
    }

    public void assignRole(String userId, RoleRepresentation roleRepresentation) {
        keycloak.realm(realm).users().get(userId).roles().realmLevel().add(List.of(roleRepresentation));
    }

    public void createUser(PersonDto person, UserCreationDto userAccount, boolean skipAlreadyExists) throws KeycloakException {
        if (StringUtils.isBlank(person.getEmail())) {
            throw new IllegalArgumentException("Email should not be empty to create user");
        }
        // Define user
        UserRepresentation user = new UserRepresentation();
        user.setEnabled(true);
        user.setUsername(person.getEmail());
        user.setFirstName(person.getFirstName());
        user.setLastName(person.getLastName());
        user.setEmail(person.getEmail());
        user.setRequiredActions(requiredActions);

        // Get realm
        RealmResource realmResource = keycloak.realm(realm);

        //Check group list first to avoid creating user if groups are not valid
        List<KeycloakGroupDto> groupsToJoin = getGroupsToJoin(person.getDepartmentCode(), Set.of(NEXTCLOUD_USERS_GROUP));

        UsersResource usersRessource = realmResource.users();
        List<UserRepresentation> users = usersRessource.searchByEmail(person.getEmail(), true);
        if (!users.isEmpty()) {
            if (skipAlreadyExists && users.size() == 1 && users.get(0).getUsername().equalsIgnoreCase(person.getEmail())) {
                String id = users.get(0).getId();
                log.warn("User {} already exists in Keycloak but we continue", id);
                userAccount.setKeycloakId(id);
                return;
            } else {
                int statusAlreadyExist = 409;
                throw new KeycloakException(STATUS_MESSAGES.get(statusAlreadyExist), statusAlreadyExist);
            }
        }
        try (Response response = usersRessource.create(user)) {
            String userId = CreatedResponseUtil.getCreatedId(response);
            log.info("User {} created in Keycloak", userId);
            userAccount.setKeycloakId(userId);
            UserResource userResource = usersRessource.get(userId);

            // Define password credential

            if (StringUtils.isNotBlank(userDefaultPassword)) {
                setPassword(userResource, userDefaultPassword);
                log.warn("User default password is used, should not use in production");
            }

            groupsToJoin.forEach(group -> userResource.joinGroup(group.getKeycloakId()));
            log.info("User {} added to keycloak groups {}", userId, groupsToJoin.stream().map(g -> g.getPath()).toList());
        } catch (WebApplicationException e) {
            int status = e.getResponse().getStatus();
            String message = STATUS_MESSAGES.get(status);
            if (message == null) {
                log.error("Unkown Keycloak error while creating user", e);
                message = "Unkown error";
            }
            throw new KeycloakException(message, status);
        }
    }

    private void setPassword(UserResource userResource, String password) {
        CredentialRepresentation passwordCred = new CredentialRepresentation();
        passwordCred.setType(CredentialRepresentation.PASSWORD);
        passwordCred.setTemporary(temporaryPassword);
        passwordCred.setValue(password);
        userResource.resetPassword(passwordCred);
    }

    public String setNewPassword(String keycloakId) throws KeycloakException {
        String password = null;
        boolean removeExistingCredentials = false;
        if (StringUtils.isNotBlank(userDefaultPassword)) {
            password = userDefaultPassword;
            removeExistingCredentials = true;
            log.warn("User default password is used, should not use in production");
        } else {
            password = PasswordGen.generatePassword();
        }
        updatePassword(keycloakId, password, removeExistingCredentials);
        return password;
    }

    public void updatePassword(String keycloakId, String newPassword, boolean removeExistingCredentials) throws KeycloakException {
        UserRepresentation user = findUserById(keycloakId);
        if (StringUtils.isBlank(newPassword)) {
            throw new IllegalArgumentException("Password should not be empty");
        } else if (user == null) {
            throw new UserNotFoundInKeycloackException();
        } else {
            // Get realm
            RealmResource realmResource = keycloak.realm(realm);

            UsersResource usersResource = realmResource.users();
            UserResource userResource = usersResource.get(user.getId());

            if (removeExistingCredentials) {
                userResource.credentials().forEach(credential -> {
                    userResource.removeCredential(credential.getId());
                });
            }
            setPassword(userResource, newPassword);
            log.info("Password updated for user with keycloak id {}", keycloakId);
        }
    }

    public void changeEmailAddress(String keycloakId, String newEmail) throws KeycloakException {
        UserRepresentation user = findUserById(keycloakId);

        List<UserRepresentation> usersWithNewMail = findUserByEmail(newEmail);

        if (user == null) {
            throw new UserNotFoundInKeycloackException();
        } else if (!usersWithNewMail.isEmpty() && !usersWithNewMail.getFirst().getId().equals(keycloakId)) {
            throw new KeycloakException("Another user with this email already exist, nothing will be updated");
        } else {
            user.setEmail(newEmail);
            user.setUsername(newEmail);

            // Get realm
            RealmResource realmResource = keycloak.realm(realm);

            UsersResource usersResource = realmResource.users();
            usersResource.get(user.getId()).update(user);
        }
    }

    private List<KeycloakGroupDto> getGroupsToJoin(String departmentCode, Set<String> groups) {
        // Assign groups to user
        List<KeycloakGroupDto> allKeycloakGroups = findAllGroups();
        List<KeycloakGroupDto> groupsToJoin = new ArrayList<>();

        List<KeycloakGroupDto> allowedGroups = new ArrayList<>();

        //Specific process for nextcloud-admins
        addNextcloudAdminsGroup(allowedGroups, allKeycloakGroups, groups);

        //Specific process for nextcloud-users
        allowedGroups.add(findKeycloakGroupByName(allKeycloakGroups, NEXTCLOUD_USERS_GROUP));

        for (String groupToJoin : groups) {
            KeycloakGroupDto subGroup = findKeycloakGroupByName(allowedGroups, groupToJoin);
            if (subGroup != null) {
                groupsToJoin.add(subGroup);
            } else {
                throw new IllegalArgumentException("Keycloak group does not exists : " +  groupToJoin);
            }
        }

        return groupsToJoin;
    }

    public void joinGroup(String group, Child child) {

        List<KeycloakGroupDto> allKeycloakGroups = getGroupsToJoin(child.getDepartment().getCode(), Set.of(group));

        String keycloakId = allKeycloakGroups.stream()
                .filter(g -> g.getName().equals(group))
                .map(KeycloakGroupDto::getKeycloakId)
                .findFirst()
                .orElse(null);

        keycloak.realm(realm).users().get(child.getUser().getKeycloakId()).joinGroup(keycloakId);
    }

    public void leaveGroup(String group, Child child) {

        List<KeycloakGroupDto> allKeycloakGroups = getGroupsToJoin(child.getDepartment().getCode(), Set.of(group));

        String keycloakId = allKeycloakGroups.stream()
                .filter(g -> g.getName().equals(group))
                .map(KeycloakGroupDto::getKeycloakId)
                .findFirst()
                .orElse(null);

        keycloak.realm(realm).users().get(child.getUser().getKeycloakId()).leaveGroup(keycloakId);
    }

    private void addNextcloudAdminsGroup(List<KeycloakGroupDto> allowedGroups,
                                         List<KeycloakGroupDto> allKeycloakGroups,
                                         Set<String> groupsToJoin) {
        if (allowAdminGroup && groupsToJoin.contains(NEXTCLOUD_ADMINS_GROUP)) {
            KeycloakGroupDto nextcloudAdminsGroup = findKeycloakGroupByName(allKeycloakGroups, NEXTCLOUD_ADMINS_GROUP);
            if (nextcloudAdminsGroup != null) {
                allowedGroups.add(nextcloudAdminsGroup);
            } else {
                log.warn("{} group does not exist in Keycloak", NEXTCLOUD_ADMINS_GROUP);
            }
        } else if (groupsToJoin.contains(NEXTCLOUD_ADMINS_GROUP) && !allowAdminGroup) {
            throw new IllegalArgumentException(NEXTCLOUD_ADMINS_GROUP + " is not allowed on this environment");
        }
    }

    private KeycloakGroupDto findKeycloakGroupByName(List<KeycloakGroupDto> keycloakGroups, String name) {
        Optional<KeycloakGroupDto> group = keycloakGroups.stream().filter(g -> g.getName().equals(name)).findFirst();
        return group.isPresent() ? group.get() : null;
    }

    public void createClientPermissions(String clientId, Set<String> permissionsToCreate) {
        ClientResource clientResource = getClientById(clientId);
        permissionsToCreate.forEach(perm -> clientResource.roles()
                .create(new RoleRepresentation(perm.toUpperCase(), StringUtils.EMPTY, false)));
        if (!permissionsToCreate.isEmpty()) {
            log.info("Permissions created in Keycloak {}", permissionsToCreate);
        }
    }

    public List<KeycloakGroupDto> findAllGroups() {
        List<KeycloakGroupDto> allGroups = new ArrayList<>();
        List<GroupRepresentation> keycloakGroups = keycloak.realm(realm).groups().groups();

        for (GroupRepresentation keycloakGroup : keycloakGroups) {
            KeycloakGroupDto group = new KeycloakGroupDto(keycloakGroup.getName());
            group.setKeycloakId(keycloakGroup.getId());
            group.setPath(keycloakGroup.getPath());
            allGroups.add(group);
            // Add sub groups
            GroupResource groupResource = keycloak.realm(realm).groups().group(keycloakGroup.getId());
            List<GroupRepresentation> subGroups = groupResource.getSubGroups(Integer.MIN_VALUE, Integer.MAX_VALUE,
                    true);
            for (GroupRepresentation subGroupKeycloak : subGroups) {
                KeycloakGroupDto subGroup = new KeycloakGroupDto(subGroupKeycloak.getName());
                subGroup.setKeycloakId(subGroupKeycloak.getId());
                subGroup.setPath(subGroupKeycloak.getPath());
                group.getSubGroups().add(subGroup);
            }
        }
        return allGroups;
    }

    public void associateGroupsAndRoles(String clientId, List<KeycloakGroupDto> groupsToCreate) {
        GroupsResource groupsResource = keycloak.realm(realm).groups();
        List<GroupRepresentation> topLevelGroups = groupsResource.groups();

        ClientResource clientResource = getClientById(clientId);
        Map<String, RoleRepresentation> mapRoleRepresentation = clientResource.roles().list().stream()
                .collect(Collectors.toMap(r -> r.getName(), r -> r));

        groupsToCreate.forEach(groupToCreate -> {
            // Create group if not exists
            GroupRepresentation keycloakGroup = createGroupIfNoExist(topLevelGroups, groupToCreate, groupsResource);

            // Get sub groups of the group
            GroupResource subGroupResource = groupsResource.group(keycloakGroup.getId());
            List<GroupRepresentation> keycloakSubGroups = subGroupResource.getSubGroups(Integer.MIN_VALUE,
                    Integer.MAX_VALUE, true);
            List<KeycloakGroupDto> subGroupsToCreate = groupToCreate.getSubGroups();

            subGroupsToCreate.forEach(subGroupToCreate -> {
                // Create sub group if not exists
                GroupRepresentation subGroup = createSubGroupIfNotExists(keycloakSubGroups, subGroupToCreate,
                        subGroupResource);

                // Map sub group with its permissions
                List<RoleRepresentation> permissionsToHave = subGroupToCreate.getPermissions().stream()
                        .map(mapRoleRepresentation::get).collect(Collectors.toList());
                RoleScopeResource groupRoleResource = groupsResource.group(subGroup.getId()).roles()
                        .clientLevel(getClientUUID(clientId));

                List<RoleRepresentation> permissionsMissing = new ArrayList<>(permissionsToHave);
                permissionsMissing.removeAll(groupRoleResource.listAll());
                groupRoleResource.add(permissionsMissing);
                if (!permissionsMissing.isEmpty()) {
                    log.info("Adding permissions {} to group {}", permissionsMissing, subGroup.getName());
                }

                List<RoleRepresentation> permissionsToRemove = new ArrayList<>(groupRoleResource.listAll());
                permissionsToRemove.removeAll(permissionsToHave);
                groupRoleResource.remove(permissionsToRemove);
                if (!permissionsToRemove.isEmpty()) {
                    log.info("Removing permissions {} to group {}", permissionsToRemove, subGroup.getName());
                }
            });
        });
    }

    private GroupRepresentation createSubGroupIfNotExists(List<GroupRepresentation> keycloakSubGroups,
                                                          KeycloakGroupDto subGroupToCreate, GroupResource subGroupResource) {
        Optional<GroupRepresentation> subGroupOptional = keycloakSubGroups.stream()
                .filter(g -> g.getName().equalsIgnoreCase(subGroupToCreate.getName())).findFirst();
        GroupRepresentation subGroup = null;
        if (subGroupOptional.isEmpty()) {
            subGroup = new GroupRepresentation();
            subGroup.setName(subGroupToCreate.getName());
            Response response = subGroupResource.subGroup(subGroup);
            String id = getGroupId(response);
            subGroup.setId(id);
        } else {
            subGroup = subGroupOptional.get();
        }
        return subGroup;
    }

    private String getGroupId(Response response) {
        try (response) {
            if (response.getStatusInfo().toEnum() == Status.CREATED) {
                URI location = response.getLocation();
                if (location != null) {
                    return Paths.get(location.getPath()).getFileName().toString();
                } else {
                    log.error("No location in response while creating keycloak group");
                }
            } else {
                log.error("Fail to create group with status " + response.getStatus() + ", details : "
                        + response.getStatusInfo());
            }
        }
        return null;
    }

    private GroupRepresentation createGroupIfNoExist(List<GroupRepresentation> keycloakGroups,
                                                     KeycloakGroupDto groupToCreate, GroupsResource groupResource) {
        Optional<GroupRepresentation> groupOptional = keycloakGroups.stream()
                .filter(g -> g.getName().equalsIgnoreCase(groupToCreate.getName())).findFirst();
        GroupRepresentation group = null;
        if (groupOptional.isEmpty()) {
            group = new GroupRepresentation();
            group.setName(groupToCreate.getName());
            Response response = groupResource.add(group);
            String id = getGroupId(response);
            group.setId(id);
        } else {
            group = groupOptional.get();
        }
        return group;
    }

}
