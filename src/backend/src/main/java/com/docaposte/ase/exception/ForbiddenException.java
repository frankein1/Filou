// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exception;

import com.docaposte.ase.enums.ApiTypeError;

import lombok.Getter;

@Getter
public class ForbiddenException extends RuntimeException{

    private static final long serialVersionUID = 1L;
    private ApiTypeError type;

    public ForbiddenException(String msg, ApiTypeError type) {
        super(msg);
        this.type = type;
    }


}
