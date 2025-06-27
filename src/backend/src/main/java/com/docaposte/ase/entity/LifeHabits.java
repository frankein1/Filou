// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import org.hibernate.annotations.Type;

import com.docaposte.ase.dto.lifehabits.HabitsDto;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
public class LifeHabits {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "life_habits_seq_gen")
    @SequenceGenerator(name = "life_habits_seq_gen", sequenceName = "life_habits_id_life_habits_seq", allocationSize = 1)
    @Column(name = "id_life_habits")
    private Long idLifeHabits;

    @Column(name = "id_child", nullable = false)
    private Long childId;

    @Type(JsonBinaryType.class)
    @Column(name = "habits_data", columnDefinition = "jsonb")
    private HabitsDto habitsData;
}
