// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.mappers;

import com.docaposte.ase.dto.forms.CommentaryDto;
import com.docaposte.ase.entity.forms.Commentary;

public class CommentaryMapper {

    private CommentaryMapper() {
        // Prevent instantiation
    }

    public static CommentaryDto toDto(Commentary entity) {
        return CommentaryDto.builder()
                .id(entity.getId())
                .commentary(entity.getComment())
                .thematicSheetId(entity.getThematicSheet() != null ? entity.getThematicSheet().getId() : null)
                .answerFormId(entity.getAnswerForm().getId())
                .type(entity.getCommentaryType())
                .build();
    }

    public static Commentary toEntity(CommentaryDto dto) {
        return Commentary.builder()
                .id(dto.getId())
                .comment(dto.getCommentary())
                .thematicSheet(com.docaposte.ase.entity.forms.ThematicSheet.builder().id(dto.getThematicSheetId()).build())
                .answerForm(com.docaposte.ase.entity.forms.AnswerForm.builder().id(dto.getAnswerFormId()).build())
                .commentaryType(dto.getType())
                .build();
    }
}