// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export type SortDirection = 'asc' | 'desc' | '';

export const rotate: Record<SortDirection, SortDirection> = {
  asc: 'desc',
  desc: 'asc',
  '': 'asc'
};

export interface SortEvent {
  column: string;
  direction: SortDirection;
}

export class SortUtils {
    
  static sortBy<T>(
    data: T[],
    column: string,
    direction: SortDirection
  ): T[] {
    if (direction === '' || column === '') {
      return data;
    }

    return [...data].sort((a, b) => {
      const res = SortUtils.compare(a[column], b[column]);
      return direction === 'asc' ? res : -res;
    });
  }

  private static compare(v1: any, v2: any): number {
    return v1 < v2 ? -1 : v1 > v2 ? 1 : 0;
  }
}
