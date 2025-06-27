// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit } from '@angular/core';
import { NgbActiveModal } from "@ng-bootstrap/ng-bootstrap";
import { FormBuilder, FormGroup, Validators } from "@angular/forms";
import { ToastService } from 'src/app/shared/services/toast.service';
import { EventDto } from 'src/app/shared/models/event-dto';
import { EventService } from 'src/app/profile/service/event.service';
import { EventCategory } from 'src/app/profile/dto/event-category';
import { formatDate } from '@angular/common';
import {translate} from "@angular/localize/tools";
import {TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'app-life-path-modal',
  templateUrl: './life-path-modal.component.html',
  styleUrl: './life-path-modal.component.scss'
})
export class LifePathModalComponent implements OnInit {

  eventForm: FormGroup;
  categories: EventCategory[];
  categoriesFiltered : EventCategory[];
  today = new Date();
  isCategorieOpen: boolean = false;

  constructor(public activeModal: NgbActiveModal,
    private fb: FormBuilder,
    private eventService: EventService,
    private toastService: ToastService,
    private translateService: TranslateService,) {

    this.eventForm = this.fb.group({
      name: [null, [Validators.required, Validators.maxLength(50)]],
      url: [null, [Validators.maxLength(255)]],
      place: [null, [Validators.maxLength(255)]],
      startDate: [null, [Validators.required]],
      endDate: [null, []],
      comment: [null, [Validators.maxLength(1000)]],
      categoryId: ['', [Validators.required]],
      mandatory: ["false", [Validators.required]],
      eventType: ["Evènement", []],
    });

    this.eventForm.markAllAsTouched();
  }

  ngOnInit() {
    this.eventService.getCategories().subscribe({
      next: (categories) => {
        this.categories = categories;
        this.filterCategories();
      }
    });
  }

  filterCategories() {
    this.categoriesFiltered = this.categories?.filter(c => c.type === this.eventForm.value.eventType);
  }

  onUpdateSuccess(message: string) {
    this.toastService.show(message, { classname: 'bg-success text-white', delay: 3000 });
  }
  onUpdateError(message: string) {
    this.toastService.show(message, { classname: 'bg-danger text-white', delay: 3000 });
  }

  cancel() {
    this.activeModal.dismiss('cancel');
  }

  get categoriesEvent() {
    return 
  }
  
  onChangeType(){
    this.filterCategories();
    this.eventForm.get('categoryId').setValue('');
    this.eventForm.get('categoryId').markAsUntouched();
    this.eventForm.get('categoryId').markAllAsTouched();
  }

  get isTypeProcedure(){
    return this.eventForm.value.eventType === 'Démarche';
  }

  onDateRangeSelection(range: { startDate: Date, endDate: Date }) {
    if (range.startDate && range.endDate) {
      this.eventForm.get('startDate').setValue(range.startDate);
      this.eventForm.get('endDate').setValue(range.endDate);
    } else {
      this.eventForm.get('startDate').setValue(range.startDate);
      this.eventForm.get('endDate').setValue(null);
    }
  }

  saveChanges() {
    
    if (this.isTypeProcedure) {
      this.eventForm.get('place')?.setValue(null);
    }
    if (this.eventForm.invalid) {
      this.eventForm.markAllAsTouched();
      return;
    }

    const formattedStartDate = formatDate(this.eventForm.value.startDate, 'yyyy-MM-dd', 'fr-FR');
    const formattedEndDate = this.eventForm.value.endDate !== null ? formatDate(this.eventForm.value.endDate, 'yyyy-MM-dd', 'fr-FR'):this.eventForm.value.endDate;

    const event: EventDto = {
      name: this.eventForm.value.name,
      comment: this.eventForm.value.comment,
      linkUrl: this.eventForm.value.url,
      place: this.eventForm.value.place,
      categoryId: Number(this.eventForm.value.categoryId),
      startDate: new Date (formattedStartDate),
      endDate: this.eventForm.value.endDate !== null ? new Date(formattedEndDate) : new Date(formattedStartDate),
      mandatory: (this.eventForm.value.mandatory == "true"),
      type: this.eventForm.value.eventType
    }    
    this.eventService.createEvent(event).subscribe({
      next: response => {
        this.activeModal.close(event);
        this.onUpdateSuccess("Évènement créé avec succès");
      },
      error: error => {
        this.activeModal.dismiss();
        this.onUpdateError("Erreur pendant la creation de l'évènement")
      }
    });
  }

  canSave() {
    return this.eventForm.valid;
  }


  checkSelection(event: Event, selectElement: HTMLSelectElement) {
    this.isCategorieOpen = false;

    // Retire le focus après la sélection
    setTimeout(() => {
      selectElement.blur();
    }, 100); // Petit délai pour s'assurer que la sélection est bien prise en compte
  }
}

