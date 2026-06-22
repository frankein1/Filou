// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.validator;

import com.opencsv.bean.BeanField;
import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.validators.StringValidator;
import com.opencsv.exceptions.CsvValidationException;

import lombok.Getter;

@Getter
public abstract class BaseValidator implements StringValidator {

    protected String bindingName;

    @Override
    public boolean isValid(String value) {
        return true;
    }

    @SuppressWarnings("rawtypes")
    @Override
    public void validate(String value, BeanField field) throws CsvValidationException {
        CsvBindByName annotation = field.getField().getDeclaredAnnotation(CsvBindByName.class);
        validate(value, annotation.column());
    }

    @Override
    public void setParameterString(String bindingName) {
        this.bindingName = bindingName;
    }

    public abstract void validate(String value, String column) throws CsvValidationException;
}
