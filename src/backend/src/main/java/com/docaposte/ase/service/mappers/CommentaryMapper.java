// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.mappers;

import com.docaposte.ase.dto.forms.CommentaryDto;
import com.docaposte.ase.entity.forms.Commentary;
import lombok.experimental.UtilityClass;

@UtilityClass
public class CommentaryMapper {

    public static CommentaryDto toDto(Commentary entity) {
        return CommentaryDto.builder()
                .id(entity.getId())
                .commentary(entity.getComment())
                .author(entity.getAuthor() != null ? entity.getAuthor().toProfessionalDto() : null)
                .thematicSheetId(entity.getThematicSheet() != null ? entity.getThematicSheet().getId() : null)
                .answerFormId(entity.getAnswerForm().getId())
                .type(entity.getCommentaryType())
                .createdDate(entity.getCreatedDate())
                .build();
    }
}