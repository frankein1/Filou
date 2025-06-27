// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.forms;

import com.docaposte.ase.entity.forms.Form;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UtilsCardDto {
    private String cardLabel;
    private FormLinkDto[] formLinks;
}