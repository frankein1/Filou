// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.validator;

import com.docaposte.ase.csv.dto.DateRange;
import com.opencsv.bean.validators.StringValidator;
import jakarta.validation.ConstraintValidator;

public abstract class BaseValidatorDates<T> implements ConstraintValidator<DateRange, T> , StringValidator {

    protected String bindingName;

    @Override
    public void setParameterString(String bindingName) {
        this.bindingName = bindingName;
    }

    public void initialize(DateRange constraintAnnotation) {
    }
}
