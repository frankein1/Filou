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
  selector: 'app-edit-meal-modal',
  templateUrl: './edit-meal-modal.component.html',
  styleUrl: './edit-meal-modal.component.scss'
})
export class EditMealModalComponent {

  @Input() meal: Meal;
  mealForm: FormGroup;
  selectedDiet: String = '';

  sleepData: Sleep = { morningRitual: '', bedTimeRitual: '', lastEdit: '' };
  hygieneData: Hygiene = { enuresis: '', encopresis: '', bodyCare: '', other: '', lastEdit: '' };
  mealData: Meal = {  breakfast: '', lunch: '', dinner: '', snack: '', diet: '', lastEdit: '' };
  habits: Habits = { childId: 0, sleep: this.sleepData, hygiene: this.hygieneData, meal: this.mealData };

  dietOptions: string[] = [
    'Aucun',
    'sans viande',
    'sans porc',
    'médical'
  ];
  isDietOpen: boolean = false;

  constructor(private fb: FormBuilder,
    private toastService: ToastService,
    private habitsServices: HabitsService,
    public activeModal: NgbActiveModal,
    private datePipe: DatePipe) {


    this.mealForm = this.fb.group({
      diet: [''],
      breakfast: ['', Validators.maxLength(100)],
      lunch: ['', Validators.maxLength(100)],
      dinner: ['', Validators.maxLength(100)],
      snack: ['', Validators.maxLength(100)]
    });

  }

  ngOnInit() {
    
    if (this.meal) {
      this.mealData = this.meal;
      this.mealForm.patchValue(this.mealData);
      this.selectedDiet = this.mealForm.controls.diet.value
    }
  }

  canSave(): boolean {
    return this.mealForm.valid;
  }

  onUpdateSuccess() {
    this.toastService.show("Success", { classname: 'bg-success text-white', delay: 3000 });
  }
  onUpdateError() {
    this.toastService.show("Error", { classname: 'bg-danger text-white', delay: 3000 });
  }

  onDietChange(diet: string){
    this.isDietOpen = true;
    this.selectedDiet = diet;
    this.mealForm.markAsDirty();
  }

  cancel() {
    this.activeModal.dismiss('cancel');
  }

  saveChanges() {

    const childId = sessionStorage.getItem('childId');

    this.mealData.breakfast = this.mealForm.value.breakfast;
    this.mealData.lunch = this.mealForm.value.lunch;
    this.mealData.snack = this.mealForm.value.snack;
    this.mealData.dinner = this.mealForm.value.dinner;
    this.meal.lastEdit = this.datePipe.transform(new Date(), 'dd/MM/yyyy');
    this.mealData.diet = this.selectedDiet;

    this.habits.childId = Number(childId);
    this.habits.sleep = this.sleepData;
    this.habits.hygiene = this.hygieneData;
    this.habits.meal = this.mealData

    if(this.canSave()){
      this.habitsServices.putMeal(this.habits).subscribe(
        meal => {
          this.activeModal.close(meal);
          this.onUpdateSuccess();
        },
        error => {
          this.activeModal.dismiss(error);
          this.onUpdateError();
        }
      );
    }
  }

}
