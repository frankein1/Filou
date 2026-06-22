// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.docaposte.ase.entity.Person;
import com.docaposte.ase.enums.EnumPersonType;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PersonDto {

    private Long id;
    private String lastName;
    private String firstName;
    private String firstAndLastName;
    private String allFirstNames;
    private String placeOfBirth;
    private LocalDate dateOfBirth;
    private String dateOfBirthString;
    private String email;
    private Instant creationDate;
    private String phone;
    private String mobilePhone;
    private EnumPersonType type;
    private String workPhone;
    private String address;
    private String city;
    private String postalCode;
    private String addressAdditionalDetails;
    private String addressAdditionalDetails2;
    private String additionalRecipientDetails;
    private String departmentCode;
    private DepartmentDto department;

    public Person toEntity() {
        return Person.builder()
                .email(email)
                .lastName(lastName)
                .firstName(firstName)
                .dateOfBirth(dateOfBirth)
                .phone(phone)
                .type(type)
                .mobilePhone(mobilePhone)
                .workPhone(workPhone)
                .email(email)
                .address(address)
                .additionalRecipientDetails(additionalRecipientDetails)
                .addressAdditionalDetails(addressAdditionalDetails)
                .addressAdditionalDetails2(addressAdditionalDetails2)
                .city(city)
                .postalCode(postalCode)
                .build();
    }

    public String getFirstAndLastName() {
        return getFirstName() + " " + getLastName();
    }
}
