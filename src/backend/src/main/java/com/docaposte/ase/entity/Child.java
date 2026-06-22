// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;
import java.time.LocalDate;

import com.docaposte.ase.csv.dto.ChildCsvDto;
import com.docaposte.ase.dto.ChildDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
public class Child extends BasePersonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "child_seq_gen")
    @SequenceGenerator(name = "child_seq_gen", sequenceName = "child_id_child_seq", allocationSize = 100)
    @Column(name = "id_child")
    private Long childId;

    @Column(updatable = false)
    private String externalId;

    @OneToOne()
    @JoinColumn(name = "id_user")
    private User user;

    @ManyToOne
    @JoinColumn(name = "id_department", nullable = false, updatable = false)
    private Department department;

    private LocalDate exitAseDate;

    private LocalDate entryAseDate;

    @Column(updatable = false)
    private Instant createdDate;

    private Instant updatedDate;

    private boolean sourceDepartment;

    private Integer numberOfSiblings;

    private Boolean disabilityNotification;

    private String disabilityType;

    private Boolean needNextcloudUpdate;

    private Boolean needNextcloudFolders;

    private String vaultCreationStatus;

    private String vaultTransferStatus;

    private Instant vaultCreationDate;

    @Column(name = "vault_id")
    private Long vaultId;

    @Column(updatable = false)
    private String nextcloudGroup;

    @PrePersist
    protected void onCreate() {
        this.createdDate = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedDate = Instant.now();
    }

    public void updateFromCsv(ChildCsvDto childCsv) {
        this.setExitAseDate(childCsv.getExitDateASE());
        this.setEntryAseDate(childCsv.getEntryDateASE());
        this.setNumberOfSiblings(childCsv.getNumberOfSiblings());
        this.setDisabilityNotification(childCsv.getDisabilityNotification());
        this.setDisabilityType(childCsv.getDisabilityType());
        this.setSourceDepartment(true);
    }

    public ChildDto toChildDto() {
        ChildDto childDto = new ChildDto();
        childDto.setChildId(childId);
        childDto.setExternalId(externalId);
        childDto.setPerson(person != null ? person.toDto() : null);
        childDto.setDisabilityNotification(disabilityNotification);
        childDto.setDisabilityType(disabilityType);
        childDto.setNumberOfSiblings(numberOfSiblings);
        childDto.setNextcloudGroup(nextcloudGroup);
        childDto.setVaultId(vaultId);
        childDto.setDepartment(department.toDto());
        return childDto;
    }
}
