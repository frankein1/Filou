// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.lifehabits;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HygieneDto implements Serializable{

    private static final long serialVersionUID = 1L;

    private String enuresis;
    private String encopresis;
    private String bodyCare;
    private String other;
    private String lastEdit;
}