// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;
import java.time.LocalDate;

import com.docaposte.ase.csv.dto.ChildCsvDto;
import com.docaposte.ase.csv.dto.FamilyCsvDto;
import com.docaposte.ase.csv.dto.ProfessionalCsvDto;
import com.docaposte.ase.dto.PersonDto;
import com.docaposte.ase.enums.EnumPersonType;
import com.docaposte.ase.util.DateUtils;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Email;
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
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "person_seq_gen")
    @SequenceGenerator(name = "person_seq_gen", sequenceName = "person_id_person_seq", allocationSize = 100)
    @Column(name = "id_person")
    private Long id;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "first_name")
    private String firstName;

    private String allFirstNames;

    private String placeOfBirth;

    private LocalDate dateOfBirth;

    @ManyToOne
    @JoinColumn(name = "id_department")
    private Department department;

    @Email
    @Column(name = "email", length = 64,  unique = true)
    private String email;

    @Column(name = "created_date")
    private Instant createdDate;

    @Column(name = "updated_date")
    private Instant updatedDate;

    private String phone;

    private String mobilePhone;

    private String workPhone;

    private String address;

    private String city;

    @Enumerated(EnumType.STRING)
    private EnumPersonType type;

    private String postalCode;

    private String addressAdditionalDetails;

    @Column(name = "address_additional_details_2")
    private String addressAdditionalDetails2;

    private String additionalRecipientDetails;

    @PrePersist
    protected void onCreate() {
        this.createdDate = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedDate = Instant.now();
    }

    public PersonDto toDto() {
        return PersonDto.builder()
        .id(id)
        .email(email)
        .lastName(lastName)
        .firstName(firstName)
        .firstAndLastName(getFirstAndLastName())
        .dateOfBirth(dateOfBirth)
        .dateOfBirthString(dateOfBirth == null ? null : dateOfBirth.format(DateUtils.DATE_FORMATTER))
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
        .departmentCode(department.getCode())
        .build();
    }

    @Transient
    public String getFirstAndLastName() {
        return getFirstName() + " " + getLastName();
    }

    public void update(PersonDto person) {
        setEmail(person.getEmail());
        setLastName(person.getLastName());
        setFirstName(person.getFirstName());
        setAllFirstNames(person.getAllFirstNames());
        setDateOfBirth(person.getDateOfBirth());
        setPhone(person.getPhone());
        setMobilePhone(person.getMobilePhone());
        setWorkPhone(person.getWorkPhone());
        setAddress(person.getAddress());
        setPostalCode(person.getPostalCode());
        setCity(person.getCity());
        setAddressAdditionalDetails(person.getAddressAdditionalDetails());
        setAddressAdditionalDetails2(person.getAddressAdditionalDetails2());
        setAdditionalRecipientDetails(person.getAdditionalRecipientDetails());
        setPlaceOfBirth(person.getPlaceOfBirth());
        if (person.getDateOfBirthString() != null) {
            setDateOfBirth(LocalDate.parse(person.getDateOfBirthString(), DateUtils.DATE_FORMATTER));
        }
    }

    public void updateFromCsv(ChildCsvDto childCsv) {
        setLastName(childCsv.getLastName());
        setFirstName(childCsv.getFirstName());
        setAllFirstNames(childCsv.getAllFirstNames());
        setDateOfBirth(childCsv.getDateOfBirth());
        setPhone(childCsv.getPhone());
        setMobilePhone(childCsv.getMobilePhone());
        setWorkPhone(childCsv.getWorkPhone());
        setAddress(childCsv.getAddress());
        setPostalCode(childCsv.getPostalCode());
        setCity(childCsv.getCity());
        setAddressAdditionalDetails(childCsv.getAddressAdditionalDetails());
        setAddressAdditionalDetails2(childCsv.getAddressAdditionalDetails2());
        setAdditionalRecipientDetails(childCsv.getAdditionalRecipientDetails());
        setPlaceOfBirth(childCsv.getPlaceOfBirth());
        setType(EnumPersonType.CHILD);
    }

    public void updateFromCsv(FamilyCsvDto familyCsv) {
        setEmail(familyCsv.getEmail());
        setLastName(familyCsv.getLastName());
        setFirstName(familyCsv.getFirstName());
        setDateOfBirth(familyCsv.getBirthDate());
        setPhone(familyCsv.getPhone());
        setMobilePhone(familyCsv.getMobilePhone());
        setWorkPhone(familyCsv.getWorkPhone());
        setAddress(familyCsv.getAddress());
        setPostalCode(familyCsv.getPostalCode());
        setCity(familyCsv.getCity());
        setAddressAdditionalDetails(familyCsv.getAddressAdditionalDetails());
        setAddressAdditionalDetails2(familyCsv.getAddressAdditionalDetails2());
        setAdditionalRecipientDetails(familyCsv.getAdditionalRecipientDetails());
        setType(EnumPersonType.FAMILY);
    }

    public void updateFromCsv(ProfessionalCsvDto proCsv) {
        setEmail(proCsv.getEmail());
        setLastName(proCsv.getLastName());
        setFirstName(proCsv.getFirstName());
        setPhone(proCsv.getPhone());
        setWorkPhone(proCsv.getPhone());
        setMobilePhone(proCsv.getMobilePhone());
        setAddress(proCsv.getAddress());
        setPostalCode(proCsv.getPostalCode());
        setCity(proCsv.getCity());
        setAddressAdditionalDetails(proCsv.getAddressAdditionalDetails());
        setAddressAdditionalDetails2(proCsv.getAddressAdditionalDetails2());
        setAdditionalRecipientDetails(proCsv.getAdditionalRecipientDetails());
        setType(EnumPersonType.PROFESSIONAL);
    }
}
