// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.validator;

import org.apache.commons.lang3.BooleanUtils;

import com.opencsv.exceptions.CsvValidationException;

public class CsvBooleanValidator extends BaseValidator {

    @Override
    public void validate(String value, String columnName) throws CsvValidationException {
        if (BooleanUtils.toBooleanObject(value) == null && value != null && !value.isEmpty()) {
            throw new CsvValidationException("Invalid field '" + columnName + "' : must be a boolean 'true' or 'false'");
        }
    }
}