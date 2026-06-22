// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity.contacts;

import com.docaposte.ase.entity.Department;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "contacts")
public class Contact {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "contacts_id_seq")
    @SequenceGenerator(name = "contacts_id_seq", sequenceName = "contacts_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Column(name = "id_person")
    private Long personId;

    @ManyToOne
    @JoinColumn(name = "departmentid")
    private Department department;

    @Column(name = "contact_type")
    private String contactType;

    @Column(name = "denomination")
    private String denomination;

    @Column(name = "url")
    private String url;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "function")
    private String function;

    @Column(name = "reporting_structure")
    private String reportingStructure;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "email")
    private String email;

    @Column(name = "category")
    private String category;

    @Column(name = "is_favorite")
    private boolean isFavorite;

    @Column(name = "external_id")
    private String externalId;

}
