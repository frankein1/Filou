// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exception;

public class EmailAlreadyUsedException extends Exception {

    private static final long serialVersionUID = 1L;

    public EmailAlreadyUsedException(String email) {
        super(String.format("User already exists with this email %s", email));
    }

}
