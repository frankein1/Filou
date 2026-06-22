// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;
import java.util.ArrayList;

import com.docaposte.ase.csv.dto.StructureCsvDto;
import com.docaposte.ase.dto.StructureDto;

import com.docaposte.ase.enums.EnumStructureType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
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
public class Structure {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "structure_seq_gen")
    @SequenceGenerator(name = "structure_seq_gen", sequenceName = "structure_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_department")
    private Department department;

    private String externalId;

    private String structureName;

    private String shortDescription;

    private String longDescription;

    private String locationDetails;

    private Integer availablePlaces;

    private String projectType;

    private String recipientComplement;

    private String address;

    private String addressComplement;

    private String addressComplement_2;

    private String postalCode;

    @Enumerated(EnumType.STRING)
    private EnumStructureType type;

    private String city;

    private Instant createdDate;

    private Instant updatedDate;

    private boolean sourceDepartment;

    private String lastName;

    private String firstName;

    private Long parentStructureId;

    @Email
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,30}$")
    @Column(name = "email", length = 64)
    private String email;

    public void updateFromCsv(StructureCsvDto strucDto, Department department) {
        this.setExternalId(strucDto.getExternalId());
        this.setStructureName(strucDto.getStructureName());
        this.setShortDescription(strucDto.getShortDescription());
        this.setLongDescription(strucDto.getLongDescription());
        this.setLocationDetails(strucDto.getLocationDetails());
        this.setAvailablePlaces(strucDto.getAvailablePlaces());
        this.setProjectType(strucDto.getProjectType());
        this.setRecipientComplement(strucDto.getRecipientComplement());
        this.setAddress(strucDto.getAddress());
        this.setAddressComplement(strucDto.getAddressComplement());
        this.setAddressComplement_2(strucDto.getAddressComplement2());
        this.setPostalCode(strucDto.getPostalCode());
        this.setCity(strucDto.getCity());
        this.setSourceDepartment(true);
        this.setDepartment(department);
        this.setLastName(strucDto.getLastName());
        this.setFirstName(strucDto.getFirstName());
        this.setEmail(strucDto.getEmail());
        this.setType(department.getStructureType());
    }

    public boolean isStructure() {
        return type == EnumStructureType.STRUCTURE || type == EnumStructureType.STRUCTURE_UNIT;
    }

    public StructureDto toDto() {
        StructureDto dto = new StructureDto();
        dto.setId(id);
        dto.setType(type);
        dto.setName(structureName);
        dto.setCity(city);
        dto.setParentStructureId(parentStructureId);
        dto.setUnitList(new ArrayList<>());
        return dto;
    }
}
