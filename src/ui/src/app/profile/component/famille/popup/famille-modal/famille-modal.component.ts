// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, OnChanges, Output, SimpleChanges} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from "@angular/forms";
import {TranslateService} from "@ngx-translate/core";
import {ToastService} from "../../../../../shared/services/toast.service";
import { DateValidator } from 'src/app/shared/validators/date-validator';
import { NgbDateStruct } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-famille-modal',
  templateUrl: './famille-modal.component.html',
  styleUrl: './famille-modal.component.scss'
})
export class FamilleModalComponent implements  OnChanges{
  minDate = { year: 1900, month: 1, day: 1 };
  maxDate: { year: number; month: number; day: number };
  @Input() family: any;
  @Output() familyRemoved = new EventEmitter<number>();
  @Output() familyUpdated = new EventEmitter<any>();
  lienOptions: { [key: string]: string } = {};
  familyGroup: FormGroup;
  dateSelected : NgbDateStruct | null = null;
  @Input() formSubmitted = false;
  isLienAvecLenfantOpen: boolean = false;

  constructor(private fb: FormBuilder,private translate: TranslateService,private toastService: ToastService) {
    this.familyGroup = this.fb.group({
      idFamily: [null],
      firstName: ['', [Validators.required, Validators.maxLength(49)]],
      lastName: ['', [Validators.required , Validators.maxLength(63)]],
      relationShip: ['', [Validators.required]],
      email: ['', [Validators.email]],
      phone: ['',[Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
      address: [''],
      city: [''],
      postalCode: [''],
      addressAdditionalDetails: [''],
      addressAdditionalDetails2: [''],
      additionalRecipientDetails: [''],
      dateOfBirth: [null, [DateValidator.dateFormat]],
      relationDescription: ['']
    });
    this.familyGroup.get('dateOfBirth')?.valueChanges.subscribe(() => {
      this.familyGroup.get('dateOfBirth')?.markAsTouched();
    });
    const currentDate = new Date();
    const maxYear = currentDate.getFullYear() + 20;
    const maxMonth = currentDate.getMonth() + 1;
    const maxDay = currentDate.getDate();

    this.maxDate = { year: maxYear, month: maxMonth, day: maxDay };

    this.familyGroup.markAllAsTouched();
  }

  ngOnChanges(changes: SimpleChanges) {
    if (changes['family'] && changes['family'].currentValue) {
      this.populateFamilyForm(this.family);
    }
    this.familyGroup.valueChanges.subscribe(value => {
      this.familyUpdated.emit(value);
    });
    this.translate.get('menuProfilEnfant.popupFamily.optionsClass').subscribe(options => {
      this.lienOptions = options;
    });
  }

  onDateSelection(date: NgbDateStruct | string) {
    this.familyGroup.get('dateOfBirth').setValue(date);
  }

  populateFamilyForm(family: any) {
    this.familyGroup.patchValue(family);
    this.dateSelected  = family.dateOfBirth;
  }

  removeFamily() {
    this.familyRemoved.emit();
  }

  checkSelection(event: Event, selectElement: HTMLSelectElement) {
    this.isLienAvecLenfantOpen = false;

    // Retire le focus après la sélection
    setTimeout(() => {
      selectElement.blur();
    }, 100); // Petit délai pour s'assurer que la sélection est bien prise en compte
  }
}
