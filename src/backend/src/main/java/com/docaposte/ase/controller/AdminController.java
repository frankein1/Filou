// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;


import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.json.simple.parser.ParseException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.docaposte.ase.aop.Track;
import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.ChildLine;
import com.docaposte.ase.dto.ChildSearchDto;
import com.docaposte.ase.dto.DepartmentDto;
import com.docaposte.ase.dto.PermissionSummaryDto;
import com.docaposte.ase.dto.UserCreationDto;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.exception.ProfileWihoutPermissionException;
import com.docaposte.ase.exceptions.groupFolders.BadRequestArgumentsException;
import com.docaposte.ase.service.AdminService;
import com.docaposte.ase.service.PermissionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/admin", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final AdminService adminService;
    private final PermissionService permissionService;

    @PreAuthorize("hasAnyAuthority('ADMIN_EDIT')")
    @PostMapping("/create-admin")
    @Track(code = "CREATE_SUPER_ADMIN", change = true)
    public void createAdmin(@RequestBody UserCreationDto accountDto) throws KeycloakException, ParseException, IOException, ProfileWihoutPermissionException {
        adminService.createAdmin(accountDto);
    }

    @GetMapping("/permission/summary")
    @PreAuthorize("hasAnyAuthority('ADMIN_RIGHTS_SUMMMARY')")
    public ResponseEntity<PermissionSummaryDto> getPermissionsSummary(@RequestParam("departmentId") Long departmentId){
        return new ResponseEntity<>(permissionService.getPermissionsSummary(departmentId), HttpStatus.OK);
    }

    @GetMapping("/permission/summary-csv")
    @PreAuthorize("hasAnyAuthority('ADMIN_RIGHTS_SUMMMARY')")
    public String getPermissionsSummaryCSV(@RequestParam("departmentCode") String departmentCode){
        return permissionService.getPermissionsSummaryAsCsv(departmentCode);
    }

    @GetMapping("/permission/departments")
    @PreAuthorize("hasAnyAuthority('ADMIN_RIGHTS_SUMMMARY')")
    public ResponseEntity<List<DepartmentDto>> getDepartmentsWithPermission(){
        return new ResponseEntity<>(permissionService.getDepartmentsWithPermission(), HttpStatus.OK);
    }

    @GetMapping("/active-departments")
    @PreAuthorize("hasAnyAuthority('CHANGE_DEPARTMENT')")
    public ResponseEntity<List<DepartmentDto>> getActiveDepartments(){
        return new ResponseEntity<>(adminService.getDepartmentWithAdminRights(), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('CHANGE_DEPARTMENT')")
    @PostMapping("/user/change-department")
    @Track(code = "CHANGE_DEPARTMENT", change = true)
    public void changeUserDepartment(@RequestBody Map<String, String> body) {
        String code = body.get("departmentCode");
        if (StringUtils.isEmpty(code)) {
            new BadRequestArgumentsException("departmentCode is mandatory");
        }
        adminService.changeUserDepartment(SecurityContext.getUser(), code);
    }

    @PreAuthorize("hasAnyAuthority('DEPARTMENT_CHILD_SEARCH')")
    @PostMapping("/child/search")
    @Track(code = "ADMIN_CHILD_SEARCH")
    public ResponseEntity<List<ChildLine>> searchChildAndShowAssociation(@RequestBody ChildSearchDto childSearch) {
        return new ResponseEntity<>(adminService.searchChildAndShowAssociation(childSearch, SecurityContext.getUser()), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('LINK_WITH_CHILD')")
    @PostMapping("/add-link-child-admin")
    @Track(code = "LINK_WITH_CHILD", change = true)
    public void associateChildAndPro(@RequestBody ChildDto child) {
        adminService.createLinkChildAdmin(child, SecurityContext.getUser());
    }

    @PreAuthorize("hasAnyAuthority('LINK_WITH_CHILD')")
    @PostMapping("/remove-link-child-admin")
    @Track(code = "REMOVE_LINK_WITH_CHILD", change = true)
    public void removeLinkChildAndPro(@RequestBody ChildDto child) {
        adminService.removeLinkChildAndPro(child, SecurityContext.getUser());
    }

}
