// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, Input } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { ProfessionalStructureDto } from 'src/app/admin/service/professional-structure-dto';

@Component({
  selector: 'app-modal-delete-professional',
  templateUrl: './modal-delete-professional.component.html',
  styleUrl: './modal-delete-professional.component.scss'
})
export class DeleteProfessionalModalComponent {

  @Input() professional: ProfessionalStructureDto;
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

  get proName(){
    return this.professional?.professionalFirstName + " " + this.professional?.professionalLastName;
  }

}
