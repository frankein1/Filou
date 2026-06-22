// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.validator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.apache.commons.lang3.StringUtils;

import com.opencsv.exceptions.CsvValidationException;

public class CsvLocalDateValidator extends BaseValidator {

    @Override
    public void validate(String value, String columnName) throws CsvValidationException {
        if (!StringUtils.isEmpty(value)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            try {
                LocalDate.parse(value, formatter);
            } catch (DateTimeParseException e) {
                throw new CsvValidationException("Invalid field '" + columnName + "' : must match date format 'AAAA-MM-JJ'");
            }
        }
    }

}
