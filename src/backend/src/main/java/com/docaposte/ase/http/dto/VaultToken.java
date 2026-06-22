// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class VaultToken {

    @JsonProperty("expires_in")
    private Integer expiresIn;
    
    @JsonProperty("access_token")
    private String accessToken;
    
}
