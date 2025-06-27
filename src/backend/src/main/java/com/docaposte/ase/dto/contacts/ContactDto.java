// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.contacts;

import com.docaposte.ase.enums.EnumContactType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContactDto {
    private Long id;
    private EnumContactType contactType;
    private String denomination;
    private String category;
    private String phoneNumber;
    private Boolean isFavorite;
    private String url;
    private String firstName;
    private String lastName;
    private String contactName;
    private String function;
    private String reportingStructure;
    private String mobilePhone;
    private String workPhone;
    private String email;
    private List<NeedTypeItemDto> needTypes;
    private Boolean generic;
}
