// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exception;

public class ProfileWihoutPermissionException extends Exception {

    private static final long serialVersionUID = 1L;

    public ProfileWihoutPermissionException(String profileCode) {
        super(String.format("Profile %s has no permissions , it's not possible to create a user", profileCode));
    }

    public ProfileWihoutPermissionException(String profileCode, boolean isFrench) {
        super(String.format("Le profil %s n'a pas les permissions nécessaires, il est impossible de créer un utilisateur", profileCode));
    }
}
