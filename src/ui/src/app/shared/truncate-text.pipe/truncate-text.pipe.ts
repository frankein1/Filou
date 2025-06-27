// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
    name: 'truncateText'
})
export class TruncateTextPipe implements PipeTransform {
    transform(value: string, maxLength: number): string {
        if (!value) return '';
        return value.length > maxLength ? value.substring(0, maxLength) + '...' : value;
    }
}
