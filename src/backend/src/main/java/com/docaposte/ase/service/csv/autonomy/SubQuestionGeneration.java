// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv.autonomy;

import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.forms.Question;

import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class SubQuestionGeneration {
    private Question question;
    private String subQuestionReference;
    private Department currentDepartment;
}
