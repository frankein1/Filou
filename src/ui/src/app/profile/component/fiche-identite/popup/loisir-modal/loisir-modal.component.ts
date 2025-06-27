// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, OnChanges, Output, SimpleChanges} from '@angular/core';
import {FormArray, FormBuilder, FormGroup, Validators} from "@angular/forms";
import {TranslateService} from "@ngx-translate/core";
import {ToastService} from "../../../../../shared/services/toast.service";

@Component({
  selector: 'app-loisir-modal',
  templateUrl: './loisir-modal.component.html',
  styleUrl: './loisir-modal.component.scss'
})
export class LoisirModalComponent implements OnChanges {
  @Input() hobby: any;
  @Output() hobbyRemoved = new EventEmitter<number>();
  @Output() hobbyUpdated = new EventEmitter<any>();

  hobbyGroup: FormGroup;

  constructor(private fb: FormBuilder,private translate: TranslateService,private toastService: ToastService) {
    this.hobbyGroup = this.fb.group({
      hobby: ['', [Validators.required, Validators.maxLength(99)]],
      frequency: this.fb.array([]),
      manager: this.fb.group({
        name: ['', [Validators.maxLength(99)]],
        phone: ['', [Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
        email: ['', [Validators.email]],
      })
    });

    this.hobbyGroup.markAllAsTouched();

  }

  get frequencyArray(): FormArray {
    return this.hobbyGroup.get('frequency') as FormArray;
  }

  populatehobbyForm(hobby: any) {
    const frequencyArray = Array.isArray(hobby.frequency)
        ? this.fb.array(hobby.frequency.map(f => this.fb.control(f)))
        : this.fb.array([]);
    this.hobbyGroup.setControl('frequency', frequencyArray);
    this.hobbyGroup.patchValue(hobby);

  }



  ngOnChanges(changes: SimpleChanges) {
    if (changes['hobby'] && changes['hobby'].currentValue) {
      this.populatehobbyForm(this.hobby);
    }
    this.hobbyGroup.valueChanges.subscribe(value => {
      this.hobbyUpdated.emit(value);
    });
  }

  addFrequency(event: KeyboardEvent): void {
    event.preventDefault();
    const input = (event.target as HTMLInputElement).value.trim();

    if (input && input.length <= 50 && this.frequencyArray.length < 7) {
      this.frequencyArray.push(this.fb.control(input, Validators.maxLength(50)));
      this.hobbyGroup.setControl('frequency', this.frequencyArray);
      (event.target as HTMLInputElement).value = '';
    } else if (input.length > 50) {
      this.toastService.show(`La fréquence est trop longue, max : 50 caractères.`, {
        classname: 'bg-danger text-white',
        delay: 3000
      });
    } else if (this.frequencyArray.length >= 7) {
      this.toastService.show(`Maximum de 7 fréquences atteint.`, {
        classname: 'bg-danger text-white',
        delay: 3000
      });
    }
  }


  removeFrequency(index: number): void {
    this.frequencyArray.removeAt(index);
  }

  handleBackspaceFrequency(event: KeyboardEvent): void {
    const input = event.target as HTMLInputElement;
    if (event.key === 'Backspace' && input.value === '' && this.frequencyArray.length > 0) {
      this.frequencyArray.removeAt(this.frequencyArray.length - 1);
    }
  }

  handleFrequencyInput(event: KeyboardEvent): void {
    const inputElement = event.target as HTMLInputElement;
    const input = inputElement.value.trim();

    if (event.key === ',') {
      event.preventDefault();
      if (input) {
        if (!this.frequencyArray.controls.some(option => option.value === input)) {
          this.frequencyArray.push(this.fb.control(input));
        }
        inputElement.value = '';
      }
    }
  }


  removeHobby() {
    this.hobbyRemoved.emit();
  }
}
