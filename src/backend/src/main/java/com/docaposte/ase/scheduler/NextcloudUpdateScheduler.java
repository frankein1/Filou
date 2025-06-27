// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.scheduler;

import java.util.List;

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

    @Value("${app.scheduler.nextcloud.enabled:false}")
    private boolean schedulerEnabled;

    @Scheduled(cron = "${app.scheduler.nextcloud.cron}")
    @SchedulerLock(name = "NEXTCLOUD_UPDATE", lockAtLeastFor = "1m", lockAtMostFor = "1m")
    public void updateNextcloud() {
        if (!schedulerEnabled) {
            log.warn("Nextcloud scheduler disabled");
            return;
        }
        MDC.clear();
        MDC.put(AuthenticationService.MDC_USER_ID, "NextcloudScheduler");

        log.info("Starting Nextcloud Update scheduler");

        List<ChildDto> childsToUpdate = childService.getChildrenForNextcloudUpdate();
        log.info("{} children to process", childsToUpdate.size());

        //Sync nextcloud with professionals
        List<ProfessionalDto> prosToUpdate = professionalService.getProsForNextcloudUpdate();
        log.info("{} pros to process", prosToUpdate.size());

        //Sync nextcloud with Family
        List<FamilyDto> familyToUpdate = familyService.getFamillyForNextcloudUpdate();
        log.info("{} families to process", familyToUpdate.size());

        prosToUpdate.parallelStream().forEach(pro -> {
            try {
                nextcloudUpdateService.doNextcloudUpdate(pro);
            } catch (Exception e) {
                log.error("Error processing pro {}", pro.getExternalId(), e);
            }
        });

        //Sync nextcloud with Family
        familyToUpdate.parallelStream().forEach(familyDto -> {
            try {
                nextcloudUpdateService.doNextcloudUpdateForFamily(familyDto);
            } catch (Exception e) {
                log.error("Error processing family {}", familyDto.getIdFamily(), e);
            }
        });

        //Sync nextcloud with children
        childsToUpdate.parallelStream().forEach(childDto -> {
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

        //Create folders in Nextcloud
        childsToUpdate.parallelStream().forEach(childDto -> {
            try {
                log.info("Start processing child {}", childDto.getChildId());
                String nameGroupFolder = childDto.getNextcloudGroup();
                nextcloudUpdateService.createFoldersAndDocuments(nameGroupFolder, childDto, true);
                childService.setNeedNextcloudFolders(childDto, false);
                log.info("Finished processing child {}", childDto.getChildId());
            } catch (Exception e) {
                log.error("Error processing child {}", childDto.getChildId(), e);
            }
        });
        log.info("Finished Nextcloud sub folders scheduler");
    }


}

