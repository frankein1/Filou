// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ApiTypeError {

    ACCESS_DENIED("AccessDeniedFault"),
    GENERIC("GenericFault"),
    NEXTCLOUD("Nextcloud"),
    DEPARTMENT("Department"),
    INACTIVE("Inactive"),
    FIELD_VALIDATION("FieldValidationFault"),
    KEYCLOAK("KeycloakFault"),
    UNAUTHORIZED("UnauthorizedFault"),
    NOT_FOUND("ResourceNotFoundFault"),
    STATE_CHANGED("ResourceStateChangedFault");

    private String label;

}

