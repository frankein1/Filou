// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.forms;

import com.docaposte.ase.entity.forms.CommentaryType;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentaryDto {
    private Long id;
    private String commentary;
    private Long thematicSheetId;
    private Long answerFormId;
    private CommentaryType type;
}