// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit } from '@angular/core';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { ValidationCguModalComponent } from './modale/validation-cgu-modal/validation-cgu-modal.component';

@Component({
  selector: 'app-validation-cgu',
  templateUrl: './validation-cgu.component.html',
  styleUrl: './validation-cgu.component.scss'
})
export class ValidationCguComponent implements OnInit {

  constructor(private modalService: NgbModal) { }

  ngOnInit() {
    this.openCguModal();
  }

  openCguModal() {
    this.modalService.open(ValidationCguModalComponent, { size: 'lg', centered: true, backdrop: 'static' });
  }

}
