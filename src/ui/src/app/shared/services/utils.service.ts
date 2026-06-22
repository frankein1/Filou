// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from '@angular/core';
import {EnvService} from './env.service';
import { NgxSpinnerService } from 'ngx-spinner';
import { NgbDateStruct } from '@ng-bootstrap/ng-bootstrap';
import moment from 'moment';

@Injectable({
  providedIn: 'root'
})
export class UtilsService {

  constructor(private envService: EnvService, private spinner: NgxSpinnerService) {
  }

  hideSpinner() {
    this.spinner.hide("spinner");
  }

  showSpinner() {
    this.spinner.show('spinner', {
      fullScreen: true,
      type: 'ball-spin-clockwise',
      size: 'medium',
      bdColor: 'rgba(255,255,255, 0.7)',
      color: 'rgb(39, 39, 185)'
    });
  }

  static dateToNgbDateStruct(date: Date): NgbDateStruct {
    if (!date) {
      return null;
    }
    return {
      year: date.getFullYear(),
      month: date.getMonth() + 1,
      day: date.getDate()
    };
  }

  static toDate(dateStruct: NgbDateStruct): Date {
    return dateStruct ? new Date(Date.UTC(dateStruct.year, dateStruct.month - 1, dateStruct.day)) : null;
  }

  static isDateEquals(endDate: Date, startDate: Date) : boolean{
    return moment(startDate).isSame(moment(endDate));  
  }

  static truncateDate(date: Date): Date {
    if (!date) {
      return null;
    }
    return new Date(date.getFullYear(), date.getMonth(), date.getDate());
  }

  static isDateAfter(startDate: Date, endDate: Date) : boolean{
    return moment(startDate).isAfter(moment(endDate));
  }

  static formatDate(date: Date, format : string): string {
    return moment(date).format(format);
  }

  static isDateSameDay(endDate: Date, startDate: Date): boolean {
    return moment(this.truncateDate(startDate)).isSame(moment(this.truncateDate(endDate)));
  }

  static removeFileExtension(filename) {
    return filename.substring(0, filename.lastIndexOf('.')) || filename;
  }

  static getFileExtension(filename : string) {
    return (filename.substring(filename.lastIndexOf('.') + 1, filename.length) || "").toLowerCase();
  }

  static isEmptyString(str: string): boolean {
    return (!str || str === '');
  }

  get fichePratiques() {
    if (this.envService.fichesPratiques) {
      return this.envService.fichesPratiques;
    }
  }

}
