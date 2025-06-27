// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exception;

import lombok.Getter;

@Getter
public class KeycloakException extends Exception {
    private static final long serialVersionUID = 1L;

    private Integer status;

    public KeycloakException(String message, Integer status) {
        super(message);
        this.status = status;
    }

    public KeycloakException(String message) {
        super(message);
    }
}
