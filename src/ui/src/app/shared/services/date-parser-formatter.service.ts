// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

// custom-date-parser-formatter.service.ts
import { Injectable } from '@angular/core';
import { NgbDateParserFormatter, NgbDateStruct } from '@ng-bootstrap/ng-bootstrap';

@Injectable()
export class CustomDateParserFormatter extends NgbDateParserFormatter {

  parse(value: string): NgbDateStruct | null {
    if (value) {
      const dateParts = value.trim().split('/');
      if (dateParts.length === 3) {
        const day = parseInt(dateParts[0], 10);
        const month = parseInt(dateParts[1], 10);
        const year = parseInt(dateParts[2], 10);
        if (!isNaN(day) && !isNaN(month) && !isNaN(year)) {
          return { day, month, year };
        }
      }
    }
    return null;
  }

  format(date: NgbDateStruct | null): string {
    if (!date) {
      return '';
    }
    const day = this.padNumber(date.day);
    const month = this.padNumber(date.month);
    const year = date.year;
    return `${day}/${month}/${year}`;
  }

  private padNumber(value: number): string {
    if (isNumber(value)) {
      return (`0${value}`).slice(-2);
    } else {
      return '';
    }
  }
}

function isNumber(value: any): boolean {
  return !isNaN(parseFloat(value)) && isFinite(value);
}
