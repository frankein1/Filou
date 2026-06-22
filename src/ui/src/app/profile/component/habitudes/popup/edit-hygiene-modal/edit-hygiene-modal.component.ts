// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { DatePipe } from '@angular/common';
import { Component, Input } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { Habits } from 'src/app/profile/dto/habits.interface';
import { Hygiene } from 'src/app/profile/dto/hygiene.interface';
import { Meal } from 'src/app/profile/dto/meal.interface';
import { Sleep } from 'src/app/profile/dto/sleep.interface';
import { HabitsService } from 'src/app/profile/service/habits.service';
import { ToastService } from 'src/app/shared/services/toast.service';

@Component({
  selector: 'app-edit-hygiene-modal',
  templateUrl: './edit-hygiene-modal.component.html',
  styleUrl: './edit-hygiene-modal.component.scss'
})
export class EditHygieneModalComponent {

  @Input() hygiene: Hygiene;
  hygieneForm: FormGroup
  sleepData: Sleep = { morningRitual: '', bedTimeRitual: '', lastEdit: '' };
  hygieneData: Hygiene = { enuresis: '', encopresis: '', bodyCare: '', other: '', lastEdit: '' };
  mealData: Meal = { breakfast: '', lunch: '', dinner: '', snack: '', diet: '', lastEdit: '' };
  habits: Habits = { childId: 0, sleep: this.sleepData, hygiene: this.hygieneData, meal: this.mealData };

  constructor(private fb: FormBuilder,
    private toastService: ToastService,
    private habitsService: HabitsService,
    public activeModal: NgbActiveModal,
    private datePipe: DatePipe) {

    this.hygieneForm = this.fb.group({
      enuresis: ['', Validators.maxLength(100)],
      encopresis: ['', Validators.maxLength(100)],
      bodyCare: ['', Validators.maxLength(100)],
      other: ['', Validators.maxLength(100)]
    });
  }

  ngOnInit() {

    if (this.hygiene) {
      this.hygieneData = this.hygiene;
      this.hygieneForm.patchValue(this.hygieneData);
    }
  }

  onUpdateSuccess() {
    this.toastService.show("Success", { classname: 'bg-success text-white', delay: 3000 });
  }
  onUpdateError() {
    this.toastService.show("Error", { classname: 'bg-danger text-white', delay: 3000 });
  }

  cancel() {
    this.activeModal.dismiss('cancel');
  }

  saveChanges() {

    const childId = sessionStorage.getItem('childId');

    this.hygieneData.enuresis = this.hygieneForm.value.enuresis;
    this.hygieneData.encopresis = this.hygieneForm.value.encopresis;
    this.hygieneData.bodyCare = this.hygieneForm.value.bodyCare;
    this.hygieneData.other = this.hygieneForm.value.other;
    this.hygieneData.lastEdit = this.datePipe.transform(new Date(), 'dd/MM/yyyy');

    this.habits.childId = Number(childId);
    this.habits.sleep = this.sleepData;
    this.habits.hygiene = this.hygieneData;
    this.habits.meal = this.mealData

    this.habitsService.putHygiene(this.habits).subscribe(
      response => {
        this.activeModal.close(response);
        this.onUpdateSuccess();
      },
      error => {
        this.activeModal.dismiss(error);
        this.onUpdateError();
      }
    );
  }

}
