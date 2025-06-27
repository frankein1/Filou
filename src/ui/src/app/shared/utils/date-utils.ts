// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { formatDate } from '@angular/common';
import { NgbDateStruct } from '@ng-bootstrap/ng-bootstrap';
import moment from 'moment';
import 'moment/locale/fr';

const DEFAULT_DATE_FORMAT_SHORT = 'dd/MM/yyyy';
const DEFAULT_DATE_FORMAT_LONG = 'dd/MM/yyyy HH:mm:ss';
const DEFAULT_DATE_FORMAT_PRESENTATION = 'dd/MM/yyyy à HH:mm';
const LOCALE = 'en-US';


export abstract class DateUtils {
  static formatDate(date: Date, format: string): any {
    return formatDate(date, format, LOCALE);
  }

  public static formatDateLong(date: Date): string {
    return formatDate(date, DEFAULT_DATE_FORMAT_LONG, LOCALE);
  }

  public static formatDateShort(date: Date): string {
    return formatDate(date, DEFAULT_DATE_FORMAT_SHORT, LOCALE);
  }

  public static getMonthLabels(): string[] {
    moment.locale('fr');
    return moment.months().map(label => label[0].toUpperCase() + label.slice(1));
  }

  public static getCurrentMonthLabel(): string {
    moment.locale('fr');
    const month = moment().format('MMMM');
    return month.charAt(0).toUpperCase() + month.slice(1);
  }

  public static isNgbDateStruct(value: any): value is NgbDateStruct {
    return value && typeof value === 'object' && 'day' in value && 'month' in value && 'year' in value;
  }

  public static toDate(dateStruct: NgbDateStruct): Date {
    return dateStruct ? new Date(Date.UTC(dateStruct.year, dateStruct.month - 1, dateStruct.day)) : null;
  }
  
  static compare(d1: Date, d2: Date) {
    d1 = new Date(d1);
    d2 = new Date(d2);
    if (d1.getTime() === d2.getTime()) {
      return 0;
    }
    if (d1 > d2) {
      return 1;
    }
    return -1;
  }


  public static dateHeureFormatted(date: Date): string {
    return this.formatDate(date, DEFAULT_DATE_FORMAT_PRESENTATION);
  }
}
