// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.forms;

import com.docaposte.ase.dto.ProfessionalDto;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.forms.CommentaryType;
import jakarta.persistence.Column;
import lombok.*;

import java.time.Instant;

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
    private Instant createdDate;
    private ProfessionalDto author;
}