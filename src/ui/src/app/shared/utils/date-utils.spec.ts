// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { DateUtils } from './date-utils';

describe('DateUtils', () => {

  it('formatDate', () => {
    const date = new Date(2019, 0, 16, 11, 10, 53, 14);
    expect(DateUtils.formatDate(date, 'dd-MM-yyyy hh:mm:ss.SSS')).toEqual('16-01-2019 11:10:53.014');
  });

  it('formatDateLong', () => {
    const date = new Date(2019, 0, 16, 11, 10, 53);
    expect(DateUtils.formatDateLong(date)).toEqual('16/01/2019 11:10:53');
  });

  it('formatDateShort', () => {
    const date = new Date(2019, 0, 16, 11, 10, 53);
    expect(DateUtils.formatDateShort(date)).toEqual('16/01/2019');
  });
});
