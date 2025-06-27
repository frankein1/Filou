// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { DocumentDto } from 'src/app/shared/models/document-dto';

@Component({
  selector: 'app-modal-select-add-upload',
  templateUrl: './modal-select-add-upload.component.html',
  styleUrls: ['./modal-select-add-upload.component.scss']
})
export class ModalSelectAddUploadComponent {

  albumAllSouvenirs: DocumentDto;
  
  constructor(private activeModal: NgbActiveModal) {
  }
  
  openAddSouvenirPopup() {
    this.activeModal.close('add');
  }

  openUploadSouvenirPopup() {
    this.activeModal.close('upload');
  }

  close() {
    this.activeModal.dismiss();
  }
}

