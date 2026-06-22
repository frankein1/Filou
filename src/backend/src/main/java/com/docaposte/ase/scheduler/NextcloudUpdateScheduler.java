// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.scheduler;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import jakarta.annotation.PostConstruct;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.docaposte.ase.config.security.AuthenticationService;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.FamilyDto;
import com.docaposte.ase.dto.ProfessionalDto;
import com.docaposte.ase.service.ChildService;
import com.docaposte.ase.service.FamilyService;
import com.docaposte.ase.service.NextcloudUpdateService;
import com.docaposte.ase.service.ProfessionalService;
import com.docaposte.ase.service.csv.CsvDataService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;

@Component
@Slf4j
@RequiredArgsConstructor
public class NextcloudUpdateScheduler {

    private final NextcloudUpdateService nextcloudUpdateService;
    private final ChildService childService;
    private final ProfessionalService professionalService;
    private final FamilyService familyService;
    private final CsvDataService csvDataService;

    @Value("${app.scheduler.nextcloud.enabled:false}")
    private boolean schedulerEnabled;

    @Value("${app.scheduler.nextcloud.thread-pool-size:5}")
    private int threadPoolSize;

    /**
     * Shared thread pool — reused across all scheduler runs.
     */
    private ExecutorService executor;

    @PostConstruct
    public void init() {
        executor = Executors.newFixedThreadPool(threadPoolSize);
    }

    /**
     * Submits all items to the shared pool and waits for all to complete before returning.
     */
    private <T> void runParallel(List<T> items, Consumer<T> action) {
        CompletableFuture.allOf(
            items.stream()
                .map(item -> CompletableFuture.runAsync(() -> action.accept(item), executor))
                .toArray(CompletableFuture[]::new)
        ).join();
    }

    @Scheduled(cron = "${app.scheduler.nextcloud.cron}")
    @SchedulerLock(name = "NEXTCLOUD_UPDATE", lockAtLeastFor = "1m", lockAtMostFor = "1m")
    public void updateNextcloud() {
        MDC.clear();
        MDC.put(AuthenticationService.MDC_USER_ID, "NextcloudScheduler");
        if (!schedulerEnabled) {
            log.warn("Nextcloud scheduler disabled");
            return;
        }
        if (csvDataService.getDataProcessingLocker().isLocked()) {
            log.info("Nextcloud scheduler locked because CSV import is ongoing");
            return;
        }

        log.info("Starting Nextcloud Update scheduler");

        List<ChildDto> childsToUpdate = childService.getChildrenForNextcloudUpdate();
        log.info("{} children to process", childsToUpdate.size());

        List<ProfessionalDto> prosToUpdate = professionalService.getProsForNextcloudUpdate();
        log.info("{} pros to process", prosToUpdate.size());

        List<FamilyDto> familyToUpdate = familyService.getFamillyForNextcloudUpdate();
        log.info("{} families to process", familyToUpdate.size());

        ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();

        runParallel(prosToUpdate, pro -> {
            Thread.currentThread().setContextClassLoader(contextClassLoader);
            try {
                nextcloudUpdateService.doNextcloudUpdate(pro);
            } catch (Exception e) {
                log.error("Error processing pro {}", pro.getExternalId(), e);
            }
        });

        runParallel(familyToUpdate, familyDto -> {
            Thread.currentThread().setContextClassLoader(contextClassLoader);
            try {
                nextcloudUpdateService.doNextcloudUpdateForFamily(familyDto);
            } catch (Exception e) {
                log.error("Error processing family {}", familyDto.getIdFamily(), e);
            }
        });

        runParallel(childsToUpdate, childDto -> {
            Thread.currentThread().setContextClassLoader(contextClassLoader);
            try {
                nextcloudUpdateService.doNextcloudUpdate(childDto);
            } catch (Exception e) {
                log.error("Error processing child {}", childDto.getChildId(), e);
            }
        });

        log.info("Finished Nextcloud Update scheduler");
    }

    @Scheduled(cron = "${app.scheduler.nextcloud.cron.folders}")
    @SchedulerLock(name = "NEXTCLOUD_FOLDERS", lockAtLeastFor = "1m", lockAtMostFor = "1m")
    public void createNextcloudFolders() {
        if (!schedulerEnabled) {
            log.warn("Nextcloud scheduler disabled");
            return;
        }
        MDC.clear();
        MDC.put(AuthenticationService.MDC_USER_ID, "NextcloudScheduler");
        log.info("Starting Nextcloud sub folders scheduler");

        List<ChildDto> childsToUpdate = childService.getChildrenForNextcloudFolders();
        log.info("{} children to process", childsToUpdate.size());

        runParallel(childsToUpdate, childDto -> {
            try {
                log.info("Start processing child {}", childDto.getChildId());
                nextcloudUpdateService.createFoldersAndDocuments(childDto.getNextcloudGroup(), childDto, true);
                childService.setNeedNextcloudFolders(childDto, false);
                log.info("Finished processing child {}", childDto.getChildId());
            } catch (Exception e) {
                log.error("Error processing child {}", childDto.getChildId(), e);
            }
        });

        log.info("Finished Nextcloud sub folders scheduler");
    }
}
