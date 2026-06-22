// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http;

import java.util.Optional;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import com.docaposte.ase.http.dto.QuotaBody;

@FeignClient(name = "nextcloud-admin", url = "${app.nextcloud.url}", configuration = NextcloudAdminConfiguration.class, dismiss404 = true)
public interface NextcloudAdminClient {

    @GetMapping("/apps/groupfolders/folders")
    String getAllGroupFolders();

    @PostMapping("/apps/groupfolders/folders")
    String createGroupFolder(@RequestParam(value = "mountpoint") String nameGroupFolder);

    @PostMapping("/apps/groupfolders/folders/{id}/groups?group=admin")
    void assignAdminGroup(@PathVariable("id") String id);

    @GetMapping("/ocs/v1.php/cloud/groups")
    String getAllGroupUsers();

    @GetMapping("/ocs/v2.php/cloud/groups/{group}/users/details?offset=0&limit=50&search=")
    String listUsersOfGroup(@PathVariable("group") String group);

    @PostMapping("/ocs/v1.php/cloud/groups")
    String createGroupUser(@RequestParam(value = "groupid") String nameGroupUser);

    @PostMapping("/apps/groupfolders/folders/{id}/groups")
    void assignGroupToGroupFolders(@PathVariable("id") Long id , @RequestParam("group") String nameGroup);

    @PostMapping("/apps/groupfolders/folders/{id}/groups/{name}")
    void manageGroupPermission(@PathVariable("id") Long id ,@PathVariable("name") String name , @RequestParam("permissions") String permission);

    @GetMapping("/apps/groupfolders/folders/{id}")
    String getInfoGroupFolders(@PathVariable("id") Long id);

    @GetMapping("ocs/v1.php/cloud/users")
    String searchUser(@RequestParam("search") String search);

    @PostMapping("apps/groupfolders/folders/{id}/acl?acl=1")
    String enableAcl(@PathVariable("id") Long id);

    @PostMapping("apps/groupfolders/folders/{id}/manageACL")
    String manageAcl(@PathVariable("id") Long id,
                     @RequestParam("mappingType") String mappingType,
                     @RequestParam("mappingId") String mappingId,
                     @RequestParam("manageAcl") Integer isAcl);

    @PostMapping("/ocs/v2.php/cloud/users")
    void createUser(NextcloudUserDto nextcloudUserDto);

    @DeleteMapping("/ocs/v2.php/cloud/users/{userId}")
    void deleteUser(@PathVariable("userId") String userId);

    @PostMapping("/ocs/v2.php/cloud/users/{userId}/groups")
    void assignUser(@PathVariable("userId") String userId,
                    @RequestParam("groupid") String groupId);

    @GetMapping("/ocs/v2.php/cloud/users/{userId}")
    Optional<String> getUser(@PathVariable("userId") String userId);

    @PostMapping("/ocs/v2.php/apps/nextextras/api/token")
    String getToken(@RequestParam("token") String keycloakToken, @RequestParam("nextcloudId") String nextcloudId);

    @DeleteMapping("/apps/groupfolders/folders/{id}")
    void deleteGroupFolder(@PathVariable("id") Long id);

    @DeleteMapping("/ocs/v1.php/cloud/groups/{name}")
    void deleteGroupUser(@PathVariable("name") String name);

    @GetMapping("/ocs/v2.php/cloud/users")
    String getAllusers();

    @DeleteMapping("/ocs/v2.php/cloud/users/{userId}/groups?groupid={nextcloudGroup}")
    void removeUserFromGroup(@PathVariable("userId") String userId, @PathVariable("nextcloudGroup") String nextcloudGroup);

    // Set the quota for a group folder
    @PostMapping("/apps/groupfolders/folders/{folderId}/quota")
    String postFileQuota(
            @PathVariable("folderId") Long folderId,
            @RequestBody QuotaBody quotaBody
    );
}
