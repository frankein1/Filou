// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv;

import java.util.List;

import com.opencsv.exceptions.CsvConstraintViolationException;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CustomCsvConstraintViolationException extends CsvConstraintViolationException{

    private static final long serialVersionUID = 1L;

    private final List<String> errors;

}
