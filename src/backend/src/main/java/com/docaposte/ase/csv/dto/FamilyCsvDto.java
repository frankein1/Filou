// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.dto;

import java.time.LocalDate;

import com.docaposte.ase.csv.strategy.CsvTrimmed;
import com.docaposte.ase.csv.strategy.TrimmedStringConverter;
import com.docaposte.ase.csv.validator.CsvLocalDateValidator;
import com.docaposte.ase.util.CsvUtils;
import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvCustomBindByName;
import com.opencsv.bean.CsvDate;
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
public class FamilyCsvDto{

    @Size(max = 100)
    @CsvBindByName
    @CsvCustomBindByName(column = "id_externe", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    @NotBlank(message = "id_externe must not be null or empty")
    private String externalId;

    @Size(max = 64)
    @CsvBindByName(column = "nom")
    @NotBlank(message = "nom must not be null or empty")
    @Pattern(regexp = CsvUtils.NAME_REGEX, message = "nom " + CsvUtils.NAME_ERROR_MESSAGE)
    private String lastName;

    @Size(max = 50)
    @CsvBindByName(column = "prenom")
    @NotBlank(message = "prenom must not be null or empty")
    @Pattern(regexp = CsvUtils.NAME_REGEX, message = "prenom " + CsvUtils.NAME_ERROR_MESSAGE)
    private String firstName;

    @CsvBindByName(column = "date_naissance")
    @PreAssignmentValidator(validator = CsvLocalDateValidator.class)
    @CsvDate("yyyy-MM-dd")
    @NotNull(message = "date_naissance must not be null")
    private LocalDate birthDate;

    @CsvBindByName(column = "date_deces")
    @PreAssignmentValidator(validator = CsvLocalDateValidator.class)
    @CsvDate("yyyy-MM-dd")
    private LocalDate deceasedDate;

    @Pattern(regexp = CsvUtils.SOCIAL_SECURITY_NUMBER_REGEX, message = "num_secu_social " + CsvUtils.SOCIAL_SECURITY_NUMBER_ERROR_MESSAGE)
    @CsvBindByName(column = "num_secu_social")
    private String socialSecurityNumber;

    @Pattern(regexp = CsvUtils.PHONE_REGEX, message = "telephone "
            + CsvUtils.PHONE_ERROR_MESSAGE)
    @CsvBindByName
    @CsvCustomBindByName(column = "telephone", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    private String phone;

    @Pattern(regexp = CsvUtils.PHONE_REGEX, message = "telephone_mobile "
            + CsvUtils.PHONE_ERROR_MESSAGE)
    @CsvBindByName
    @CsvCustomBindByName(column = "telephone_mobile", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    private String mobilePhone;

    @Pattern(regexp = CsvUtils.PHONE_REGEX, message = "telephone_travail "
            + CsvUtils.PHONE_ERROR_MESSAGE)
    @CsvBindByName
    @CsvCustomBindByName(column = "telephone_travail", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    private String workPhone;

    @Pattern(regexp = CsvUtils.EMAIL_REGEX_NULLABLE,
            message = CsvUtils.EMAIL_ERROR_MESSAGE)
    @CsvBindByName
    @CsvCustomBindByName(column = "email", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    private String email;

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
    @CsvBindByName
    @CsvCustomBindByName(column = "code_postal", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    private String postalCode;

    @CsvBindByName(column = "lien_description")
    private String relationDescription;

    @CsvBindByName
    @CsvCustomBindByName(column = "lien_id", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    @NotNull
    private String relationCode;
}
