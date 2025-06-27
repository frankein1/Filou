// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.mappers;

import com.docaposte.ase.dto.forms.ThematicSheetDto;
import com.docaposte.ase.entity.forms.ThematicSheet;

public class ThematicSheetMapper {
    public static ThematicSheetDto toDto(ThematicSheet thematicSheet) {
        return ThematicSheetDto.builder()
                .title(thematicSheet.getTitle())
                .id(thematicSheet.getId())
                .build();
    }

    public static ThematicSheet toEntity(ThematicSheetDto thematicSheetDto) {
        return ThematicSheet.builder()
                .title(thematicSheetDto.getTitle())
                .build();
    }
}
