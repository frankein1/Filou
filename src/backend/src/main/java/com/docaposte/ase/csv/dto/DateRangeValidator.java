// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.dto;

import com.docaposte.ase.csv.validator.BaseValidatorDates;
import com.docaposte.ase.dto.EventsRequestDto;
import com.opencsv.bean.BeanField;
import com.opencsv.exceptions.CsvValidationException;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Field;
import java.time.LocalDate;

public class DateRangeValidator extends BaseValidatorDates<Object>{

    private String entryField;
    private String exitField;

    @Override
    public void initialize(DateRange constraintAnnotation) {
        super.initialize(constraintAnnotation);
        this.entryField = constraintAnnotation.startDate();
        this.exitField = constraintAnnotation.endDate();
    }


    @Override
    public boolean isValid(Object object, ConstraintValidatorContext context) {

        if (object instanceof EventsRequestDto) {
            return validateSpecificDTO((EventsRequestDto) object, context);
        } else {
            return validateGenericDTO(object, context);
        }
//
//
//        try {
//            Field entryField = object.getClass().getDeclaredField(this.entryField);
//            Field exitField = object.getClass().getDeclaredField(this.exitField);
//
//            entryField.setAccessible(true);
//            exitField.setAccessible(true);
//
//            LocalDate entryDate = (LocalDate) entryField.get(object);
//            LocalDate exitDate = (LocalDate) exitField.get(object);
//
//            if((entryDate != null && exitDate != null) &&  entryDate.isAfter(exitDate)) {
//
//                context.disableDefaultConstraintViolation();
//
//                String errorMessage = exitField.getName() + " must be after " + entryField.getName();
//
//                context.buildConstraintViolationWithTemplate(errorMessage)
//                         .addPropertyNode(exitField.getName())  // Add the field path
//                         .addConstraintViolation();
//
//                return false;
//            }
//
//        } catch (NoSuchFieldException | IllegalAccessException e) {
//
//            e.printStackTrace();
//            return false;
//        }
//        return true;
    }

    private boolean validateGenericDTO(Object object, ConstraintValidatorContext context) {
        try {
            Field entryField = object.getClass().getDeclaredField(this.entryField);
            Field exitField = object.getClass().getDeclaredField(this.exitField);

            entryField.setAccessible(true);
            exitField.setAccessible(true);

            LocalDate entryDate = (LocalDate) entryField.get(object);
            LocalDate exitDate = (LocalDate) exitField.get(object);

            if ((entryDate != null && exitDate != null) && entryDate.isAfter(exitDate)) {
                context.disableDefaultConstraintViolation();

                String errorMessage = exitField.getName() + " must be after " + entryField.getName();

                context.buildConstraintViolationWithTemplate(errorMessage)
                        .addPropertyNode(exitField.getName())
                        .addConstraintViolation();

                return false;
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    private boolean validateSpecificDTO(Object object, ConstraintValidatorContext context) {
        try {
            Field entryField = object.getClass().getDeclaredField(this.entryField);
            Field exitField = object.getClass().getDeclaredField(this.exitField);

            entryField.setAccessible(true);
            exitField.setAccessible(true);

            LocalDate entryDate = (LocalDate) entryField.get(object);
            LocalDate exitDate = (LocalDate) exitField.get(object);

            // Check if one date is null while the other is not
            if ((entryDate == null && exitDate != null) || (entryDate != null && exitDate == null)) {
                context.disableDefaultConstraintViolation();

                String errorMessage = "Both " + entryField.getName() + " and " + exitField.getName() + " must be either set or null";

                context.buildConstraintViolationWithTemplate(errorMessage)
                        .addPropertyNode(exitField.getName())
                        .addConstraintViolation();

                return false;
            }

            // Check if entryDate is after exitDate
            if (entryDate != null && exitDate != null && entryDate.isAfter(exitDate)) {
                context.disableDefaultConstraintViolation();

                String errorMessage = exitField.getName() + " must be after " + entryField.getName();

                context.buildConstraintViolationWithTemplate(errorMessage)
                        .addPropertyNode(exitField.getName())
                        .addConstraintViolation();

                return false;
            }

        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }

    @Override
    public boolean isValid(String s) {
        return false;
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void validate(String s, BeanField beanField) throws CsvValidationException {}
}
