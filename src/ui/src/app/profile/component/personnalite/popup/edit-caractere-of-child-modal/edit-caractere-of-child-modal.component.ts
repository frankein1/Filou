// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, Input, OnInit} from '@angular/core';
import {NgbActiveModal} from "@ng-bootstrap/ng-bootstrap";
import {FormBuilder, FormGroup} from "@angular/forms";
import {ToastService} from "../../../../../shared/services/toast.service";
import {PortraitService} from "../../../../service/portrait.service";
import {DatePipe} from "@angular/common";

@Component({
  selector: 'app-edit-caractere-of-child-modal',
  templateUrl: './edit-caractere-of-child-modal.component.html',
  styleUrl: './edit-caractere-of-child-modal.component.scss',
  providers: [DatePipe]

})
export class EditCaractereOfChildModalComponent implements OnInit{
  @Input() caratereChild: any;
  caratereChildForm: FormGroup;
  constructor(public activeModal: NgbActiveModal,private fb: FormBuilder,private toastService: ToastService
  ,private portraitService: PortraitService, private  datePipe : DatePipe) {
    this.caratereChildForm = this.fb.group({
      peurs: [''],
      situationsProblematique: [''],
      situationsApaisantes: [''],
      comportementAvecLesAutres: [''],
      communicationAvecLesAutres: [''],
    });
  }

  ngOnInit(): void {
    if (this.caratereChild) {
      this.caratereChildForm.patchValue({
        peurs: this.caratereChild.peurs,
        situationsProblematique: this.caratereChild.situationsProblematique,
        situationsApaisantes: this.caratereChild.situationsApaisantes,
        comportementAvecLesAutres: this.caratereChild.comportementAvecLesAutres,
        communicationAvecLesAutres: this.caratereChild.communicationAvecLesAutres,
      });
    }
  }
  cancel() {
    this.caratereChildForm.reset(this.caratereChild);
    this.activeModal.dismiss('cancel');
  }
  onUpdateSuccess() {
    this.toastService.show(`Données modifiées avec succès`, { classname: 'bg-success text-white', delay: 3000 });
  }
  onUpdateError() {
    this.toastService.show(`Erreur lors de la mise à jour des données.`, { classname: 'bg-danger text-white', delay: 3000 });
  }

  saveChanges() {
    this.caratereChildForm.markAllAsTouched();
    if (!this.caratereChildForm.valid ){
      this.toastService.show('Veuillez corriger les erreurs dans le formulaire avant de continuer.', { classname: 'bg-danger text-light', delay: 5000 });
      return;
    }
    const currentDate = this.datePipe.transform(new Date(), 'dd/MM/yyyy');
    const payload = {
      ...this.caratereChildForm.value,
      lastEdit: currentDate
    };
    this.portraitService.putCaractereOfChild(payload).subscribe({
      next: response => {
        this.activeModal.close(this.caratereChildForm.value);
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
