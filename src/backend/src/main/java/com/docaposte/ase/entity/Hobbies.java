// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Type;

import com.docaposte.ase.dto.HobbiesDataDto;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table
public class Hobbies {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "hobbies_seq_gen")
    @SequenceGenerator(name = "hobbies_seq_gen", sequenceName = "hobbies_id_hobbies_seq", allocationSize = 1)
    @Column(name = "id_hobbies")
    private Long hobbiesId;

    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private List<HobbiesDataDto> hobbiesData;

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
