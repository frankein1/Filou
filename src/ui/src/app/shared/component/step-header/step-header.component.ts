// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {NgForOf} from "@angular/common";

@Component({
  selector: 'app-step-header',
  standalone: true,
  imports: [
    NgForOf
  ],
  templateUrl: './step-header.component.html',
  styleUrl: './step-header.component.scss'
})
export class StepHeaderComponent implements OnInit {
  @Input() steps: string[];
  @Input() stepByDefault: number = 0;

  @Output() currentStep: EventEmitter<number> = new EventEmitter<number>();

  protected currentLocalStep: number = 0;

  ngOnInit() {
    this.currentLocalStep = this.stepByDefault;
  }


  onStepChange(step) {
    this.currentLocalStep = step;
    this.currentStep.emit(step);
  }
}
