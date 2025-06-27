// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.mappers;

import com.docaposte.ase.dto.forms.FormDto;
import com.docaposte.ase.dto.forms.ThematicSheetDto;
import com.docaposte.ase.entity.forms.Form;

import java.util.List;

public class FormMapper {

    private FormMapper() {
        // Private constructor to prevent instantiation
    }

    public static Form toEntity(FormDto formDto) {
        return Form.builder()
                .title(formDto.getTitle())
                .id(formDto.getId())
                .build();
    }

    public static FormDto toDto(Form form, List<ThematicSheetDto> thematicSheets) {
        return FormDto.builder()
                .title(form.getTitle())
                .id(form.getId())
                .thematicSheets(thematicSheets)
                .build();
    }
}
