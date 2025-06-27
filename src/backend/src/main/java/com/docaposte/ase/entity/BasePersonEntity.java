// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.LocalDate;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@MappedSuperclass
@SuperBuilder
@NoArgsConstructor
@Data
public abstract class BasePersonEntity {

    @ManyToOne
    @JoinColumn(name = "id_person", nullable = false)
    protected Person person;

    @Transient
    public String getFirstAndLastName() {
        return person.getFirstAndLastName();
    }

    @Transient
    public String getFirstName() {
        return person.getFirstName();
    }

    @Transient
    public String getLastName() {
        return person.getLastName();
    }

    @Transient
    public String getEmail() {
        return person.getEmail();
    }

    @Transient
    public Department getDepartment() {
        return person.getDepartment();
    }

    @Transient
    public LocalDate getDateOfBirth() {
        return person.getDateOfBirth();
    }
}

