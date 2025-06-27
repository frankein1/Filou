// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exceptions.groupFolders;

@SuppressWarnings("serial")
public class BadRequestArgumentsException extends RuntimeException {

    public BadRequestArgumentsException(String message) {
        super(message);
    }
}
