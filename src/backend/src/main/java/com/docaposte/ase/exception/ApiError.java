// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exception;

import java.io.Serializable;
import java.util.List;

import com.docaposte.ase.enums.ApiTypeError;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class ApiError implements Serializable {
    private static final long serialVersionUID = -4848212819320796984L;

    private ApiTypeError typeError;
    private String message;
    private List<String> causes;

    public ApiError() {
    }

    public ApiError(String message) {
        this.message = message;
    }

}
