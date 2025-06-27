// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, Input } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-modal-delete-confirmation',
  templateUrl: './modal-delete-confirmation.component.html',
  styleUrls: ['./modal-delete-confirmation.component.scss']
})
export class ModalDeleteConfirmation {

  message: string;

  constructor(private activeModal: NgbActiveModal) {
  }

  delete() {
    this.activeModal.close();
  }

  close() {
    this.activeModal.dismiss();
  }
}

