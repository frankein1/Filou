// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.strategy;

import com.opencsv.bean.AbstractBeanField;

public class TrimmedStringConverter extends AbstractBeanField<String, String> {

    @Override
    protected Object convert(String value) {
        if (value == null) {
            return null;
        }

        if (field.isAnnotationPresent(CsvTrimmed.class)) {
            return value.trim();
        }

        return value;
    }

    @Override
    protected String convertToWrite(Object value) {
        return value != null ? value.toString() : "";
    }
}
