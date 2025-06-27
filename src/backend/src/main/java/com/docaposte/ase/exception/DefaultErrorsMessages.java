// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exception;

public enum DefaultErrorsMessages {
    UNEXPECTED_ERROR("Unexpected error"),
    INVALID_ID("Invalid ID");

    private final String message;

    DefaultErrorsMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
