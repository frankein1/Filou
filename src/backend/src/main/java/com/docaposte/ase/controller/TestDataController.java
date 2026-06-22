// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.io.IOException;
import java.util.List;

import org.json.simple.parser.ParseException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.NextcloudUpdateStatus;
import com.docaposte.ase.service.ChildService;
import com.docaposte.ase.service.TestDataService;
import com.docaposte.ase.service.nextcloud.NextcloudFileService;
import com.docaposte.ase.service.nextcloud.NextcloudUserService;
import com.fasterxml.jackson.core.JsonProcessingException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/test", produces = "application/json")
@ConditionalOnProperty(
        name = "app.test-api.enabled",
        havingValue = "true",
        matchIfMissing = false
    )
@RequiredArgsConstructor
@Slf4j
public class TestDataController {

    private final ChildService childService;
    private final NextcloudUserService nextcloudUserService;
    private final NextcloudFileService nextcloudFileService;
    private final TestDataService testDataService;

    @GetMapping("/child/get-by-id-department")
    public ResponseEntity<ChildDto> getChild(@RequestParam String uniqueId, @RequestParam String departmentCode) {
        return new ResponseEntity<>(childService.findByUniqueIdAndDepartmentCode(uniqueId, departmentCode),HttpStatus.OK);
    }

    @PostMapping("/nextcloud/clear/all")
    public void clearNextcloud() throws ParseException {
        log.info("Start deleting Nextcloud data");
        nextcloudUserService.deleteAllGroupFolders();
        nextcloudUserService.deleteAllGroupUsers();
        nextcloudUserService.deleteAllUsers();
        log.info("Finished deleting Nextcloud data");
    }

    @GetMapping("/nextcloud/clear/stale-users")
    public void deleteStaleUsers() throws ParseException{
        log.info("Start deleting stale Nextcloud users");
        testDataService.deleteNextcloudStaleUsers();
        log.info("Finished deleting stale Nextcloud users");
    }

    @PostMapping("/nextcloud/clear/folders")
    public void clearNextcloudFolders() throws JsonProcessingException, ParseException {
        log.info("Start deleting Nextcloud folders");
        nextcloudUserService.deleteAllGroupFolders();
        nextcloudUserService.deleteAllGroupUsers();
        log.info("Finished deleting Nextcloud folders");
    }

    @PostMapping("/nextcloud/list-all-files")
    public List<String> listAllFiles() throws IOException {
        return nextcloudFileService.listAllFiles();
    }

    @PostMapping("/user/delete-by-email")
    public void deleteByEmail(@RequestParam String email) {
        testDataService.deleteByEmail(email);
    }

    @PostMapping("/user/delete-all-by-department")
    public void deleteByDepartment(@RequestParam String departmentCode) {
        testDataService.deleteByDepartment(departmentCode);
    }

    @PostMapping("/user/delete-children-by-department")
    public void deleteChildrenByDepartment(@RequestParam String departmentCode) {
        testDataService.deleteChildrenByDepartment(departmentCode);
    }

    @PostMapping("/user/delete-families-by-department")
    public void deleteFamiliesByDepartment(@RequestParam String departmentCode) {
        testDataService.deleteFamiliesByDepartment(departmentCode);
    }

    @PostMapping("/user/nextcloud-update-status")
    public NextcloudUpdateStatus getNextcloudUpdateStatus(@RequestParam String departmentCode) {
        return testDataService.getNextcloudUpdateStatus(departmentCode);
    }

    @PostMapping("/user/delete-professionals-by-department")
    public void delelteProfessionalsByDepartment(@RequestParam String departmentCode) {
        testDataService.deleteProfessionalsByDepartment(departmentCode);
    }

    @DeleteMapping("/delete-autonomy-by-department")
    public void deleteAutonomyForDepartment(@RequestParam String departmentCode) {
        testDataService.deleteAutonomyForDepartment(departmentCode);
    }

}
