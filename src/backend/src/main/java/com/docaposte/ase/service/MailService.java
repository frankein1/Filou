// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;


import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.activation.DataHandler;
import javax.mail.MessagingException;
import javax.mail.Part;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;

import org.apache.commons.mail.EmailConstants;
import org.apache.commons.mail.EmailException;
import org.apache.commons.mail.MultiPartEmail;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.NotificationDto;
import com.docaposte.ase.dto.PersonDto;
import com.docaposte.ase.mail.EmailDto;
import com.docaposte.ase.mail.ResourceContent;
import com.docaposte.ase.mail.ResourceUtils;
import com.docaposte.ase.repository.NotificationModelRepository;
import com.docaposte.ase.util.CommonUtils;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Data
@RequiredArgsConstructor
public class MailService {

    @Value("${app.home-page-url}")
    private String serverUrl;
    @Value("${mail.server.host}")
    private String hostServer;
    @Value("${mail.server.port}")
    private Integer portServer;
    @Value("${mail.server.username}")
    private String username;
    @Value("${mail.server.password}")
    private String password;
    @Value("${mail.from}")
    private String from;

    @Value("${app.proxy.host:}")
    private String proxyHost;

    @Value("${app.proxy.port:0}")
    private Integer proxyPort;

    @Value("${mail.thread-pool.size:1}")
    private Integer threadPoolSize;

    @Value("${mail.sendMail}")
    private boolean sendMail;

    @Value("${mail.debug}")
    private boolean mailDebug;

    private final NotificationModelRepository notificationModelRepository;
    private ExecutorService executorService;

    @PostConstruct
    public void init() {
        executorService = Executors.newFixedThreadPool(threadPoolSize);
    }

    private MultiPartEmail prepareMail(EmailDto emailDto) throws EmailException, MessagingException, IOException {
        MultiPartEmail email = new MultiPartEmail();
        email.setHostName(hostServer);
        email.setSmtpPort(portServer);
        email.setSSLOnConnect(true);
        email.setAuthentication(username, password);
        email.addTo(emailDto.getTo());
        email.setSubject(emailDto.getSubject());
        email.addPart(emailDto.getHtmlContent(), "text/html; charset=UTF-8");
        email.setCharset(EmailConstants.UTF_8);

        // Set proxy settings
        if (proxyHost != null && proxyPort != null) {
            email.getMailSession().getProperties().setProperty("mail.smtp.proxy.host", proxyHost);
            email.getMailSession().getProperties().setProperty("mail.smtp.proxy.port", proxyPort.toString());
        }

        if (emailDto.getReplyTo() != null) {
            email.addReplyTo(emailDto.getReplyTo());
        }

        email.getMailSession().setDebug(mailDebug);

        // Create the HTML part
        MimeBodyPart htmlPart = new MimeBodyPart();
        htmlPart.setContent(emailDto.getHtmlContent(), "text/html; charset=UTF-8");

        // Attach the image and set the CID
        String imagePath = "template/header.jpg";
        MimeBodyPart imagePart = new MimeBodyPart();
        try {
            imagePart.setDataHandler(new DataHandler(new ByteArrayDataSource(
                    new ClassPathResource(imagePath).getInputStream(), MediaType.IMAGE_JPEG_VALUE)));
        } catch (IOException e) {
            log.error("Error while attaching the image to the email.", e);
        }
        imagePart.setContentID("<headerImage>");
        imagePart.setDisposition(Part.INLINE);

        // Create a multipart message
        MimeMultipart multipart = new MimeMultipart("related");
        multipart.addBodyPart(htmlPart);
        multipart.addBodyPart(imagePart);

        // Set the multipart message as the email content
        email.setContent(multipart);


        return email;
    }


    @SneakyThrows
    private Future<Boolean> sendMail(EmailDto emailDto) {
        if (!sendMail) {
            log.info("Email sending disabled.");
            return CompletableFuture.completedFuture(false);
        }

        return executorService.submit(() -> {
            if (emailDto.getTo() == null) {
                log.warn("Email not sent because there is no recipient.");
                return false;
            }
            try {
                MultiPartEmail email = prepareMail(emailDto);
                email.setFrom(from);

                if (emailDto.getAttachmentContent() != null && emailDto.getAttachmentMimeType() != null) {
                    MimeBodyPart attachment = new MimeBodyPart();
                    attachment.setDataHandler(new DataHandler(
                            new ByteArrayDataSource(emailDto.getAttachmentContent(), emailDto.getAttachmentMimeType())));
                    attachment.setFileName(emailDto.getAttachmentFileName());
                    MimeMultipart multipart = new MimeMultipart();
                    multipart.addBodyPart(attachment);
                    email.addPart(multipart);
                }

                email.send();

                log.info("Email sent successfully to user {} with subject {}", emailDto.getUserId(), emailDto.getSubject());
                log.debug("Email sent successfully to email {} with subject {}", emailDto.getTo(), emailDto.getSubject());
                return true;

            } catch (Exception e) {
                log.error("Error while sending the email.", e);
                return false;
            }
        });
    }


    public ResourceContent getResourceContent(String mailFilePath) throws IOException {
        return ResourceUtils.getResourceContent(mailFilePath);
    }

    public CompletableFuture<Boolean> sendMailForNotification(NotificationDto notificationDto, PersonDto person, String mailTo) {
        CommonUtils.checkEmailAllowList(mailTo, person.getDepartment());
        return CompletableFuture.supplyAsync(() -> {
            try {
                return sendMail(EmailDto.builder()
                        .subject(notificationDto.getSubject())
                        .htmlContent(notificationDto.getMessage())
                        .userId(notificationDto.getUserRecipient().getIdUser())
                        .to(mailTo)
                        .build()).get();
            } catch (Exception e) {
                log.error("Error while sending email in async wrapper", e);
                return false;
            }
        });
    }

}
