// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http;

import java.util.Set;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NextcloudUserDto {

    private String userid;
    private String displayName;
    private String email;
    private Set<String> groups;
    private String quota;
    private String language;

}
