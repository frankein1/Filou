// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.dto;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Custom annotation to validate date range
@Constraint(validatedBy = VisitingRightUpperValidator.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface VisitingRightUpper {

    Class<?>[] groups() default {}; // Default groups

    Class<? extends Payload>[] payload() default {}; // Default payload

    String visitingRight(); // The name of the start date field
    String message() default "Value must match one of the enum values: OUI, NON, MEDIATISEE"; // Default error message


}
