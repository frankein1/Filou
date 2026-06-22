// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.dto;

import com.docaposte.ase.csv.strategy.CsvTrimmed;
import com.docaposte.ase.csv.strategy.TrimmedStringConverter;
import com.docaposte.ase.csv.validator.CsvLongValidator;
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

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DateRange(startDate = "placementStartDate", endDate = "placementEndDate")
public class PlacementCsvDto {

    @Size(max = 100)
    @CsvBindByName
    @CsvCustomBindByName(column = "id_placement", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    @NotBlank(message = "id_placement must not be null or empty")
    private String placementId;

    @Size(max = 100)
    @CsvBindByName
    @CsvCustomBindByName(column = "id_enfant", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    @NotBlank(message = "id_enfant must not be null or empty")
    private String childExternalId;

    @CsvBindByName(column = "type_event")
    @PreAssignmentValidator(validator = CsvLongValidator.class)
    @NotNull(message = "type_event must not be null or empty")
    private Long categoryId;

    @Size(max = 50)
    @CsvBindByName(column = "intitule_event")
    @NotBlank(message = "intitule_event must not be null or empty")
    private String placementName;

    @Size(max = 15)
    @CsvBindByName(column = "type_prise_en_charge")
    @Pattern(regexp = "JUDICIAIRE|ADMINISTRATIF|AUTRES",
            message = "Value must match one of the enum values: JUDICIAIRE, ADMINISTRATIF, AUTRES")
    private String typeOfSupport;

    @Size(max = 100)
    @CsvBindByName(column = "detail_event")
    @NotBlank(message = "detail_event must not be null or empty")
    private String placementDetail;

    @CsvBindByName(column = "description_event")
    private String placementDescription;

    @CsvBindByName(column = "date_debut_event")
    @CsvDate("yyyy-MM-dd")
    @NotNull(message = "date_debut_event must not be null or empty")
    private LocalDate placementStartDate;

    @CsvBindByName(column = "date_fin_event")
    @CsvDate("yyyy-MM-dd")
    private LocalDate placementEndDate;

    @Size(max = 100)
    @CsvBindByName
    @CsvCustomBindByName(column = "id_professionnel", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    private String professionalId;

    @Size(max = 100)
    @CsvBindByName
    @CsvCustomBindByName(column = "id_structure", converter = TrimmedStringConverter.class)
    @CsvTrimmed
    private String structureId;
}
