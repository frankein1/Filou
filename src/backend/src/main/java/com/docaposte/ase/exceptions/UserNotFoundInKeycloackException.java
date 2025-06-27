// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exceptions;

@SuppressWarnings("serial")
public class UserNotFoundInKeycloackException extends RuntimeException {

    public UserNotFoundInKeycloackException() {
        super("User does not exist in Keycloak");
    }

}
