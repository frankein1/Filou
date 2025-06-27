// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.dto;

import com.docaposte.ase.csv.CsvLongValidator;
import com.opencsv.bean.CsvBindByName;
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
    @CsvBindByName(column = "id_placement")
    @NotBlank(message = "id_placement must not be null or empty")
    private String placementId; // Placement identifier

    @Size(max = 100)
    @CsvBindByName(column = "id_enfant")
    @NotBlank(message = "id_enfant must not be null or empty")
    private String childExternalId; // Child identifier

    @CsvBindByName(column = "type_event")
    @PreAssignmentValidator(validator = CsvLongValidator.class)
    @NotNull(message = "type_event must not be null or empty")
    private Long categoryId; // Category identifier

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
    private String placementDescription; // Description of the placement

    @CsvBindByName(column = "date_debut_event")
    @CsvDate("yyyy-MM-dd")
    @NotNull(message = "date_debut_event must not be null or empty")
    private LocalDate placementStartDate; // Placement start date

    @CsvBindByName(column = "date_fin_event")
    @CsvDate("yyyy-MM-dd")
    private LocalDate placementEndDate; // Placement end date

    @Size(max = 100)
    @CsvBindByName(column = "id_professionnel")
    private String professionalId; // Professional identifier

    @Size(max = 100)
    @CsvBindByName(column = "id_structure")
    private String structureId; // Professional identifier
}
