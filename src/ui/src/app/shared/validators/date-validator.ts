// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { AbstractControl, ValidationErrors } from '@angular/forms';
import { NgbDateStruct } from '@ng-bootstrap/ng-bootstrap';

export class DateValidator {

  static dateFormat(control: AbstractControl): ValidationErrors | null {
    const value: NgbDateStruct = control.value;

    if (!value) {
      return null;
    }

    if (!value.year || !value.month || !value.day) {
      return { invalidDate: true };
    }

    const date = new Date(value.year, value.month - 1, value.day);
    if (
      date.getFullYear() !== value.year ||
      date.getMonth() + 1 !== value.month ||
      date.getDate() !== value.day
    ) {
      return { invalidDate: true };
    }

    return null; 
  }

}
