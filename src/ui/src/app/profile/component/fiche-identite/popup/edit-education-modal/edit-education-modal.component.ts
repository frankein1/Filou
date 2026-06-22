// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ElementRef, Input, OnInit, ViewChild } from '@angular/core';
import { NgbActiveModal } from "@ng-bootstrap/ng-bootstrap";
import { FormArray, FormBuilder, FormGroup, Validators } from "@angular/forms";
import { EducationService } from "../../../../service/education.service";
import { ToastService } from "../../../../../shared/services/toast.service";
import { TranslateService } from "@ngx-translate/core";
import {VerticalTab, VerticalTabElement} from "../../../../../shared/component/vertical-tab/vertical-tab-dto";

@Component({
  selector: 'app-edit-education-modal',
  templateUrl: './edit-education-modal.component.html',
  styleUrl: './edit-education-modal.component.scss'
})
export class EditEducationModalComponent implements OnInit, VerticalTab {
  @Input() educations: any[];
  @Input() classes: string[];
  @Input() professions: string[];
  anneesScolaires: string[] = [];
  educationForm: FormGroup;
  selectedMemberIndex: number = 0;
  selectedYear: string = '';
  modifiedEducations: any = {};
  isClassOptionsOpen: boolean = false;
  @ViewChild('optionInput') optionInput: ElementRef;

  //TAB MANAGER
  get genTabsVerticalTabs(): VerticalTabElement[]{
    return [
      { label: this.translate.instant('menuProfilEnfant.popupScolarite.etablissment'), value: 'etablissement' },
      { label: this.translate.instant('menuProfilEnfant.popupScolarite.presolaire'), value: 'periscolaire', disabled: !this.isEtablissementValid() },
      { label: this.translate.instant('menuProfilEnfant.popupScolarite.membreetab'), value: 'membres', disabled: !this.isEtablissementValid() },
    ];
  }
  tabs: VerticalTabElement[];

  activeTab: VerticalTabElement;

  onTabChange($event: VerticalTabElement) {
    this.activeTab = $event;
  }

  constructor(public activeModal: NgbActiveModal, private fb: FormBuilder, private educationService: EducationService,
    private toastService: ToastService, private translate: TranslateService) {

    this.educationForm = this.fb.group({
      etablissement: ['', [Validators.required, Validators.maxLength(49)]],
      address: ['', [Validators.maxLength(254)]],
      phone: ['', [Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
      linkPronote: ['', [Validators.maxLength(254)]],
      course: ['', [Validators.required]],
      options: this.fb.array([]),
      members: this.fb.array([]),
      cafeteriaDays: this.fb.array([]),
      attendanceDays: this.fb.array([])
    });

    this.educationForm.markAllAsTouched();
  }

  ngOnInit() {
    this.anneesScolaires = Array.from(new Set(this.educations.map(education => education.anneeScolaire)));
    if (this.anneesScolaires.length > 0) {
      this.onYearChange(this.anneesScolaires[0]);
    } else {
      this.selectedMemberIndex = -1;
    }

    this.tabs = this.genTabsVerticalTabs;
    this.activeTab = this.tabs.length > 0 ? this.tabs[0] : null;
    //subscribe to changes to update accessible tabs
    this.educationForm.valueChanges.subscribe(() => {
      this.tabs = this.genTabsVerticalTabs;
    });
  }
  get membersArray(): FormArray {
    return this.educationForm.get('members') as FormArray;
  }
  get optionsArray(): FormArray {
    return this.educationForm.get('options') as FormArray;
  }
  selectMember(index: number) {
    this.selectedMemberIndex = index;
  }

  addMember() {
    const newMember = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(99)]],
      fonction: ['', [Validators.required]],
      email: ['', [Validators.email]],
      phone: ['', [Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
      mobile: ['', [Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
    });
    this.membersArray.push(newMember);
    this.educationForm.markAsDirty();
    this.selectedMemberIndex = this.membersArray.length - 1;
  }

  removeMember(index: number) {
    this.membersArray.removeAt(index);
    this.educationForm.markAsDirty();
    if (index === this.selectedMemberIndex && this.membersArray.length > 0) {
      this.selectedMemberIndex = Math.max(0, index - 1);
    } else if (this.membersArray.length === 0) {
      this.selectedMemberIndex = -1;
    }
  }

  onYearChange(selectedYear: string) {
    if (this.selectedYear) {
      this.saveCurrentYearChanges();
    }
    this.selectedYear = selectedYear;
    const selectedEducation = this.educations.find(education => education.anneeScolaire === selectedYear);
    if (selectedEducation) {
      if (selectedEducation.members && selectedEducation.members.length > 0) {
        this.selectedMemberIndex = 0;
      } else {
        this.selectedMemberIndex = -1;
      }
      this.educationForm.patchValue({
        etablissement: selectedEducation.etablissement || '',
        address: selectedEducation.address || '',
        phone: selectedEducation.phone || '',
        linkPronote: selectedEducation.linkPronote || '',
        course: selectedEducation.course || '',
      });
      this.educationForm.setControl('members', this.fb.array(selectedEducation.members || []));
      this.setOptionsArray(selectedEducation.options || []);
      this.setFormArray('cafeteriaDays', selectedEducation.cafeteriaDays || []);
      this.setFormArray('attendanceDays', selectedEducation.attendanceDays || []);
    } else {
      this.educationForm.reset();
    }
  }
  saveCurrentYearChanges() {
    if (this.educationForm.valid) {
      const formData = this.educationForm.value;
      const allMembers = (this.educationForm.get('members') as FormArray).value;
      const options = this.optionsArray.value;

      this.modifiedEducations[this.selectedYear] = {
        ...formData,
        options,
        members: allMembers,
        anneeScolaire: this.selectedYear
      };
    }
  }
  setOptionsArray(options: string[]) {
    const optionsArray = this.optionsArray;
    optionsArray.clear();
    options.forEach(option => optionsArray.push(this.fb.control(option)));
  }
  onMemberUpdated(index: number, updatedMember: any) {
    this.membersArray.at(index).patchValue(updatedMember);
    this.educationForm.markAsDirty();
  }

  setFormArray(controlName: string, selectedDays: string[]) {
    const formArray = this.educationForm.get(controlName) as FormArray;
    formArray.clear();
    selectedDays.forEach(day => formArray.push(this.fb.control(day)));
  }

  toggleButton(type: 'cantine' | 'study', dayIndex: number) {
    const days = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi'];
    const day = days[dayIndex];
    const control = this.educationForm.get(type === 'cantine' ? 'cafeteriaDays' : 'attendanceDays') as FormArray;
    if (control.value.includes(day)) {
      const index = control.value.indexOf(day);
      control.removeAt(index);
    } else {
      control.push(this.fb.control(day));
    }
    this.educationForm.markAsDirty();
  }

  saveChanges() {
    this.educationForm.markAllAsTouched();
    if (!this.educationForm.valid || !this.isMemberValid()) {
      this.toastService.show('Veuillez corriger les erreurs dans le formulaire avant de continuer.', { classname: 'bg-danger text-light', delay: 5000 });
      return;
    }
    this.saveCurrentYearChanges();
    this.anneesScolaires.forEach(year => {
      if (!this.modifiedEducations[year]) {
        const originalData = this.educations.find(education => education.anneeScolaire === year);
        if (originalData) {
          this.modifiedEducations[year] = { ...originalData };
        }
      }
    });

    const modifiedEducationsArray = Object.values(this.modifiedEducations);
    const childId = sessionStorage.getItem('childId');
    this.educationService.putEducation(Number(childId), modifiedEducationsArray).subscribe({
      next: response => {
        this.activeModal.close(modifiedEducationsArray);
        this.onUpdateSuccess()
      },
      error: error => {
        console.error('Erreur lors de la sauvegarde des données :', error);
        this.activeModal.dismiss(error);
        this.onUpdateError()
      }
    });
  }

  addOption(event: KeyboardEvent) {
    event.preventDefault();
    const input = this.optionInput.nativeElement.value.trim();
    if (input && input.length <= 50 && this.optionsArray.length < 10) {
      this.optionsArray.push(this.fb.control(input));
      this.educationForm.markAsDirty();
      this.optionInput.nativeElement.value = '';
    } else if (input.length > 50) {
      this.toastService.show(`Option trop longue, max: 50 caractères.`, { classname: 'bg-danger text-white', delay: 3000 });
    } else if (this.optionsArray.length >= 10) {
      this.toastService.show(`Maximum de 10 options atteint.`, { classname: 'bg-danger text-white', delay: 3000 });
    }
  }

  removeOption(index: number) {
    this.optionsArray.removeAt(index);
    this.educationForm.markAsDirty();
  }

  handleBackspace(event: KeyboardEvent) {
    const inputElement = this.optionInput.nativeElement;

    if (!inputElement.value && this.optionsArray.length > 0) {
      event.preventDefault();
      this.optionsArray.removeAt(this.optionsArray.length - 1);
      this.educationForm.markAsDirty();
    }
  }

  virguleKeydown(event: KeyboardEvent) {
    const inputElement = this.optionInput.nativeElement;
    const inputValue = inputElement.value.trim();
    if (event.key === ',') {
      event.preventDefault();
      if (inputValue) {
        if (inputValue && !this.optionsArray.controls.some(option => option.value === inputValue)) {
          this.optionsArray.push(this.fb.control(inputValue));
          this.educationForm.markAsDirty();

        }
        inputElement.value = '';
      }
    }
  }

  cancel() {
    this.educationForm.reset(this.educations);
    this.activeModal.dismiss('cancel');
  }

  onUpdateSuccess() {
    this.toastService.show(`Données modifiées avec succès`, { classname: 'bg-success text-white', delay: 3000 });
  }
  onUpdateError() {
    this.toastService.show(`Erreur lors de la mise à jour des données.`, { classname: 'bg-danger text-white', delay: 3000 });
  }

  isMemberValid(): boolean {
    if (this.selectedMemberIndex >= 0) {
      const memberForm = this.educationForm.get('members').value[this.selectedMemberIndex];
      if (memberForm && memberForm.name && memberForm.fonction) return true
    }
    if (this.selectedMemberIndex == -1) {
      return true
    }
    return false;
  }
  canSave(): boolean {
    return this.educationForm.dirty && this.educationForm.valid && this.isMemberValid();
  }

  checkSelection(event: Event, selectElement: HTMLSelectElement) {
    this.isClassOptionsOpen = false;

    // Retire le focus après la sélection
    setTimeout(() => {
      selectElement.blur();
    }, 100); // Petit délai pour s'assurer que la sélection est bien prise en compte
  }

  isEtablissementValid() {
    return (this.educationForm.get("etablissement").valid)&&(this.educationForm.get('course').valid)
  }
}
