// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.scheduler;

import java.time.Instant;
import java.util.List;

import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.docaposte.ase.config.security.AuthenticationService;
import com.docaposte.ase.dto.NotificationDto;
import com.docaposte.ase.dto.NotificationParams;
import com.docaposte.ase.enums.AnswerFormStatus;
import com.docaposte.ase.enums.NotificationStatus;
import com.docaposte.ase.enums.NotificationSubType;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.repository.AnswerFormRepository;
import com.docaposte.ase.service.KeycloakClientService;
import com.docaposte.ase.service.NotificationService;
import com.docaposte.ase.util.DateUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotificationScheduler {

    private static final Integer NB_MONTHS_REMINDER_NOT_STARTED = -1;
    private static final Integer NB_MONTHS_REMINDER_TO_FINISH = -2;

    private final NotificationService notificationService;
    private final AnswerFormRepository answerFormRepository;
    private final KeycloakClientService keycloakClientService;

    @Value("${app.scheduler.notification.enabled:false}")
    private boolean schedulerNotifEnabled;

    @Scheduled(cron = "${app.scheduler.notification.cron}")
    @SchedulerLock(name = "SEND_NOTIFICATION", lockAtLeastFor = "1m", lockAtMostFor = "1m")
    public void sendNotifications() {
        try {
            if (!schedulerNotifEnabled) {
                log.warn("Notification scheduler for notification disabled");
                return;
            }
            log.info("Start scheduler to send notifications");
            List<NotificationDto> notifs = notificationService.getNotificationsToSend();
            log.info("There are {} notifications to send", notifs.size());

            notifs.forEach(notif -> {
                try {
                    log.info("Preparing to send notifiation id = {}", notif.getNotificationId());
                    NotificationParams params = buildParams(notif);
                    //no vault_creation, empty notifStatus
                    notificationService.filterAndProcess(notif.getNotificationId(), params);
                    log.info("Notification sent id = {}", notif.getNotificationId());
                } catch (Exception e) {
                    log.error("Error processing notification id : " + notif.getNotificationId() ,e);
                    try {
                        notificationService.setStatus(notif.getNotificationId(), NotificationStatus.ERROR);
                    } catch (Exception ex) {
                        log.error("Error while setting notification to error status", ex);
                    }
                }
            });
            log.info("Finished scheduler to send notifications");
        } catch (Exception e2) {
            log.error("Error sending notifications", e2);
        }
    }

    private NotificationParams buildParams(NotificationDto notif) throws KeycloakException {
        NotificationParams params = new NotificationParams();
        if (notif.getModel().getSubType() == NotificationSubType.ACCOUNT_CREATION) {
            String newPassword = keycloakClientService.setNewPassword(notif.getUserRecipient().getKeycloakId());
            params.setPassword(newPassword);
        }
        return params;
    }

    @Scheduled(cron = "${app.scheduler.notification.autonomy.cron}")
    @SchedulerLock(name = "NOTIFICATION_AUTONOMY_NOT_STARTED", lockAtLeastFor = "1m", lockAtMostFor = "1m")
    public void reminderNotStarted() {
        if (!schedulerNotifEnabled) {
            log.warn("Notification scheduler for notification autonomy disabled");
            return;
        }
        MDC.clear();
        MDC.put(AuthenticationService.MDC_USER_ID, "NotificationScheduler");

        log.info("Running scheduler for notification autonomy not started");

        List.of(NotificationSubType.AUTONOMY_REMINDER_TO_START, NotificationSubType.AUTONOMY_REMINDER_TO_START_PRO)
                .forEach(notifSubType -> {
                    Instant monthMinusOne = DateUtils.addMonths(Instant.now(), NB_MONTHS_REMINDER_NOT_STARTED);
                    answerFormRepository.getAnswerFormNotStarted(monthMinusOne, AnswerFormStatus.NOT_STARTED.name(),
                            notifSubType.name()).forEach(answerForm -> {
                                try {
                                    notificationService.createNotificationAutonomy(answerForm.getId(), notifSubType);
                                } catch (Exception e) {
                                    log.error("Can not create notification", e);
                                }
                            });
                });
        log.info("Finished scheduler for notification autonomy not started");
    }

    @Scheduled(cron = "${app.scheduler.notification.autonomy.cron}")
    @SchedulerLock(name = "NOTIFICATION_AUTONOMY_NOT_FINISHED", lockAtLeastFor = "1m", lockAtMostFor = "1m")
    public void reminderNotFinished() {
        if (!schedulerNotifEnabled) {
            log.warn("Notification scheduler for notification autonomy not finished disabled");
            return;
        }
        MDC.clear();
        MDC.put(AuthenticationService.MDC_USER_ID, "NotificationScheduler");

        log.info("Running scheduler for notification autonomy not finished");

        List.of(NotificationSubType.AUTONOMY_REMINDER_TO_FINISH, NotificationSubType.AUTONOMY_REMINDER_TO_FINISH_PRO)
                .forEach(notifSubType -> {
                    Instant monthMinusOne = DateUtils.addMonths(Instant.now(), NB_MONTHS_REMINDER_TO_FINISH);
                    answerFormRepository.getAnswerFormNotFinished(monthMinusOne, AnswerFormStatus.STARTED.name(),
                            notifSubType.name()).forEach(answerForm -> {
                                try {
                                    notificationService.createNotificationAutonomy(answerForm.getId(), notifSubType);
                                } catch (Exception e) {
                                    log.error("Can not create notification", e);
                                }
                            });
                });
        log.info("Finished scheduler for notification autonomy not finished");
    }

}

