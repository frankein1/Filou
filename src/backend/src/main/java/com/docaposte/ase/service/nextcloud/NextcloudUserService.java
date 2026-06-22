// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.nextcloud;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import com.github.sardine.Sardine;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.AssignAdminDto;
import com.docaposte.ase.dto.AssignUserDto;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.GroupFolderDto;
import com.docaposte.ase.dto.GroupRequestDto;
import com.docaposte.ase.dto.GroupToAssignDto;
import com.docaposte.ase.dto.MessageResponseDto;
import com.docaposte.ase.dto.PathFolderDto;
import com.docaposte.ase.dto.PersonDto;
import com.docaposte.ase.entity.User;
import com.docaposte.ase.enums.EnumNextcloudAcl;
import com.docaposte.ase.enums.EnumNextcloudAclType;
import com.docaposte.ase.exceptions.GenericException;
import com.docaposte.ase.exceptions.document.PathNotFoundException;
import com.docaposte.ase.exceptions.groupFolders.BadRequestArgumentsException;
import com.docaposte.ase.exceptions.groupFolders.ResourceAlreadyAssignException;
import com.docaposte.ase.exceptions.groupFolders.ResourceAlreadyExistException;
import com.docaposte.ase.exceptions.groupFolders.ResourceNotExistException;
import com.docaposte.ase.http.NextcloudAdminClient;
import com.docaposte.ase.http.NextcloudUserDto;
import com.docaposte.ase.http.dto.QuotaBody;
import com.docaposte.ase.nextcloud.NextcloudUserContext;
import com.docaposte.ase.nextcloud.QNameBuilder;
import com.docaposte.ase.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class NextcloudUserService extends NextcloudAbstractService {

    ObjectMapper mapper;

    public NextcloudUserService(NextcloudAdminClient nextcloudClient, UserRepository userRepository, ObjectMapper mapper) {
        super(nextcloudClient, userRepository);
        this.mapper = mapper;
    }

    private static final int IS_ACL = 1;
    private static final String NAME_SEPARATOR = "-";
    private static final String ADMIN_GROUP = "admin";

    @Value("${app.nextcloud.quota-bytes}")
    private Long DEFAULT_QUOTA;

    //Create Group Folders
    public String createGroupFolders(String groupFolderName, boolean skipAlreadyExists) throws ParseException {
        log.info("Creating group folder {}", groupFolderName);
        GroupFolderDto groupFolder = getGroupFolderByName(groupFolderName);
        if (groupFolder == null) {
            String response = requestGroupFoldersCreation(groupFolderName);
            JSONObject json = (JSONObject) new JSONParser().parse(response);
            JSONObject obj = (JSONObject) json.get("ocs");
            JSONObject datasGroup = (JSONObject) obj.get("data");
            String idGroupFolder = datasGroup.get("id").toString();
            requestAdminGroupAssignment(idGroupFolder);
            setQuota(Long.parseLong(idGroupFolder), groupFolderName);
            log.debug("Group folder created {}", groupFolderName);
            return groupFolderName;
        } else if (skipAlreadyExists){
            log.warn("The group folder already exists {}, process continues", groupFolderName);
        } else {
            throw new ResourceAlreadyExistException("Le dossier " + groupFolderName + " existe déjà, il n'a pas été créé ");
        }
        setQuota(groupFolder.getId(), groupFolderName);
        return groupFolderName;
    }

    public String buildGroupName(GroupRequestDto groupFolders) {
        String[] dateArray = groupFolders.getDateOfBirth().split("-");
        String date = dateArray[0] + dateArray[1] + dateArray[2];
        String familyName = splitNameWithHyphens(groupFolders.getFamilyName());
        String firstName = splitNameWithHyphens(groupFolders.getFirstName().trim());

        String name = String.format("%s_%s_%s_%s_%s",
                familyName,
                firstName,
                date,
                groupFolders.getDepartmentCode(),
                groupFolders.getId().trim());

        if (name.length() > 64) {
            int maxLength = 64 - (date.length() + groupFolders.getDepartmentCode().length() + groupFolders.getId().trim().length() + 4);
            int familyNameMaxLength = maxLength / 2;
            int firstNameMaxLength = maxLength - familyNameMaxLength;

            familyName = familyName.length() > familyNameMaxLength ? familyName.substring(0, familyNameMaxLength) : familyName;
            firstName = firstName.length() > firstNameMaxLength ? firstName.substring(0, firstNameMaxLength) : firstName;

            name = String.format("%s_%s_%s_%s_%s",
                    familyName,
                    firstName,
                    date,
                    groupFolders.getDepartmentCode(),
                    groupFolders.getId().trim());
        }

        return name;
    }


    public String splitNameWithHyphens(String name){
        if (name == null) {
            return null;
        }
        return String.join(NAME_SEPARATOR, name.trim().split(StringUtils.SPACE));
    }

    //Api Get All Group Folders on Nextcloud
    public List<GroupFolderDto> getAllGroupFolders() throws ParseException {
        String groupsFolders = nextcloudAdminClient.getAllGroupFolders();
        JSONObject object = (JSONObject) new JSONParser().parse(groupsFolders);
        JSONObject ocs = (JSONObject) object.get("ocs");

        List<GroupFolderDto> listGroupFolders = new ArrayList<>();

        if(ocs.get("data") instanceof JSONObject dataObject) {
            for (Object entry : dataObject.keySet()) {
                JSONObject groupFolder = (JSONObject) dataObject.get(entry);
                listGroupFolders.add(new GroupFolderDto((Long) groupFolder.get("id"), groupFolder.get("mount_point").toString()));
            }
        }

        if(ocs.get("data") instanceof JSONArray dataArray) {
            Iterator<JSONObject> it = dataArray.iterator();
            while(it.hasNext()) {
                JSONObject groupFolder = it.next();
                listGroupFolders.add(new GroupFolderDto((Long) groupFolder.get("id"), groupFolder.get("mount_point").toString()));
            }
        }
        return listGroupFolders;
    }

    public void deleteGroupFolder(long folderId) {
        nextcloudAdminClient.deleteGroupFolder(folderId);
        log.info("Group folder deleted [folderIdid : {}]", folderId);
    }

    //Api Create Group users on Nextcloud
    public List<String> listUsersOfGroup(String group) throws ParseException {
        String response = nextcloudAdminClient.listUsersOfGroup(group);
        JSONObject responseGroup = (JSONObject) new JSONParser().parse(response);
        JSONObject objGroup = (JSONObject) responseGroup.get("ocs");
        JSONObject dataGroupe = (JSONObject) objGroup.get("data");
        JSONArray manage =  safeGetJSONArray(dataGroupe, "users");

        List<String> usersList = new ArrayList<>();

        manage.forEach(
                elt -> {
                    if(elt instanceof JSONObject user && user.containsKey("id") && user.get("id") != null) {
                        usersList.add(user.get("id").toString());
                    }
                }
        );
        return usersList;
    }

    public void setQuota(Long groupFolderId, String groupFolderName)  {
        try {
            long fileIdLong = groupFolderId;
            String response = nextcloudAdminClient.postFileQuota(fileIdLong, new QuotaBody(DEFAULT_QUOTA));
            JsonNode root;

            root = mapper.readTree(response);

            JsonNode ocs = root.path("ocs");
            int statuscode;
            statuscode = ocs.get("meta").get("statuscode").asInt();

            if(statuscode == 200 || statuscode == 100){
                log.info("Quota set successfully for folder {}", groupFolderName);
            } else {
                log.error("Error while setting quota for folder {} : {} - {}",
                        groupFolderName,
                        statuscode,
                        ocs.get("meta").get("message").asText());
            }
        } catch (Exception e) {
            log.error("Error while setting quota for group folder {}", groupFolderName, e);
        }
    }

    //Api Create Group Folders on Nextcloud
    public String requestGroupFoldersCreation(String nameGroupFolder) {
        return nextcloudAdminClient.createGroupFolder(nameGroupFolder);
    }

    //Api Assign Admin Group To Group Folders on Nextcloud
    public void requestAdminGroupAssignment(String id) {
        nextcloudAdminClient.assignAdminGroup(id);
    }

    //Api Create Group users on Nextcloud
    public void requestGroupUserCreation(String nameGroupUser) {
        nextcloudAdminClient.createGroupUser(nameGroupUser);
    }

    //Api Assign Group to GroupFolder on Nextcloud
    public void requestGroupFolderAssignment(long id , String name) {
        nextcloudAdminClient.assignGroupToGroupFolders(id , name);
    }

    //Api Mange Privilèges of Groups on Nextcloud
    public void requestGroupManagePermission(long id , String name , String permission) {
        nextcloudAdminClient.manageGroupPermission(id , name , permission);
    }

    //Api Mange Privilèges of Groups on Nextcloud
    public String getInfoGroupFolders(long id) {
        return nextcloudAdminClient.getInfoGroupFolders(id);
    }

    public String searchUser(String name) {
        return nextcloudAdminClient.searchUser(name);
    }

    public void enableAcl(long idGroupFolder) {
        nextcloudAdminClient.enableAcl(idGroupFolder);
    }

    public void manageAcl(long idGroupFolder, String idUser,String type,int isAcl) {
        nextcloudAdminClient.manageAcl(idGroupFolder, idUser, type, isAcl);
    }

    public void addUserToGroup(String userId , String groupId) {
        nextcloudAdminClient.assignUser(userId , groupId);
    }

    public List<String> getAllGroupUsers() throws ParseException {
        String groupUserResponse = nextcloudAdminClient.getAllGroupUsers();
        JSONObject object = (JSONObject) new JSONParser().parse(groupUserResponse);
        JSONObject ocs = (JSONObject) object.get("ocs");
        JSONObject datas = (JSONObject) ocs.get("data");
        JSONArray groups = (JSONArray) datas.get("groups");

        return groups.stream().map(g->g.toString()).toList();
    }

    public String createGroupUsers(String nameGroupUser, boolean skipAlreadyExists) throws ParseException {
        log.info("Creating user group : {}", nameGroupUser);
        List<String> listGroupUsers = getAllGroupUsers();
        if (!listGroupUsers.isEmpty() && !listGroupUsers.contains(nameGroupUser)) {
            requestGroupUserCreation(nameGroupUser);
            log.debug("Group user created {}", nameGroupUser);
            return nameGroupUser;
        } else if (!skipAlreadyExists){
            throw new ResourceAlreadyExistException("Le groupe " + nameGroupUser + " existe déjà, il n'a pas été créé ");
        } else {
            log.warn("The group user already exists {}, process continues", nameGroupUser);
        }
        return nameGroupUser;
    }

    public String deleteGroupFolder(PathFolderDto folder) throws ParseException {
        log.info("Deleting group folder");
        if(getGroupFolderByName(folder.getPath()) != null){
            deleteGroupFolder(getGroupFolderByName(folder.getPath()).getId());
            log.info("Group folder deleted");
            log.debug("Group folder deleted {}", folder.getPath());
            return folder.getPath();
        }else {
            throw new PathNotFoundException("Le chemin " + folder.getPath() + " n'existe pas.");
        }
    }

    public void deleteGroupUser(String name) throws ParseException {
        log.info("Deleting user group : {}", name);
        if(isGroupExist(name)){
            nextcloudAdminClient.deleteGroupUser(name);
            log.info("Group user deleted");
            log.debug("Group user deleted {}", name);
        } else{
            throw new ResourceNotExistException("Le groupe " + name + " n'existe pas.");
        }
    }

    public MessageResponseDto assignGroupFolder(GroupToAssignDto assignGroup) throws ParseException {
        log.info("Assigning group folder | normal permissions : {}", assignGroup.getGroupFolder());

        Long groupFolderId = getGroupFolderByName(assignGroup.getGroupFolder()).getId();
        boolean isGroupExist = isGroupExist(assignGroup.getGroupUser());

        String data =  groupFolderId != null ? getInfoGroupFolders(groupFolderId) : null;
        boolean isAlreadyAssign = data != null && isGroupExist && isGroupAssign(assignGroup.getGroupUser(), data);

        if(groupFolderId == null) {
            throw new ResourceNotExistException("Le dossier de groupe " + assignGroup.getGroupFolder() + " n'exsites pas.");
        } else if(!isGroupExist){
            throw new ResourceNotExistException("Le groupe " + assignGroup.getGroupUser() + " n'exsites pas.");
        } else if(isAlreadyAssign) {
            if (assignGroup.isSkipAlreadyExists()) {
                log.warn("Le groupe " + assignGroup.getGroupUser() + " est déjà assigné au dossier de groupe "
                        + assignGroup.getGroupFolder() + " but process continues");
                return new MessageResponseDto("Le groupe " + assignGroup.getGroupUser() + " a déjà assigné au dossier de groupe "
                        + assignGroup.getGroupFolder());
            } else {
                throw new ResourceAlreadyAssignException("Le groupe " + assignGroup.getGroupUser() + " est déjà assigné au dossier de groupe "
                        + assignGroup.getGroupFolder() + ".");
            }
        } else {
            if (assignGroup.getPrivileges().length() != 3 || !isCorrectPrivilege(assignGroup.getPrivileges())) {
                throw new BadRequestArgumentsException("Privileges : " + assignGroup.getPrivileges() + " are incorrect!");
            } else {
                requestGroupFolderAssignment(groupFolderId, assignGroup.getGroupUser());

                EnumNextcloudAcl permission = EnumNextcloudAcl.fromCode(assignGroup.getPrivileges());
                requestGroupManagePermission(groupFolderId, assignGroup.getGroupUser(), permission.getValue());
                log.info("Group folder assinged to group user");
                log.debug("Group folder {} assinged to group user {}", assignGroup.getGroupFolder(), assignGroup.getGroupUser());
                return new MessageResponseDto("Le groupe " + assignGroup.getGroupUser() + " a bien été assigné au dossier de groupe "
                        + assignGroup.getGroupFolder());
            }
        }
    }

    //Api Get GroupFolder id on Nextcloud
    public GroupFolderDto getGroupFolderByName(String name) throws ParseException {
        return getAllGroupFolders()
                .stream()
                .filter(gf -> gf.getName().equals(name))
                .findFirst().orElse(null);
    }

    //Api Get GroupFolder id on Nextcloud
    public boolean isGroupExist(String name) throws ParseException {
        List<String> groupUser = getAllGroupUsers();
        return groupUser.contains(name);
    }

    public boolean isGroupAssign(String name , String data) throws ParseException {

        JSONObject jsonList = (JSONObject)  new JSONParser().parse(data);
        JSONObject object = (JSONObject) jsonList.get("ocs");
        JSONObject datas = (JSONObject) object.get("data");

        if(datas.get("groups") instanceof JSONObject json) {
            return json.containsKey(name);
        }
        log.warn("Le type de l'objet groupe est inconnu, on retourne false par défault");
        return false;
    }

    public MessageResponseDto assignGroupFolderAdvancedPersmissions(AssignAdminDto assignAdminDto) throws ParseException {
        log.info("Assigning group folder | advanced permissions : {}", assignAdminDto.getGroupFolder());
        Long groupFolderId = getGroupFolderByName(assignAdminDto.getGroupFolder()).getId();

        if(groupFolderId == null) {
            throw new ResourceNotExistException("Le groupe folder n'existe pas.");
        } else {
            if(isAlreadyAssigned(groupFolderId , assignAdminDto.getNextcloudId())) {
                String message = "L'utilisateur est déjà associé au dossier de groupe " + assignAdminDto.getGroupFolder() + " .";
                if (assignAdminDto.isSkipAlreadyExists()) {
                    return new MessageResponseDto(message);
                } else {
                    throw new ResourceAlreadyAssignException(message);
                }
            }else{
                enableAcl(groupFolderId);
                manageAcl(groupFolderId , EnumNextcloudAclType.USER.getValue(), assignAdminDto.getNextcloudId() , IS_ACL);
                log.info("Group assigned to admin user");
                log.info("Group {} assigned to admin user {}", assignAdminDto.getGroupFolder(), assignAdminDto.getNextcloudId());
                return new MessageResponseDto("L'utilisateur " + assignAdminDto.getNextcloudId()
                        + " a bien été assigné au dossier de groupe " + assignAdminDto.getGroupFolder());
            }
        }
    }

    public boolean isAlreadyAssigned(Long groupFolderId, String name) throws ParseException {

        String infos = getInfoGroupFolders(groupFolderId);

        JSONObject responseGroup = (JSONObject) new JSONParser().parse(infos);
        JSONObject objGroup = (JSONObject) responseGroup.get("ocs");
        JSONObject dataGroupe = (JSONObject) objGroup.get("data");
        JSONArray manage =  safeGetJSONArray(dataGroupe, "manage");

        List<String> listeAdmin = new ArrayList<>();

        manage.forEach(
                elt -> {
                    if(elt instanceof JSONObject admin) {
                        listeAdmin.add(admin.get("id").toString());
                    } else if (elt instanceof JSONArray admins) {
                        Iterator<JSONObject> it = admins.iterator();
                        while(it.hasNext()) {
                            JSONObject admin = it.next();
                            listeAdmin.add(admin.get("id").toString());
                        }
                    }
                }
        );

        return listeAdmin.contains(name);
    }

    private JSONArray safeGetJSONArray(JSONObject obj, String name) {
        Object elt = obj.get(name);
        JSONArray manage = null;
        if (elt instanceof JSONObject manageObj) {
            manage = new JSONArray();
            for (Object key : manageObj.keySet()) {
                manage.add(manageObj.get(key));
            }
            return manage;
        } else if (elt instanceof JSONArray manageArray) {
            return manageArray;
        }
        throw new IllegalArgumentException("JSON is of unexpected type");
    }

    public void createUser(String nextcloudUserId, PersonDto person, boolean skipAlreadyExists) {
        if (userExists(nextcloudUserId)) {
            if (skipAlreadyExists) {
                log.warn("User {} already exists in Nextcloud", nextcloudUserId);
                return;
            } else {
                throw new GenericException("User already exists in Nextcloud");
            }
        }
        nextcloudAdminClient.createUser(NextcloudUserDto.builder()
                .displayName(person.getFirstAndLastName())
                .email(person.getEmail())
                .userid(nextcloudUserId)
                .language("fr")
                .build());
        log.info("User with id={} created in Nextcloud", nextcloudUserId);
    }

    public void deleteUser(String nextcloudId) {
        log.info("Deleting user " + nextcloudId);
        if (userExists(nextcloudId)) {
            nextcloudAdminClient.deleteUser(nextcloudId);
        } else {
            log.info("User does notexists " + nextcloudId);
        }
    }

    public void assignUserToGroup(AssignUserDto assignUserDto) throws ParseException {
        log.info("Assigning user with NextcloudId {} to group {}",  assignUserDto.getNextcloudId(), assignUserDto.getGroupUser());
        User user = userRepository.findByNextcloudId(assignUserDto.getNextcloudId());
        if (user == null) {
            throw new ResourceNotExistException("User with nextcloud ID does not exist : " + assignUserDto.getNextcloudId());
        } else if(!isGroupExist(assignUserDto.getGroupUser())){
            throw new ResourceNotExistException("Group " + assignUserDto.getGroupUser() + " does not exists.");
        } else{
            nextcloudAdminClient.assignUser(user.getNextcloudId(), assignUserDto.getGroupUser());
            log.info("User has been assigned to group");
        }
    }

    public boolean isCorrectPrivilege(String privileges){
        return EnumNextcloudAcl.fromCode(privileges) != null;
    }

    public boolean userExists(String id){
        return nextcloudAdminClient.getUser(id).isPresent();
    }

    public String buildNextcloudGroup(ChildDto child) {
        PersonDto person = child.getPerson();
        if (ObjectUtils.anyNull(child.getExternalId(), person.getLastName(), person.getFirstName(),
                person.getDepartmentCode(), person.getDateOfBirth())) {
            throw new IllegalArgumentException("Nextcloud group can not be generated because a property is null");
        }
        GroupRequestDto groupRequestDto =
                GroupRequestDto.builder().id(child.getExternalId())
                .familyName(person.getLastName())
                .skipAlreadyExists(true)
                .firstName(person.getFirstName())
                .departmentCode(person.getDepartmentCode())
                .dateOfBirth(String.valueOf(person.getDateOfBirth())).build();
        return buildGroupName(groupRequestDto);
    }

    public void deleteAllGroupFolders() throws ParseException {
        List<GroupFolderDto> groupFolders = getAllGroupFolders();
        log.info("{} group folders to delete", groupFolders.size());
        groupFolders.stream().parallel().forEach(gf ->  deleteGroupFolder(gf.getId()));
    }

    public void deleteAllGroupUsers() throws ParseException {
        List<String> groupUser = getAllGroupUsers();
        log.info("{} group users to delete", groupUser.size());
        groupUser.stream()
            .filter(gu -> !gu.equals(ADMIN_GROUP))
            .forEach(gu -> {
                try {
                    deleteGroupUser(gu);
                } catch (ParseException _) {
                    log.error("Error while deleting group user " + gu);
                }
            });
    }

    public List<String> getAllUsers() throws ParseException {
        String usersContent = nextcloudAdminClient.getAllusers();
        JSONObject object = (JSONObject) new JSONParser().parse(usersContent);
        JSONObject ocs = (JSONObject) object.get("ocs");
        JSONObject datas = (JSONObject) ocs.get("data");
        JSONArray groups = (JSONArray) datas.get("users");
        return groups.stream().map(g->g.toString()).toList();
    }

    public void deleteAllUsers() throws ParseException {
        getAllUsers()
        .stream()
        .filter(u -> !u.equals(nextcloudUser))
        .filter(u -> extraUsers == null || !Arrays.asList(extraUsers).contains(u))
            .forEach(this::deleteUser);
    }

    public void initUserEnvironnement(NextcloudUserContext context) {
        try {
            Sardine sardine = getSardine(context);
            String finalUrl = nextcloudUrl + "/remote.php/dav/principals/users/" + context.getUser().getNextcloudId();
            sardine.propfind(finalUrl, 0, QNameBuilder.buildEnvUser());
            log.info("Nextcloud user environnement initialized");
        } catch (Exception e) {
            log.error("Error while initializing Nextcloud user environnement", e);
        }
    }
    public void assignGroupFolderAdvancedPersmissions(String nextcloudGroup, String nextcloudId) {
        try {
            assignGroupFolderAdvancedPersmissions(AssignAdminDto.builder()
                    .groupFolder(nextcloudGroup)
                    .nextcloudId(nextcloudId)
                    .skipAlreadyExists(true)
                    .build());
        } catch (ParseException e) {
            log.error("Error during advanced persmissions assignment for group " + nextcloudGroup, e);
        }

    }

    public void removeUserFromGroup(String userNextcloudId, String nextcloudGroup) {
        log.info("user {} is removed from group {}", userNextcloudId, nextcloudGroup);
        nextcloudAdminClient.removeUserFromGroup(userNextcloudId, nextcloudGroup);
    }
}
