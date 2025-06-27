// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PortraitDataDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonProperty("myCaratere")
    private MyCaratereDto myCaratereDto;

    @JsonProperty("caratereChild")
    private CaratereChildDto caratereChildDto;

    @JsonProperty("centerOfInterest")
    private CenterOfInterestDto centerOfInterestDto;
}

