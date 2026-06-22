// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.dto;

import com.docaposte.ase.csv.strategy.CsvTrimmed;
import com.docaposte.ase.csv.strategy.TrimmedStringConverter;
import com.docaposte.ase.csv.validator.CsvBooleanValidator;
import com.docaposte.ase.dto.ChildMappingDto;
import com.docaposte.ase.enums.EnumCsvMappingType;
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
@VisitingRightUpper(visitingRight = "visitationRight")
public class MappingCsvDto {

    @Size(max = 100)
    @CsvBindByName
    @CsvCustomBindByName(column = "identifiant_enfant", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    @NotBlank(message = "identifiant_enfant must not be null or empty")
    private String childExternalId;

    @Size(max = 100)
    @CsvBindByName
    @CsvCustomBindByName(column = "identifiant_rattachement", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    @NotNull(message = "identifiant_rattachement must not be null")
    private String actorExternalId;

    @Size(max = 9)
    @CsvBindByName(column = "type")
    @NotBlank(message = "type must not be null or empty")
    @Pattern(regexp = "^(PROCHE|PRO|STRUCTURE)$", message = "type must be PROCHE, PRO or STRUCTURE")
    private String type;

    @CsvBindByName(column = "exe_parent")
    @PreAssignmentValidator(validator = CsvBooleanValidator.class)
    private Boolean parentalAuthority;

    @CsvBindByName(column = "droit_visite")
    private String visitationRight;

    @Size(max = 50)
    @CsvBindByName(column = "droit_visite_freq")
    private String visitationFrequency;

    @PreAssignmentValidator(validator = CsvBooleanValidator.class)
    @CsvBindByName(column = "droit_sortie")
    private Boolean outingRight;

    @Size(max = 50)
    @CsvBindByName(column = "droit_sortie_freq")
    private String outingFrequency;

    @PreAssignmentValidator(validator = CsvBooleanValidator.class)
    @CsvBindByName(column = "droit_hebergement")
    private Boolean housingRight;

    @Size(max = 50)
    @CsvBindByName(column = "droit_hebergement_freq")
    private String housingFrequency;


    public ChildMappingDto toChildMapping() {
        return  ChildMappingDto.builder()
                .actorExternalId(actorExternalId)
                .childExternalId(childExternalId)
                .type(EnumCsvMappingType.fromValue(type))
                .build();
    }
}
