// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class HobbiesDataDto {

    private String hobby;
    private List<String> frequency;
    private ManagerDto manager;
    private String lastEdit;

    //to avoid error when using the builder
    public HobbiesDataDto() {}

}
