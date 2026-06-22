// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.validator;

import org.apache.commons.lang3.StringUtils;

import com.opencsv.exceptions.CsvValidationException;

public class CsvIntegerValidator extends BaseValidator {

    @Override
    public void validate(String value, String columnName) throws CsvValidationException {
        if (!StringUtils.isBlank(value)) {
            if (!StringUtils.isNumeric(value)) {
                throw new CsvValidationException("Invalid field '" + columnName + "' : must be an integer");
            } else if (Integer.valueOf(value) < 0) {
                throw new CsvValidationException("Invalid field '" + columnName + "' : must be a positive integer");
            }
        }
    }
}
