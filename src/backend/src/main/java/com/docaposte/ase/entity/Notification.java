// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;

import com.docaposte.ase.dto.NotificationDto;
import com.docaposte.ase.enums.NotificationStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Table
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "notification_seq_gen")
    @SequenceGenerator(name = "notification_seq_gen", sequenceName = "notification_id_notification_seq", allocationSize = 1)
    @Column(name = "id_notification", length = 100)
    private Long notificationId;

    @ManyToOne
    @JoinColumn(name = "id_user_recipient", nullable = false)
    @JsonIgnore
    private User userRecipient;

    @ManyToOne
    @JoinColumn(name = "id_user_sender")
    @JsonIgnore
    private User userAuthor;

    @OneToOne
    @JoinColumn(name = "id_child")
    @JsonIgnore
    private Child child;

    @OneToOne
    @JoinColumn(name = "id_notification_model", nullable = false)
    @JsonIgnore
    private NotificationModel model;

    @Column(name = "message")
    private String message;

    @Column(name = "subject")
    private String subject;

    @Column(name = "seen")
    private Boolean seen;

    @Column(updatable = false)
    private Instant createdDate;

    private Instant updatedDate;

    private Long answerFormId;

    @Enumerated(EnumType.STRING)
    private NotificationStatus status;

    @PrePersist
    protected void onCreate() {
        this.createdDate = Instant.now();
        this.updatedDate = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedDate = Instant.now();
    }

    public NotificationDto toDto() {
        return NotificationDto.builder()
                .childId(child == null ? null : child.getChildId())
                .message(message)
                .notificationId(notificationId)
                .userAuthor(userAuthor != null ? userAuthor.toDto() : null)
                .userRecipient(userRecipient.toDto())
                .seen(seen)
                .subject(subject)
                .model(model.toDto())
                .createdDate(createdDate)
                .build();
    }

}
