// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "event_seq_gen")
    @SequenceGenerator(name = "event_seq_gen", sequenceName = "event_event_id_seq", allocationSize = 1)
    @Column(name = "event_id")
    private Long eventId;

    @Column(length = 50, nullable = false)
    private String name;

    @Column(name = "start_date", nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @Column(name = "end_date")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    @Column(length = 255)
    private String place;

    @Column(length = 255)
    private String linkUrl;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @ManyToOne()
    @JoinColumn(name = "category_id")
    private Categories categories;

    @ManyToOne()
    @JoinColumn(name = "child_id")
    private Child child;
}
