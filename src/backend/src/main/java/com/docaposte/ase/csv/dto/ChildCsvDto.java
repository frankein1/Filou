// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.dto;

import java.time.LocalDate;

import com.docaposte.ase.csv.strategy.CsvTrimmed;
import com.docaposte.ase.csv.strategy.TrimmedStringConverter;
import com.docaposte.ase.csv.validator.CsvBooleanValidator;
import com.docaposte.ase.csv.validator.CsvIntegerValidator;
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
@DateRange(startDate = "entryDateASE", endDate = "exitDateASE")
public class ChildCsvDto{

    @Size(max = 100)
    @CsvBindByName
    @CsvCustomBindByName(column = "id_enfant", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    @NotBlank(message = "id_enfant must not be null or empty")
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

    @Size(max = 100)
    @CsvBindByName(column = "prenoms")
    private String allFirstNames;

    @CsvBindByName(column = "date_naissance")
    @PreAssignmentValidator(validator = CsvLocalDateValidator.class)
    @NotNull
    @CsvDate("yyyy-MM-dd")
    private LocalDate dateOfBirth;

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

    @Size(max = 5)
    @CsvBindByName
    @CsvCustomBindByName(column = "code_postal", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    private String postalCode;

    @Size(max = 100)
    @CsvBindByName(column = "ville")
    private String city;

    @Size(max = 100)
    @CsvBindByName(column = "lieu_naissance")
    private String placeOfBirth;

    @CsvBindByName(column = "date_sortie_ASE")
    @PreAssignmentValidator(validator = CsvLocalDateValidator.class)
    @CsvDate("yyyy-MM-dd")
    private LocalDate exitDateASE;

    @CsvBindByName(column = "date_entree")
    @PreAssignmentValidator(validator = CsvLocalDateValidator.class)
    @CsvDate("yyyy-MM-dd")
    @NotNull
    private LocalDate entryDateASE;

    @PreAssignmentValidator(validator = CsvIntegerValidator.class)
    @CsvBindByName(column = "nb_freres_soeurs")
    private Integer numberOfSiblings;

    @PreAssignmentValidator(validator = CsvBooleanValidator.class)
    @CsvBindByName(column = "notification_handicap")
    @NotNull(message = "notification_handicap must not be null")
    private Boolean disabilityNotification;

    @Size(max = 250)
    @CsvBindByName(column = "type_handicap")
    private String disabilityType;
}
