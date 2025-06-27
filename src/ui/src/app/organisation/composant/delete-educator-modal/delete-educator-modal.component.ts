// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, Input } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-delete-educator-modal',
  templateUrl: './delete-educator-modal.component.html',
  styleUrl: './delete-educator-modal.component.scss'
})
export class DeleteEducatorModalComponent {

  message: string;
  @Input() warning: string;
  @Input() proType: string;
  @Input() children: string;

  childrenSelected: string[] = [];

  constructor(private activeModal: NgbActiveModal) {
  }

  ngOnInit() {
    this.constructNames(this.children);
  }

  constructNames(children: string) {
    this.childrenSelected =
      children != '-' ? children.split(',')
        : [];
  }

  delete() {
    this.activeModal.close();
  }

  close() {
    this.activeModal.dismiss();
  }

}
