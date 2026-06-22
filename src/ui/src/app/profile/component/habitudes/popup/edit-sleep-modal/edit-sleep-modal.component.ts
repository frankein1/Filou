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
  selector: 'app-edit-sleep-modal',
  templateUrl: './edit-sleep-modal.component.html',
  styleUrl: './edit-sleep-modal.component.scss'
})
export class EditSleepModalComponent {

  @Input() sleep: Sleep;
  sleepForm: FormGroup
  sleepData: Sleep = { morningRitual: '', bedTimeRitual: '', lastEdit: '' };
  hygieneData: Hygiene = { enuresis: '', encopresis: '', bodyCare: '', other: '', lastEdit: '' };
  mealData: Meal = {  breakfast: '', lunch: '', dinner: '', snack: '', diet: '', lastEdit: '' };
  habits: Habits = { childId: 0, sleep: this.sleepData, hygiene: this.hygieneData, meal: this.mealData };

  constructor(private fb: FormBuilder,
    private toastService: ToastService,
    private habitsService: HabitsService,
    public activeModal: NgbActiveModal,
    private datePipe: DatePipe) {

    this.sleepForm = this.fb.group({
      morningRitual: ['', Validators.maxLength(100)],
      bedTimeRitual: ['', Validators.maxLength(100)]
    });

  }

  ngOnInit() {

    if (this.sleep) {
      this.sleepData = this.sleep;
      this.sleepForm.patchValue(this.sleepData);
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

    this.sleepData.morningRitual = this.sleepForm.value.morningRitual;
    this.sleepData.bedTimeRitual = this.sleepForm.value.bedTimeRitual;
    this.sleepData.lastEdit = this.datePipe.transform(new Date(), 'dd/MM/yyyy');

    this.habits.childId = Number(childId);
    this.habits.sleep = this.sleepData;
    this.habits.hygiene = this.hygieneData;
    this.habits.meal = this.mealData

    this.habitsService.putSleep(this.habits).subscribe(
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
