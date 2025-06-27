// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exception;

public class CsvBadUrlException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public CsvBadUrlException(String message) {
        super(message);
    }
}
