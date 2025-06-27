// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, EventEmitter, HostListener, Input, OnInit, Output, ViewChild, forwardRef } from '@angular/core';
import { NG_VALUE_ACCESSOR } from '@angular/forms';
import { NgbDate, NgbDateStruct, NgbDatepickerConfig, NgbDatepickerI18n, NgbInputDatepicker } from '@ng-bootstrap/ng-bootstrap';
import moment from 'moment';
import { CustomDatepickerI18n, I18n } from './date-time-picker-i18n';
import { DateRange } from '../../models/date-range-dto';

@Component({
  selector: 'app-date-picker-range',
  templateUrl: './date-picker-range.component.html',
  styleUrls: ['./date-picker-range.component.scss'],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => DatePickerRangeComponent),
      multi: true
    },
    I18n,
    { provide: NgbDatepickerI18n, useClass: CustomDatepickerI18n }]
})
export class DatePickerRangeComponent implements OnInit {
  @ViewChild(NgbInputDatepicker, { static: true }) dp: NgbInputDatepicker;

  @Input() small: boolean = false;
  @Input() startDate: Date;
  @Input() endDate: Date;
  @Input() minDate: Date;
  @Input() maxDate: Date;
  @Input() placeholder = 'jj/mm/aaaa - jj/mm/aaaa';

  @Output() dateRangeSelection = new EventEmitter<DateRange>();

  hoveredDate: Date;
  isOpen = false;
  uniqueId: string;
  canOpen = true;

  constructor(private config: NgbDatepickerConfig) {
    this.uniqueId = 'dateRangePicker_' + this.generateUniqueId();
  }

  ngOnInit() {
    this.config.displayMonths = 2;
    this.config.maxDate = DatePickerRangeComponent.getNgbDate(this.maxDate);
    this.config.minDate = DatePickerRangeComponent.getNgbDate(this.minDate);
    this.config.startDate = this.config.minDate;
  }

  private generateUniqueId(): string {
    return 'unique_' + Date.now() + '_' + Math.random();
  }

  private emit() {
    const dateRange : DateRange = {
      startDate: this.startDate,
      endDate: this.endDate,
    };
    this.dateRangeSelection.emit(dateRange);
  }

  close() {
    this.canOpen = false;
    this.dp.close();
  }
  
  open(){
    if (this.canOpen && !this.dp.isOpen()) {
      this.dp.open();
    } else {
      this.canOpen = true;
    }
  }

  @HostListener('document:click', ['$event.target']) onClick(element) {
    const host = document.getElementById(this.uniqueId);
    if (this.dp && this.isOpen && !DatePickerRangeComponent.isDescendant(host, element)) {
      this.emit();
    }
  }

  private static getNgbDate(date: Date) {
    if (!date) {
      return undefined;
    }
    return new NgbDate(date.getFullYear(), date.getMonth() + 1, date.getDate());
  }

  private static isDescendant(parent: any, child: any) {
    let node = child;
    while (node !== null) {
      if (node === parent) {
        return true;
      } else {
        node = node.parentNode;
      }
    }
    return false;
  }

  get formattedDateRange(): string {
    if (!this.startDate) {
      return this.placeholder;
    }
    const fromFormatted = moment(this.startDate).format('DD/MM/YYYY');

    return this.endDate
      ? `${fromFormatted}`
      + `  -  `
      + `${moment(this.endDate).format('DD/MM/YYYY')}`
      : `${fromFormatted}`;
  }

  onDateSelection(date: NgbDateStruct) {
    if (!this.startDate) {
      this.startDate = this.toDate(date);
    } else if (!this.endDate && this.toMoment(date).isAfter(this.startDate)) {
      this.endDate = this.toDate(date);
    } else {
      this.startDate = this.toDate(date);
      this.endDate = null;
    }
    if (!this.isOpen || (this.startDate && this.endDate)) {
      this.emit();
    }
  }

  toDate(dateStruct: NgbDateStruct): Date {
    return dateStruct ? new Date(dateStruct.year, dateStruct.month - 1, dateStruct.day) : null;
  }

  toMoment(dateStruct: NgbDateStruct): moment.Moment {
    return moment(this.toDate(dateStruct));
  }

  isHovered = (date: NgbDateStruct) => {
    return this.startDate && !this.endDate && this.hoveredDate
    && this.toMoment(date).isAfter(this.startDate) && this.toMoment(date).isBefore(this.hoveredDate);
  }

  isInside = (date: NgbDateStruct) => {
    if (this.startDate && this.endDate) {
      return this.toMoment(date).isAfter(moment(this.startDate).startOf('day'))
      && this.toMoment(date).isBefore(moment(this.endDate).startOf('day'))
    }
    return false;
  }

  isFrom = (date: NgbDateStruct) => {
    return this.startDate && this.toMoment(date).isSame(this.startDate, 'd');
  }

  isTo = (date: NgbDateStruct) => {
    return this.endDate && this.toMoment(date).isSame(this.endDate, 'd');
  }

  get isDateRangeValid(): boolean {
    return !!this.startDate;
  }

}
