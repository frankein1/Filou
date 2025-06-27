// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;

import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.enums.UserStatus;

import jakarta.persistence.*;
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
public class User extends BasePersonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq_gen")
    @SequenceGenerator(name = "user_seq_gen", sequenceName = "user_id_user_seq", allocationSize = 1)
    @Column(name = "id_user")
    private Long idUser;

    @Column(name = "keycloak_id")
    private String keycloakId;

    @Column(name = "nextcloud_id")
    private String nextcloudId;

    @ManyToOne
    @JoinColumn(name = "id_profile")
    private Profile profile;

    private Boolean initNextcloudDone;

    @Column(name = "creation_date")
    private Instant creationDate;

    @Column(name = "last_login_date")
    private Instant lastLoginDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status;

    private Instant dateFirstConnection;

    @Column(name = "cgu_validation_date")
    private Instant cguValidationDate;

    public UserDto toDto() {
        return UserDto.builder()
                .idUser(idUser)
                .keycloakId(keycloakId)
                .person(person != null ? person.toDto() : null)
                .nextcloudId(nextcloudId)
                .initNextcloudDone(initNextcloudDone)
                .profile(profile.toDto())
                .status(status)
                .department(person != null ? person.getDepartment().toDto() : null)
                .departmentCode(person != null ? person.getDepartment().getCode() : null)
                .dateFirstConnection(dateFirstConnection)
                .cguValidationDate(cguValidationDate)
                .build();
    }


    @Transient
    public boolean isStatusActive() {
        return status == UserStatus.ACTIVE;
    }
}
