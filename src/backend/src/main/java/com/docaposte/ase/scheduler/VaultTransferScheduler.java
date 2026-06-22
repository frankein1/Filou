// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.scheduler;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.docaposte.ase.enums.vault.EnumVaultTransferStatus;
import com.docaposte.ase.exceptions.vault.VaultQuotaExceeded;
import com.docaposte.ase.nextcloud.NextcloudFileContext;
import com.docaposte.ase.service.ChildService;
import com.docaposte.ase.service.VaultService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;

@Component
@Slf4j
@RequiredArgsConstructor
public class VaultTransferScheduler {

    private final VaultService vaultService;
    @Value("${app.scheduler.vault.enabled}")
    private boolean schedulerEnabled;
    private final ChildService childService;

    @Scheduled(cron = "${app.scheduler.vault.cron}")
    @SchedulerLock(name = "VAULT_TRANSFER", lockAtLeastFor = "1m", lockAtMostFor = "1m")
    public void vaultTransfer() {
        if (!schedulerEnabled) {
            log.warn("Vault transfer scheduler disabled");
            return;
        }
        log.info("Starting Vault Transfer scheduler");
        childService.getChildrenForVaultProcessing().forEach(child -> {
            try {
                NextcloudFileContext nextcloudFileContext = new NextcloudFileContext(child);
                Long vaultId = child.getVaultId();

                childService.updateVaultTransferStatus(child, EnumVaultTransferStatus.PROCESSING);
                log.info("Processing vault for child ID: {}", child.getChildId());

                // Documents
                vaultService.computeDocuments(vaultId, nextcloudFileContext);

                // Contacts
                vaultService.computeContacts(vaultId, nextcloudFileContext);

                // Completed
                childService.updateVaultTransferStatus(child, EnumVaultTransferStatus.COMPLETED);
                log.info("Vault processing completed for child ID: {}", child.getChildId());
            } catch (VaultQuotaExceeded e) {
                log.error("Vault quota exceeded for child ID: {}", child.getChildId(), e);
                childService.updateVaultTransferStatus(child, EnumVaultTransferStatus.ERROR_QUOTA_EXCEEDED);
            } catch (Exception e) {
                log.error("Error during vault document processing", e);
                childService.updateVaultTransferStatus(child, EnumVaultTransferStatus.ERROR_GENERAL);
            }
        });
        log.info("Finished Vault Transfer scheduler");
    }
}