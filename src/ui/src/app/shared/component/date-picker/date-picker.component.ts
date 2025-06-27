// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, EventEmitter, HostListener, Input, OnInit, Output, ViewChild, forwardRef, input } from '@angular/core';
import { NG_VALUE_ACCESSOR } from '@angular/forms';
import { NgbDate, NgbDateStruct, NgbDatepickerConfig, NgbDatepickerI18n, NgbInputDatepicker } from '@ng-bootstrap/ng-bootstrap';
import { CustomDatepickerI18n, I18n } from '../date-picker-range/date-time-picker-i18n';
import { DateUtils } from '../../utils/date-utils';

@Component({
  selector: 'app-date-picker',
  templateUrl: './date-picker.component.html',
  styleUrls: ['./date-picker.component.scss'],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => DatePickerComponent),
      multi: true
    },
    I18n,
    { provide: NgbDatepickerI18n, useClass: CustomDatepickerI18n }]
})
export class DatePickerComponent implements OnInit {
  @ViewChild(NgbInputDatepicker, { static: true }) dp: NgbInputDatepicker;

  @Input() dateSelected: NgbDateStruct | null;
  @Input() disabled = false;
  @Input() placeholder = 'jj/mm/aaaa';
  @Input() readonly = true;
  minDate =  new NgbDate(new Date().getFullYear() - 10, 2, 1);
  maxDate = new NgbDate(new Date().getFullYear(), 12, 31);

  @Output() dateSelection = new EventEmitter();

  hoveredDate: Date;
  isOpen = false;
  uniqueId: string;
  canOpen = true;

  constructor(private config: NgbDatepickerConfig) {
    this.uniqueId = 'datePicker_' + this.generateUniqueId();
  }

  ngOnInit() {
    this.config.displayMonths = 2;
    this.config.startDate = this.config.minDate;
  }

  private generateUniqueId(): string {
    return 'unique_' + Date.now() + '_' + Math.random();
  }

  private emit() {
    this.dateSelection.emit(this.dateSelected);
  }

  close() {
    this.canOpen = false;
    this.dp.close();
  }
  
  open(){
    if (this.canOpen && !this.dp.isOpen()) {
      this.dateSelected = null;
      this.dp.open();
    } else {
      this.canOpen = true;
    }
  }

  openReadOnly(){
    if (this.readonly) {
      this.open();
    }
  }
  
  onDateEdit(value: NgbDateStruct | string) {
    if (DateUtils.isNgbDateStruct(value)) {
      this.dateSelected = value;
      this.dp.navigateTo(this.dateSelected);
    }
    this.emit();
  }

  onDateSelection(date: NgbDateStruct) {
    this.dateSelected = date;
    this.emit();
    this.close()
  }

}
