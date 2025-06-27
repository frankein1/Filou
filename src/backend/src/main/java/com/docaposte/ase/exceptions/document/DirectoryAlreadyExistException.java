// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exceptions.document;

@SuppressWarnings("serial")
public class DirectoryAlreadyExistException extends RuntimeException {

    public DirectoryAlreadyExistException(String message) {
        super(message);
    }
}
