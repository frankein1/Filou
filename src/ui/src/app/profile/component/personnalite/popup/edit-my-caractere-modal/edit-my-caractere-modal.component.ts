// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, Input, OnInit} from '@angular/core';
import {FormBuilder, FormGroup} from "@angular/forms";
import {NgbActiveModal} from "@ng-bootstrap/ng-bootstrap";
import {ToastService} from "../../../../../shared/services/toast.service";
import {PortraitService} from "../../../../service/portrait.service";
import {ChildService} from "../../../../../child/service/child.service";
import {DatePipe} from "@angular/common";

@Component({
  selector: 'app-edit-my-caractere-modal',
  templateUrl: './edit-my-caractere-modal.component.html',
  styleUrl: './edit-my-caractere-modal.component.scss',
  providers: [DatePipe]
})
export class EditMyCaractereModalComponent implements OnInit{
  @Input() myCaratere: any;
  myCaratereForm: FormGroup;
  constructor(public activeModal: NgbActiveModal,private fb: FormBuilder,private toastService: ToastService
      ,private portraitService: PortraitService, private chilService : ChildService, private  datePipe : DatePipe) {
    this.myCaratereForm = this.fb.group({
      traitsDeCaractere: [''],
      communicationAvecLesAutres: [''],
      relationAvecLesAutres: [''],
    });
  }

  ngOnInit(): void {
    if (this.myCaratere) {
      this.myCaratereForm.patchValue({
        traitsDeCaractere: this.myCaratere.traitsDeCaractere,
        communicationAvecLesAutres: this.myCaratere.communicationAvecLesAutres,
        relationAvecLesAutres: this.myCaratere.relationAvecLesAutres,
      });
    }
  }
  cancel() {
    this.myCaratereForm.reset(this.myCaratere);
    this.activeModal.dismiss('cancel');
  }
  onUpdateSuccess() {
    this.toastService.show(`Données modifiées avec succès`, { classname: 'bg-success text-white', delay: 3000 });
  }
  onUpdateError() {
    this.toastService.show(`Erreur lors de la mise à jour des données.`, { classname: 'bg-danger text-white', delay: 3000 });
  }

  saveChanges() {
    this.myCaratereForm.markAllAsTouched();
    if (!this.myCaratereForm.valid ){
      this.toastService.show('Veuillez corriger les erreurs dans le formulaire avant de continuer.', { classname: 'bg-danger text-light', delay: 5000 });
      return;
    }
    const currentDate = this.datePipe.transform(new Date(), 'dd/MM/yyyy');
    const payload = {
      ...this.myCaratereForm.value,
      lastEdit: currentDate
    };
    this.portraitService.putMyCaractere(payload).subscribe({
      next: response => {
        this.activeModal.close(this.myCaratereForm.value);
        this.onUpdateSuccess()
      },
      error: error => {
        console.error('Erreur lors de la sauvegarde des données :', error);
        this.activeModal.dismiss(error);
        this.onUpdateError()
      }
    });
  }
}
