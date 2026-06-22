// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.io.IOException;
import java.util.List;

import com.docaposte.ase.dto.CreatePermissionDto;
import com.docaposte.ase.service.csv.autonomy.CsvAutonomyService;
import com.docaposte.ase.service.csv.contacts.CsvContactService;
import com.docaposte.ase.service.csv.permissions.CsvPermissionService;
import org.json.simple.parser.ParseException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.csv.dto.ReportCsvDto;
import com.docaposte.ase.service.PermissionService;
import com.docaposte.ase.service.csv.CsvDataService;

import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(value = "/csv-data", produces = "application/json")
@RequiredArgsConstructor
public class CsvDataController {

    private final CsvDataService csvDataService;
    private final CsvAutonomyService csvAutonomyService;
    private final PermissionService permissionService;
    private final CsvPermissionService csvPermissionService;
    private final CsvContactService csvContactService;

    @PostMapping("/import")
    @Consumes("application/zip")
    @PreAuthorize("hasAnyAuthority('CSV_IMPORT')")
    public ResponseEntity<List<ReportCsvDto>> readCsv(@Valid @RequestParam("file") MultipartFile file)
            throws IOException, ParseException {
        return new ResponseEntity<>(csvDataService.readCsv(file, SecurityContext.getSecurityUser().getClientId()), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('AUTONOMY_IMPORT')")
    @PostMapping("/import/autonomy")
    public ResponseEntity<ReportCsvDto> readCsvAutonomy(@Valid @RequestParam("file") MultipartFile file,
                                @RequestParam("codeDepartement") String codeDepartement)
            throws IOException, InterruptedException {
        permissionService.checkClientHasRightOnDepartment(SecurityContext.getSecurityUser().getClientId(), codeDepartement);
        return csvAutonomyService.readAutonomyCsv(file, codeDepartement);
    }

    @PreAuthorize("hasAnyAuthority('CSV_IMPORT')")
    @PostMapping("/import/permissions")
    public ResponseEntity<CreatePermissionDto> readCsvPermissions(@Valid @RequestParam("file") MultipartFile file,
                                                                  @RequestParam("codeDepartement") String codeDepartement) {
        return new ResponseEntity<>(csvPermissionService.readPermissionCsv(file, codeDepartement, SecurityContext.getSecurityUser().getClientId()),
                HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('CONTACT_IMPORT')")
    @PostMapping("/import/contacts")
    public ResponseEntity<ReportCsvDto> readCsvContacts(@Valid @RequestParam("file") MultipartFile file,
                                @RequestParam ("codeDepartement") String codeDepartement) {
        permissionService.checkClientHasRightOnDepartment(SecurityContext.getSecurityUser().getClientId(), codeDepartement);
        return csvContactService.importContacts(file, codeDepartement);
    }

}
