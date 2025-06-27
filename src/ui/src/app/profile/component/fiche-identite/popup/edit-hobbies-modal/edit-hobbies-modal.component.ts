// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, Input, OnInit} from '@angular/core';
import {FormArray, FormBuilder, FormGroup, Validators} from "@angular/forms";
import {NgbActiveModal} from "@ng-bootstrap/ng-bootstrap";
import {ToastService} from "../../../../../shared/services/toast.service";
import {HobbieService} from "../../../../service/hobbie.service";

@Component({
  selector: 'app-edit-hobbies-modal',
  templateUrl: './edit-hobbies-modal.component.html',
  styleUrl: './edit-hobbies-modal.component.scss'
})
export class EditHobbiesModalComponent implements OnInit {
  @Input() hobbies: any;
  hobbiesForm: FormGroup;
  selectedHobbyIndex: number = 0;

  constructor(public activeModal: NgbActiveModal, private fb: FormBuilder, private hobbiesService: HobbieService,
              private toastService: ToastService) {
    this.hobbiesForm = this.fb.group({
      listOfHobbies: this.fb.array([])
    });
  }

  ngOnInit() {
    this.hobbies.forEach((hobby) => this.addHobbyToForm(hobby));
  }

  addHobbyToForm(hobby: any) {
    const hobbyGroup = this.fb.group({
      hobby: [hobby.hobby || '', Validators.required],
      frequency: this.fb.array(hobby.frequency || []),
      manager: this.fb.group({
        name: [hobby.manager?.name || '', Validators.maxLength(99)],
        phone: [hobby.manager?.phone || '', Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)],
        email: [hobby.manager?.email || '', [Validators.email]],
      }),
    });
    this.hobbiesArray.push(hobbyGroup);
  }


  selectHobby(index: number) {
    this.selectedHobbyIndex = index;
  }

  get hobbiesArray(): FormArray {
    return this.hobbiesForm.get('listOfHobbies') as FormArray;
  }

  onHobbyUpdated(updatedHobby: any, index: number) {
    const hobbyControl = this.hobbiesArray.at(index);
    if (hobbyControl) {
      const { frequency, ...otherFields } = updatedHobby;
      hobbyControl.patchValue(otherFields);

      if (frequency && Array.isArray(frequency)) {
        const frequencyArray = hobbyControl.get('frequency') as FormArray;
        if (frequencyArray) {
          frequencyArray.clear();
          frequency.forEach(freq => frequencyArray.push(this.fb.control(freq)));
        }
      }
    }
  }

  removeHobby(index: number): void {
    this.hobbiesArray.removeAt(index);
    this.hobbies.splice(index, 1);
    if (index === this.selectedHobbyIndex && this.hobbiesArray.length > 0) {
      this.selectedHobbyIndex = Math.max(0, index - 1);
    } else if (this.hobbiesArray.length === 0) {
      this.selectedHobbyIndex = -1;
    } else if (index < this.selectedHobbyIndex) {
      this.selectedHobbyIndex -= 1;
    }
  }

  addHobby() {
    const newHobby = this.fb.group({
      hobby: ['', [Validators.required, Validators.maxLength(99)]],
      frequency: this.fb.array([]),
      manager: this.fb.group({
        name: ['', [Validators.maxLength(99)]],
        phone: ['', [Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
        email: ['', [Validators.email]],
      }),
    });
    this.hobbiesArray.push(newHobby);
    this.selectedHobbyIndex = this.hobbiesArray.length - 1;
  }

  isHobbyValid(): boolean {
    if (this.selectedHobbyIndex >= 0) {
      const hobbyForm = this.hobbiesForm.get('listOfHobbies').value[this.selectedHobbyIndex];
      if (hobbyForm && hobbyForm.hobby) {
        return true;
      }
    }
    if (this.selectedHobbyIndex === -1) {
      return true;
    }
    return false;
  }


  saveChanges() {
    if (!this.hobbiesForm.valid || !this.isHobbyValid()) {
      this.toastService.show('Veuillez corriger les erreurs dans le formulaire avant de continuer.', {
        classname: 'bg-danger text-light',
        delay: 5000
      });
      return;
    }
    const updatedHobbies = this.hobbiesForm.get('listOfHobbies').value.map(hobby => {
      const manager = hobby.manager;
      if (manager && Object.values(manager).every(value => value === null || value === '')) {
        return {
          ...hobby,
          manager: null,
        };
      }
      return hobby;
    });
    const childId = localStorage.getItem('childId');
    this.hobbiesService.putHobbies(Number(childId), updatedHobbies).subscribe({
      next: () => {
        this.onUpdateSuccess();
        this.activeModal.close(updatedHobbies);
      }, error: error => {
        console.error('Erreur lors de la sauvegarde des données :', error);
        this.activeModal.dismiss(error);
        this.onUpdateError()
      }
    });

  }


  cancel() {
    this.hobbiesForm.reset(this.hobbies);
    this.activeModal.dismiss('cancel');
  }

  onUpdateSuccess() {
    this.toastService.show(`Données modifiées avec succès`, {classname: 'bg-success text-white', delay: 3000});
  }

  onUpdateError() {
    this.toastService.show(`Erreur lors de la mise à jour des données.`, {
      classname: 'bg-danger text-white',
      delay: 3000
    });
  }

}
