// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, EventEmitter, Input, Output } from '@angular/core';
import { NgbTimeStruct } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-timepicker',
  templateUrl: './time-picker.component.html'
})
export class TimePickerComponent {
  
  @Input() time: NgbTimeStruct = { hour: 12, minute: 0, second: 0 };

  @Input() id : string;
  @Output() onTimeChange = new EventEmitter<NgbTimeStruct>();

  onTimeSelection(time: NgbTimeStruct){
    this.onTimeChange.emit(time);
  }

  formattedTime(): string {
    const hours = this.time.hour < 10 ? '0' + this.time.hour : this.time.hour;
    const minutes = this.time.minute < 10 ? '0' + this.time.minute : this.time.minute;
    return `${hours}:${minutes}`;
  }
}
