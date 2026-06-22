// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.NotificationDto;
import com.docaposte.ase.dto.NotificationModelDto;
import com.docaposte.ase.dto.NotificationParams;
import com.docaposte.ase.dto.PersonDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.dto.agenda.EditEventDto;
import com.docaposte.ase.dto.forms.AnswerFormDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Notification;
import com.docaposte.ase.entity.NotificationModel;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.User;
import com.docaposte.ase.enums.NotificationChannel;
import com.docaposte.ase.enums.NotificationStatus;
import com.docaposte.ase.enums.NotificationSubType;
import com.docaposte.ase.mail.ResourceContent;
import com.docaposte.ase.mail.ResourceUtils;
import com.docaposte.ase.repository.AnswerFormRepository;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.NotificationModelRepository;
import com.docaposte.ase.repository.NotificationRepository;
import com.docaposte.ase.repository.ProfessionalRepository;
import com.docaposte.ase.repository.UserRepository;
import com.docaposte.ase.util.DateUtils;

import jakarta.ws.rs.ForbiddenException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationModelRepository notificationModelRepository;
    private final UserRepository userRepository;
    private final ChildRepository childRepository;
    private final MailService mailService;
    private final SmsService smsService;
    private final AnswerFormRepository answerFormRepository;
    private final ProfessionalRepository professionalRepository;

    @Value("${app.home-page-url}")
    private String homePageUrl;
    @Value("${app.email-support}")
    private String emailSupport;
    @Value("${app.scheduler.notification.batch-size}")
    private Integer notificationBatchSize;

    public List<NotificationDto> getNotificationsByUser(UserDto user) {
        List<Notification> notifications = notificationRepository.findByUserRecipientIdUserAndModelChannel(user.getIdUser(), NotificationChannel.PUSH);
        log.debug("Found {} notifications", notifications.size());
        return notifications.stream()
                .map(Notification::toDto)
                .toList();
    }

    @Transactional
    public void markAsSeen(Long notificationId, UserDto userDto) {
        log.debug("Marking notification with ID: {} as seen", notificationId);
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            if (!notification.getUserRecipient().getIdUser().equals(userDto.getIdUser())) {
                log.error("Notification {} does not belong to user", notificationId);
                throw new ForbiddenException();
            }
            notification.setSeen(true);
            notificationRepository.save(notification);
            log.info("Notification with ID: {} marked as seen", notificationId);
        });
    }

    @Transactional
    public void markAllAsSeen(UserDto userDto) {
        List<Notification> notifications =
                notificationRepository.findByUserRecipientIdUserAndModelChannelAndSeenFalse(
                        userDto.getIdUser(), NotificationChannel.PUSH);
        notifications.forEach(notification -> {
            notification.setSeen(true);
        });
        notificationRepository.saveAll(notifications);
        log.info("All notifications marked as seen");
    }

    public int countUnreadNotificationsByUser(UserDto userDto) {
        int unreadCount = notificationRepository.countByUserRecipientIdUserAndSeenFalseAndModelChannel(userDto.getIdUser(), NotificationChannel.PUSH);
        log.debug("User has {} unread notifications", userDto, unreadCount);
        return unreadCount;
    }

    public List<Notification> findAllByModelSubType(NotificationSubType subType) {
        return notificationRepository.findAllByModelSubType(subType);
    }

    @Transactional
    public void saveNotificationInvitation(List<AnswerFormDto> answerForms) {
        log.info("Saving notifications for form invitation");
        answerForms.forEach(answerForm -> {
            createNotificationAutonomy(answerForm.getId(), NotificationSubType.AUTONOMY_INVITATION);
        });
    }

    @Transactional
    public void saveNotificationFormComplete(AnswerFormDto answerForm) {
        log.info("Saving notifications for form invitation");
        createNotificationAutonomy(answerForm.getId(), NotificationSubType.AUTONOMY_FINISHED);
    }

    @Transactional
    public void createNotificationAutonomy(Long answerFormId, NotificationSubType subType) {
        answerFormRepository.findById(answerFormId).ifPresent(answerForm -> {

            Child child = childRepository.findByChildId(answerForm.getChildId());
            Professional professional = professionalRepository.findById(answerForm.getProId()).get();

            if (professional == null || child == null || child.getUser() == null) {
                log.info("Can not create notification because child or pro is null for answer_form {}", answerFormId);
                return;
            }

            Map<String, String> mapExtraParams =
                    Map.of("START_DATE", answerForm.getStartedDate() != null ? DateUtils.formatAsDate(answerForm.getStartedDate()) : "");

            User userRecipient = null;

            if (List.of(NotificationSubType.AUTONOMY_FINISHED,
                    NotificationSubType.AUTONOMY_REMINDER_TO_START_PRO,
                    NotificationSubType.AUTONOMY_REMINDER_TO_FINISH_PRO)
                        .contains(subType)) {
                //Send notification to professional
                userRecipient = professional.getUser();
            } else {
                //send to child
                userRecipient = child.getUser();
            }
            NotificationParams params = NotificationParams.builder()
                    .child(child)
                    .userPro(professional.getUser().toDto())
                    .extraParams(mapExtraParams)
                    .answerFormId(answerFormId)
                    .build();
            createNotification(subType, params, userRecipient);
            log.info("Notification created for child {}", child.getChildId());

        });
    }

    public List<NotificationDto> getNotificationsToSend() {
        boolean notificationEnabled = true;
        List<NotificationDto> notificationsToSend =
                notificationRepository.getNotificationToSendByStatus(NotificationStatus.TO_SEND, notificationEnabled, Pageable.ofSize(notificationBatchSize))
                .stream()
                .map(Notification::toDto)
                .toList();
        int countNotificationsDisabled = notificationRepository.getNotificationToSendByStatus(NotificationStatus.TO_SEND,
                !notificationEnabled,
                Pageable.ofSize(Integer.MAX_VALUE)).size();
        if (countNotificationsDisabled > 0) {
            log.warn("There are {} notifications disabled", countNotificationsDisabled);
        }
        return notificationsToSend;
    }

    @Transactional
    public void filterAndProcess(Long notificationId, NotificationParams params) {
        Notification notif = notificationRepository.getReferenceById(notificationId);
        if (notif.getModel().getSubType() == NotificationSubType.VAULT_CREATION) {
            log.info("Ignoring notification {} because it should be processed synchronously", notificationId);
        } else {
            process(notificationId, params);
        }
    }

    @Transactional
    public void process(Long notificationId, NotificationParams params) {
        Notification notif = notificationRepository.getReferenceById(notificationId);
        try {
            NotificationModel model = notif.getModel();
            if (BooleanUtils.isTrue(model.getEnabled())) {
                boolean sent = false;
                if (model.getChannel() == NotificationChannel.EMAIL) {
                    NotificationDto dto = notif.toDto();
                    PersonDto person = getPerson(dto);
                    dto.setMessage(replaceContent(dto.getMessage(), params));
                    CompletableFuture<Boolean> sentAsync;
                    String mailTo = getMailTo(person, notif, params);
                    sentAsync = mailService.sendMailForNotification(dto, person, mailTo);
                    sentAsync.thenAccept(finalySent -> {
                        notif.setStatus(Boolean.TRUE.equals(finalySent) ? NotificationStatus.SENT : NotificationStatus.ERROR);
                        notificationRepository.save(notif);
                    });

                } else if (model.getChannel() == NotificationChannel.SMS) {
                    sent = smsService.sendMessage(notif.getMessage(), notif.getUserRecipient().getPerson());
                } else if (model.getChannel() == NotificationChannel.PUSH) {
                    log.info("Changing push notification status to SENT");
                } else {
                    log.warn("Unknown channel : " + model.getChannel());
                }
                notif.setStatus(sent ? NotificationStatus.SENT : NotificationStatus.ERROR);
            } else {
                log.info("Notification not sent because model is disabled, id : " + model.getNotificationModelId());
            }
        } catch (Exception e) {
            notif.setStatus(NotificationStatus.ERROR);
            log.error("Error sending notification " + notificationId, e);
        }
    }


    private String getMailTo(PersonDto person, Notification notif, NotificationParams params) {
        if(params != null && notif.getModel().getSubType() == NotificationSubType.VAULT_CREATION) {
            return params.getUsername();
        } else{
            return person.getEmail();
        }
    }

    PersonDto getPerson(NotificationDto notificationDto){
        PersonDto person = null;
        if(notificationDto.getModel().getSubType().equals(NotificationSubType.AUTONOMY_FINISHED)){
            person = notificationDto.getUserAuthor().getPerson();
        } else {
            person = notificationDto.getUserRecipient().getPerson();
        }
        return person;
    }

    @Transactional
    public void setStatus(Long notificationId, NotificationStatus status) {
        notificationRepository.findById(notificationId).ifPresent(notif -> {
            notif.setStatus(status);
        });
    }

    @Transactional
    public void createNotificationAgenda(
            String eventName, UserDto userPro,
            ChildDto childDto, List<String> recipientsEmail, NotificationSubType subType,
            String dateMessage, String description,
            List<String> recipientsName)  {
        if (childDto != null) {
            Child child = childRepository.findByChildId(childDto.getChildId());
            if (child == null) {
                log.warn("Can not create notification because child not found");
            }

            Map<String, String> map = Map.of("EVENT_NAME", eventName,
                    "DATE_MESSAGE", dateMessage,
                    "DESCRIPTION", description != null ? description : "");

            recipientsEmail.forEach(email -> {
                User userRecipient = userRepository.findByPersonEmail(email);
                if (userRecipient != null) {
                    NotificationParams params = NotificationParams.builder()
                            .child(child)
                            .userPro(userPro)
                            .extraParams(map)
                            .recipients(recipientsName)
                            .build();
                    createNotification(subType, params, userRecipient);
                } else {
                    log.warn("Can not create notification because user not found by email");
                }
            });
        } else {
            log.warn("Can not create notification because child is null");
        }
    }

    public void createNotificationUserCreation(User user) {
        try {
            NotificationParams params = NotificationParams.builder()
                    .userRecipient(user.toDto())
                    .build();
            createNotification(NotificationSubType.ACCOUNT_CREATION, params, user);
        } catch (Exception e) {
            log.error("Error getting template for user creation notification ", e);
        }
    }

    public Notification createNotificationVaultCreation(Child child) {
        try{
            NotificationParams params = NotificationParams.builder()
                    .child(child)
                    .userPro(SecurityContext.getUser())
                    .build();
            return createNotification(NotificationSubType.VAULT_CREATION,params,child.getUser());
        }
        catch (Exception e) {
            String errorMessage = "Error getting template for user vault creation notification for child " + child.getChildId();
            log.error(errorMessage + " : ", e);
            throw new RuntimeException(errorMessage + " : ", e);
        }
    }

    private Notification createNotification(
        NotificationSubType subType, NotificationParams params, User userRecipient) {
        List<NotificationModel> models = notificationModelRepository.findBySubType(subType);
        Notification notifToReturn = null;
        if(subType.equals(NotificationSubType.VAULT_CREATION)){
            List<NotificationModel> email = models.stream()
                    .filter(model -> model.getChannel() == NotificationChannel.EMAIL)
                    .toList();

            if(email.isEmpty()){
                log.error("No email notification model found for subType " + subType);
                throw new RuntimeException("No email notification model found for subType " + subType);
            }
            if(email.size() > 1){
                log.error("Multiple email notification models found for subType " + subType + ", cannot decide which one to use");
                throw new RuntimeException("Multiple email notification models found for subType " + subType + ", cannot decide which one to use");
            }

            NotificationModel mailModel = email.getFirst();

            models.remove(mailModel);

            NotificationStatus status = mailModel.getChannel() == NotificationChannel.PUSH ?
                    NotificationStatus.SENT : NotificationStatus.TO_SEND;

            try {
                Notification notification = Notification.builder()
                        .userRecipient(userRecipient)
                        .userAuthor(params.getUserPro() != null ? userRepository.findByIdUser(params.getUserPro().getIdUser()) : null)
                        .child(params.getChild())
                        .model(mailModel)
                        .answerFormId(params.getAnswerFormId())
                        .message(getMessageContent(mailModel.toDto(), params))
                        .subject(replaceContent(mailModel.getEmailSubject(), params))
                        .seen(false)
                        .status(status)
                        .build();
                notifToReturn = notificationRepository.save(notification);
            } catch (Exception e) {
                log.error("Error getting template for notification " + subType, e);
                throw new RuntimeException("Error getting template for notification " + subType, e);
            }
        }

        models.forEach(model -> {
            NotificationStatus status = model.getChannel() == NotificationChannel.PUSH ?
                    NotificationStatus.SENT : NotificationStatus.TO_SEND;
            try {
                Notification notification = Notification.builder()
                        .userRecipient(userRecipient)
                        .userAuthor(params.getUserPro() != null ? userRepository.findByIdUser(params.getUserPro().getIdUser()) : null)
                        .child(params.getChild())
                        .model(model)
                        .answerFormId(params.getAnswerFormId())
                        .message(getMessageContent(model.toDto(), params))
                        .subject(replaceContent(model.getEmailSubject(), params))
                        .seen(false)
                        .status(status)
                        .build();
                notificationRepository.save(notification);
            } catch (Exception e) {
                log.error("Error getting template for notification " + subType, e);
            }
        });

        return notifToReturn;
    }

    private String getMessageContent(NotificationModelDto model, NotificationParams params) throws IOException {
        if (model.getChannel() != NotificationChannel.EMAIL && model.getMessage() != null) {
            return replaceContent(model.getMessage(),  params);
        } else if (model.getChannel() == NotificationChannel.EMAIL && model.getEmailTemplateName() != null) {
            ResourceContent template = ResourceUtils.getResourceContent("template/" + model.getEmailTemplateName());
            return replaceContent(template.getContent(), params);
        }
        return null;
    }

    private String replaceContent(String message, NotificationParams params) {
        if (message != null && params != null) {
            UserDto userPro = params.getUserPro();
            Child child = params.getChild();
            UserDto userRecipient = params.getUserRecipient();
            Map<String, String> extraParams = params.getExtraParams();
            List<String> recipients = params.getRecipients();

            ResourceContent content = new ResourceContent(message);
            content.set("MAIL_IMAGE", "cid:headerImage");

            if (params.getVaultUrl() != null) {
                content.set("URL_VAULT_SERVER", params.getVaultUrl());
            }
            content.set("URL_SERVER", homePageUrl);
            if (userPro != null) {
                content.set("NAME_PRO", userPro.getPerson().getFirstAndLastName());
            }
            if (child != null) {
                content.set("NAME_CHILD", child.getPerson().getFirstAndLastName());
            }
            if (userRecipient != null) {
                content.set("NAME_USER", userRecipient.getPerson().getFirstAndLastName());
                content.set("USERNAME", userRecipient.getPerson().getEmail());
            }
            if (extraParams != null) {
                extraParams.forEach(content::set);
            }
            if (emailSupport != null) {
                content.set("EMAIL_SUPPORT", emailSupport);
            }
            if (params.getPassword() != null) {
                content.set("PASSWORD", params.getPassword());
            }
            if (params.getUsername() != null){
                content.set("USERNAME", params.getUsername());
            }
            if (recipients != null) {
                StringBuilder listItems = new StringBuilder();
                for (String item : recipients) {
                    listItems.append("<li>").append(item).append("</li>");
                }
                content.set("LIST_RECIPIENTS", listItems.toString());
            }

            return content.getContent();
        }
        return null;
    }


    public String getEventMessage(EditEventDto event) {
        if(event == null || event.getEvent() == null || event.getEvent().getEventStartDate() == null) {
            log.error("Can not get event message");
            return null;
        }
        String startDateFormatted = formatDatePart(event.getEvent().getEventStartDate().getDay()) + "/" +
                formatDatePart(event.getEvent().getEventStartDate().getMonth()) + "/" +
                event.getEvent().getEventStartDate().getYear();

        String endDateFormatted = null;

        if(event.getEvent().getEventEndDate() != null) {
            endDateFormatted = formatDatePart(event.getEvent().getEventEndDate().getDay()) + "/" +
                    formatDatePart(event.getEvent().getEventEndDate().getMonth()) + "/" +
                    event.getEvent().getEventEndDate().getYear();

            if (isSameDay(event)) {
                return "Le " + startDateFormatted + " à " + formatTime(event.getEvent().getEventStartDate().getHour(),
                        event.getEvent().getEventStartDate().getMinute());
            } else {
                return "Du " + startDateFormatted + " à " + formatTime(event.getEvent().getEventStartDate().getHour(),
                        event.getEvent().getEventStartDate().getMinute()) +
                        " au " + endDateFormatted + " à " + formatTime(event.getEvent().getEventEndDate().getHour(),
                                event.getEvent().getEventEndDate().getMinute());
            }
        }
        else{
            return "Le " + startDateFormatted + " à " + formatTime(event.getEvent().getEventStartDate().getHour(),
                    event.getEvent().getEventStartDate().getMinute());
        }
    }

    private boolean isSameDay(EditEventDto event) {
        return event.getEvent().getEventStartDate().getYear() == event.getEvent().getEventEndDate().getYear() &&
                event.getEvent().getEventStartDate().getMonth() == event.getEvent().getEventEndDate().getMonth() &&
                event.getEvent().getEventStartDate().getDay() == event.getEvent().getEventEndDate().getDay();
    }

    public static String formatDatePart(int part) {
        return (part < 10 ? "0" : "") + part;
    }

    public static String formatTime(int hour, int minute) {
        return formatDatePart(hour) + ":" + formatDatePart(minute);
    }

}
