// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.LocalDate;
import java.util.List;

import org.hibernate.annotations.Type;

import com.docaposte.ase.dto.EducationDataDto;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table
public class Education {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "education_seq_gen")
    @SequenceGenerator(name = "education_seq_gen", sequenceName = "education_id_education_seq", allocationSize = 1)
    @Column(name = "id_education")
    private Long educationId;

    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private List<EducationDataDto> educationData;

    @OneToOne
    @JoinColumn(name = "id_child")
    private Child child;

    @Column(name = "last_modified_at", nullable = false)
    private LocalDate lastModifiedAt;

    @PrePersist
    protected void onCreate() {
        this.lastModifiedAt = LocalDate.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.lastModifiedAt = LocalDate.now();
    }
}
