// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import com.docaposte.ase.dto.vault.VaultBeneficiaryDto;
import com.docaposte.ase.dto.vault.VaultFolderDto;
import com.docaposte.ase.dto.vault.VaultFoldersCollectionDTO;
import com.docaposte.ase.http.dto.ContactBody;
import com.docaposte.ase.http.dto.FolderCreationBody;
import com.docaposte.ase.http.dto.VaultCreationBody;

@FeignClient(name = "vault-admin", url = "${app.vault.url}", configuration = {VaultConfiguration.class})
public interface VaultClient {

    @PostMapping("/api/v3/beneficiaries")
    VaultBeneficiaryDto createVault(@RequestBody VaultCreationBody request);

    @GetMapping("/api/v3/beneficiaries/{vaultId}/folders_tree")
    VaultFoldersCollectionDTO getFoldersTree(@PathVariable Long vaultId);

    @PostMapping("/api/v3/folders")
    VaultFolderDto createFolder(@RequestBody FolderCreationBody request);

    // Dont add customDto -> we use only the response status code
    @PostMapping(value = "/api/v3/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void uploadDocument(
            @RequestPart("file") MultipartFile file,
            @RequestPart("beneficiary_id") Long beneficiaryId,
            @RequestPart("folder_id") Long folderId
    );

    @PostMapping(value = "/api/v3/contacts", consumes = "application/ld+json", produces = "application/ld+json")
    void createContact(@RequestBody ContactBody body);
}

