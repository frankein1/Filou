// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exception;

import org.springframework.validation.FieldError;

import java.util.List;

public class FieldValidationException extends Exception {
    private static final long serialVersionUID = 1L;
    private final List<FieldError> fieldErrors;

    public FieldValidationException(List<FieldError> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        if(fieldErrors == null)
            return "empty list";
        for(FieldError fe : fieldErrors){
            sb.append(fe.toString());
            sb.append(" ");
        }

        return sb.toString();
    }

    public List<FieldError> getValidationErrors() {
        return fieldErrors;
    }
}
