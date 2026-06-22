// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.dto;

import java.lang.reflect.Field;
import java.util.Arrays;

import com.docaposte.ase.csv.validator.BaseValidatorVisitingRight;
import com.docaposte.ase.enums.EnumVisitingRight;
import com.opencsv.bean.BeanField;
import com.opencsv.exceptions.CsvValidationException;

import jakarta.validation.ConstraintValidatorContext;

public class VisitingRightUpperValidator extends BaseValidatorVisitingRight<Object> {

    private String visitingRightField;

    @Override
    public void initialize(VisitingRightUpper constraintAnnotation) {
        super.initialize(constraintAnnotation);
        this.visitingRightField = constraintAnnotation.visitingRight();
    }


    @Override
    public boolean isValid(Object object, ConstraintValidatorContext context) {
        return validateGenericDTO(object, context);
    }

    private boolean validateGenericDTO(Object object, ConstraintValidatorContext context) {
        try {
            Field visitingRightField = object.getClass().getDeclaredField(this.visitingRightField);

            visitingRightField.setAccessible(true);

            String visitingRight = (String) visitingRightField.get(object);

            if (visitingRight != null && !isVisingRightValid(visitingRight, EnumVisitingRight.class)) {
                context.disableDefaultConstraintViolation();

                String errorMessage = visitingRightField.getName() +
                        " must be one of the following values: OUI, NON, MEDIATISEE";

                context.buildConstraintViolationWithTemplate(errorMessage)
                        .addPropertyNode(visitingRightField.getName())
                        .addConstraintViolation();

                return false;
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    public static boolean isVisingRightValid(String value, Class<? extends Enum<?>> enumClass) {
        return Arrays.stream(enumClass.getEnumConstants())
                .anyMatch(e -> ((EnumVisitingRight) e).getVisitingRight().equals(value.toUpperCase()));
    }

    @Override
    public boolean isValid(String s) {
        return false;
    }


    @Override
    public void validate(String value, @SuppressWarnings("rawtypes") BeanField field) throws CsvValidationException {

    }
}
