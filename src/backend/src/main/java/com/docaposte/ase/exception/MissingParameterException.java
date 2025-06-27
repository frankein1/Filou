// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exception;

public class MissingParameterException extends Exception {

    private static final long serialVersionUID = 1L;

    public MissingParameterException(String missingParameter) {
        super(String.format("Parametre '%s' manquant", missingParameter));
    }

}
