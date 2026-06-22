// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export function requiredNotBlankValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = control.value;

    if (value == null || value === '') {
      return { required: true };
    }

    if (typeof value === 'string' && value.trim().length === 0) {
      return { required: true }; 
    }

    return null; 
  };
}
