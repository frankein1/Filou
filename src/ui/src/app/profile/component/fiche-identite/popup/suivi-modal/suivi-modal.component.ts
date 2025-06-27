// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, EventEmitter, Input, Output, SimpleChanges, OnChanges, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MedicalFollowUps } from 'src/app/profile/dto/health.interface';
import { ReferenceDataService } from 'src/app/shared/services/reference-data.service';

@Component({
  selector: 'app-suivi-modal',
  templateUrl: './suivi-modal.component.html',
  styleUrls: ['./suivi-modal.component.scss']
})
export class SuiviModalComponent implements OnChanges, OnInit {
  @Input() suivi: MedicalFollowUps;
  @Output() suiviUpdated = new EventEmitter<any>();
  @Output() suiviRemoved = new EventEmitter<void>();
  suiviForm: FormGroup;
  isSpecialiteOpen: boolean = false;
  medicalProfessions: string[] = []

  constructor(private fb: FormBuilder, 
              private referenceDataService: ReferenceDataService
            ) {
  }

  ngOnInit(): void {
    this.suiviForm = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(99)]],
      mobile: ['',[Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
      suivi: ['',[ Validators.maxLength(99)]],
      specialite: ['', [Validators.required]]
    });
    if (this.suivi) {
      this.suiviForm.patchValue(this.suivi);
    }
    this.suiviForm.valueChanges.subscribe(value => {
      this.suiviUpdated.emit(value);
    });
    this.referenceDataService.getMedicalProfessions().subscribe({
      next: (data: string[]) => {
        this.medicalProfessions = data;
      }
    });

    this.suiviForm.markAllAsTouched();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['suivi'] && changes['suivi'].currentValue && this.suiviForm) {
      this.suiviForm.patchValue(changes['suivi'].currentValue);
    }
  }

  removeSuivi(): void {
    this.suiviRemoved.emit();
  }

  checkSelection(event: Event, selectElement: HTMLSelectElement) {
    this.isSpecialiteOpen = false;

    // Retire le focus après la sélection
    setTimeout(() => {
      selectElement.blur();
    }, 100); // Petit délai pour s'assurer que la sélection est bien prise en compte
  }
}
