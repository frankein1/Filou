// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, Input} from '@angular/core';
import {NgbActiveModal} from "@ng-bootstrap/ng-bootstrap";
import {NgIf} from "@angular/common";

@Component({
  selector: 'app-percentage-tuto',
  standalone: true,
  imports: [
    NgIf
  ],
  templateUrl: './percentage-tuto.component.html',
  styleUrl: './percentage-tuto.component.scss'
})
export class PercentageTutoComponent {
  @Input() body: string = '';

  constructor(
      private currentModal: NgbActiveModal
  ) {
  }

  close() {
    this.currentModal.close();
  }
}
