// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'dashIfEmpty'
})
export class ReplaceNullWithDashPipe implements PipeTransform {

  transform(value: any): any {
    if (typeof value === 'undefined' || value === null) {
      return '-';
    }
    return value;
  }

}
