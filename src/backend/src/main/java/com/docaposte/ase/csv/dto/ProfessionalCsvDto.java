// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.dto;

import com.docaposte.ase.csv.strategy.CsvTrimmed;
import com.docaposte.ase.csv.strategy.TrimmedStringConverter;
import com.docaposte.ase.csv.validator.CsvLongValidator;
import com.docaposte.ase.util.CsvUtils;
import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvCustomBindByName;
import com.opencsv.bean.validators.PreAssignmentValidator;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class ProfessionalCsvDto{

    @Size(max = 100)
    @CsvBindByName
    @CsvCustomBindByName(column = "identifiant_pro", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    @NotBlank(message = "identifiant_pro must not be null or empty")
    private String externalId;

    @Size(max = 50)
    @CsvBindByName(column = "prenom")
    @NotBlank(message = "prenom must not be null or empty")
    @Pattern(regexp = CsvUtils.NAME_REGEX, message = "prenom " + CsvUtils.NAME_ERROR_MESSAGE)
    private String firstName;

    @Size(max = 64)
    @CsvBindByName(column = "nom")
    @NotBlank(message = "nom must not be null or empty")
    @Pattern(regexp = CsvUtils.NAME_REGEX, message = "nom " + CsvUtils.NAME_ERROR_MESSAGE)
    private String lastName;

    @Pattern(regexp = CsvUtils.PHONE_REGEX, message = "telephone_fixe " + CsvUtils.PHONE_ERROR_MESSAGE)
    @CsvCustomBindByName(column = "telephone_fixe", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    @CsvBindByName
    private String phone;

    @Pattern(regexp = CsvUtils.PHONE_REGEX, message = "telephone_mobile " + CsvUtils.PHONE_ERROR_MESSAGE)
    @CsvCustomBindByName(column = "telephone_mobile", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    @CsvBindByName
    private String mobilePhone;

    @Pattern(regexp = CsvUtils.EMAIL_REGEX, message = CsvUtils.EMAIL_ERROR_MESSAGE)
    @CsvCustomBindByName(column = "email", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    @CsvBindByName
    private String email;

    @Size(max = 500)
    @CsvBindByName(column = "adresse_representant")
    private String representativeAddress;

    @Size(max = 50)
    @CsvBindByName(column = "type_acteurs")
    private String actorType;

    @Size(max = 255)
    @CsvBindByName(column = "descriptif_court")
    private String shortDescription;

    @Size(max = 150)
    @CsvBindByName(column = "adresse")
    private String address;

    @Size(max = 100)
    @CsvBindByName(column = "complement_destinataire")
    private String additionalRecipientDetails;

    @Size(max = 100)
    @CsvBindByName(column = "complement_adresse")
    private String addressAdditionalDetails;

    @Size(max = 100)
    @CsvBindByName(column = "complement_adresse_2")
    private String addressAdditionalDetails2;

    @Size(max = 100)
    @CsvBindByName(column = "ville")
    private String city;

    @Size(max = 5)
    @CsvBindByName(column = "code_postal")
    private String postalCode;

    @CsvBindByName(column = "profil_id")
    @PreAssignmentValidator(validator = CsvLongValidator.class)
    @NotNull
    private Long idProfile;
}
