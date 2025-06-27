// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import com.docaposte.ase.enums.TypeStructure;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfessionalStructureDTO {
    private Long professionalId;
    private String professionalFirstName;
    private String professionalLastName;
    private String professionalEmail;

    private Long structureId;
    private String structureName;
    private TypeStructure structureType;
    private String groupeVie;
    private String city;
    private boolean droitsGestion;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean sourceDepartment;

    private Long userId;

    private List<ChildDto> children ;

    public ProfessionalStructureDTO(Long professionalId, String professionalFirstName,String professionalLastName, String professionalEmail,
                                    Long structureId, String structureName, TypeStructure structureType, String groupeVie,String city,
                                    LocalDate startDate, LocalDate endDate, Long userId, boolean manageRight, boolean sourceDepartment) {
        this.professionalId = professionalId;
        this.professionalLastName = professionalLastName;
        this.professionalFirstName = professionalFirstName;
        this.professionalEmail = professionalEmail;
        this.structureId = structureId;
        this.structureName = structureName;
        this.structureType = structureType;
        this.city = city;
        this.groupeVie = groupeVie;
        this.startDate = startDate;
        this.endDate = endDate;
        this.children = new ArrayList<>();
        this.userId = userId;
        this.droitsGestion = manageRight;
        this.sourceDepartment = sourceDepartment;
    }
}