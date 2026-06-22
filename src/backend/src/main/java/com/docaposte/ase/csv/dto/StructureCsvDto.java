// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.dto;

import com.docaposte.ase.csv.strategy.TrimmedStringConverter;
import com.docaposte.ase.csv.validator.CsvIntegerValidator;
import com.docaposte.ase.util.CsvUtils;
import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvCustomBindByName;
import com.opencsv.bean.validators.PreAssignmentValidator;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StructureCsvDto{

    @Size(max = 100)
    @CsvBindByName
    @CsvCustomBindByName(column = "id_structure", converter = TrimmedStringConverter.class)
    @NotBlank(message = "id_structure must not be null or empty")
    private String externalId;

    @Size(max = 100)
    @CsvBindByName(column = "nom_structure")
    @NotBlank(message = "nom_structure must not be null or empty")
    private String structureName;

    @Size(max = 250)
    @CsvBindByName(column = "descriptif_court_structure")
    private String shortDescription;

    @CsvBindByName(column = "descriptif_long_structure")
    private String longDescription;

    @Size(max = 500)
    @CsvBindByName(column = "detail_du_lieu")
    private String locationDetails;

    @PreAssignmentValidator(validator = CsvIntegerValidator.class)
    @CsvBindByName(column = "nombre_places_structure")
    private Integer availablePlaces;

    @Size(max = 100)
    @CsvBindByName(column = "type_projet_structure")
    private String projectType;

    @Size(max = 100)
    @CsvBindByName(column = "complement_destinataire")
    private String recipientComplement;

    @Size(max = 150)
    @CsvBindByName(column = "adresse")
    private String address;

    @Size(max = 100)
    @CsvBindByName(column = "complement_adresse")
    private String addressComplement;

    @Size(max = 100)
    @CsvBindByName(column = "complement_adresse_2")
    private String addressComplement2;

    @Size(max = 5)
    @CsvBindByName
    @CsvCustomBindByName(column = "code_postal", converter = TrimmedStringConverter.class)
    private String postalCode;

    @Size(max = 100)
    @CsvBindByName(column = "ville")
    private String city;

    @Size(max = 64)
    @CsvBindByName(column = "nom")
    private String lastName;

    @Size(max = 50)
    @CsvBindByName(column = "prenom")
    private String firstName;

    @Size(max = 64)
    @Pattern(regexp = CsvUtils.EMAIL_REGEX_NULLABLE, message = CsvUtils.EMAIL_ERROR_MESSAGE)
    @CsvBindByName
    @CsvCustomBindByName(column = "email", converter = TrimmedStringConverter.class)
    private String email;
}
