// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exception;

import java.util.List;

public class UnexpectedParameterValueException extends Exception {

    private static final long serialVersionUID = 1L;

    public UnexpectedParameterValueException(String parameterName, Object valueInError, List<?> expectedValues) {
        super(getMessage(parameterName, valueInError, expectedValues));
    }

    private static String getMessage(String parameterName, Object valueInError, List<?> expectedValues) {
        if (expectedValues == null) {
            return String.format("La valeur '%s' pour le parametre '%s' n'est pas correcte", valueInError.toString(), parameterName);
        }
        String[] stringValues = expectedValues.stream().map(Object::toString).toArray(String[]::new);
        String allValues = String.join(", ", stringValues);
        return String.format("La valeur '%s' pour le parametre '%s' ne correspond pas aux valeurs autorisees : [%s]",
                valueInError.toString(), parameterName, allValues);
    }
}
