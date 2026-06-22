// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.time.LocalDate;

import com.docaposte.ase.entity.Child;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChildDto {

    private Long childId;
    private String externalId;
    private PersonDto person;
    private LocalDate exitDateASE;
    private LocalDate entryDate;
    private Integer numberOfSiblings;
    private Boolean disabilityNotification;
    private String disabilityType;
    private String nextcloudGroup;
    private Long vaultId;
    private Boolean sourceDepartment;
    private DepartmentDto department;

    public ChildDto(Long childId){
        this.childId = childId;
    }

    public Child toChild() {
        Child child = new Child();
        child.setExternalId(getExternalId());
        child.setDisabilityNotification(this.getDisabilityNotification());
        child.setDisabilityType(this.getDisabilityType());
        child.setEntryAseDate(this.getEntryDate());
        child.setExitAseDate(this.getExitDateASE());
        child.setNumberOfSiblings(this.getNumberOfSiblings());
        child.setNextcloudGroup(this.getNextcloudGroup());
        return child;
    }

}
