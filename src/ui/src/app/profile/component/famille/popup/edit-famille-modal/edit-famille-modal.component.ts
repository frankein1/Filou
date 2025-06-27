// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, Input, OnInit} from '@angular/core';
import {FormArray, FormBuilder, FormGroup, Validators} from "@angular/forms";
import {NgbActiveModal} from "@ng-bootstrap/ng-bootstrap";
import {ToastService} from "../../../../../shared/services/toast.service";
import {FamilyService} from "../../../../service/family.service";
import { Family } from 'src/app/profile/dto/identity.interface';
import { DateValidator } from 'src/app/shared/validators/date-validator';


@Component({
    selector: 'app-edit-famille-modal',
    templateUrl: './edit-famille-modal.component.html',
    styleUrl: './edit-famille-modal.component.scss'
})
export class EditFamilleModalComponent implements OnInit {
    @Input() othersMembers: Family[];
    otherFamilyForm: FormGroup;
    selectedFamilyIndex: number = 0;
    errorMessage: any;
    formSubmitted = false;

    constructor(public activeModal: NgbActiveModal, private fb: FormBuilder, private familyService: FamilyService,
                private toastService: ToastService) {
        this.otherFamilyForm = this.fb.group({
            listOfFamilies: this.fb.array([])
        });
    }

    get FamiliesArray(): FormArray {
        return this.otherFamilyForm.get('listOfFamilies') as FormArray;
    }

    ngOnInit(): void {
        this.othersMembers.forEach((family) => this.addFamilyToForm(family));
        if (!this.othersMembers || this.othersMembers.length === 0) {
            this.selectedFamilyIndex = -1;
            this.addFamily();
        }
    }

    getMemberName(item: any): string {
        if (!item) {
            return 'Nouveau Membre';
        }
        const fullName = `${item.firstName || ''} ${item.lastName || ''}`.trim();
        return fullName || 'Nouveau membre';
    }

    addFamilyToForm(family: Family) {
        const person = family.person;
        const familyGroup = this.fb.group({
            idFamily: [family.idFamily || null],
            firstName: [person.firstName || '', [Validators.required, Validators.maxLength(49)]],
            lastName: [person.lastName || '', [Validators.required, Validators.maxLength(63)]],
            relationShip: [family.relationShip || '', Validators.required],
            email: [person.email || '', Validators.email],
            phone: [person.phone || '', [Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
            address: [person.address || ''],
            city: [person.city || ''],
            postalCode: [person.postalCode || ''],
            addressAdditionalDetails: [person.addressAdditionalDetails || ''],
            addressAdditionalDetails2: [person.addressAdditionalDetails2 || ''],
            additionalRecipientDetails: [person.additionalRecipientDetails || ''],
            dateOfBirth: [this.toNgbDateStruct(person.dateOfBirthString), [DateValidator.dateFormat]],
            relationDescription: [family.relationDescription || ''],
        });
        this.FamiliesArray.push(familyGroup);
    }

    toNgbDateStruct(dateStr: string): { year: number; month: number; day: number } | null {
        if (!dateStr) return null;
        const [day, month, year] = dateStr.split('/').map(Number);
        return {year, month, day};
    }

    selectFamily(index: number) {
        this.selectedFamilyIndex = index;
    }

    addFamily() {
        const newFamily = this.fb.group({
            idFamily: [null],
            firstName: ['', [Validators.required, Validators.maxLength(49)]],
            lastName: ['', [Validators.required, Validators.maxLength(63)]],
            relationShip: ['', [Validators.required]],
            email: ['', Validators.email],
            phone: ['', [Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
            address: [''],
            city: [''],
            postalCode: [''],
            addressAdditionalDetails: [''],
            addressAdditionalDetails2: [''],
            additionalRecipientDetails: [''],
            dateOfBirth: [null, [DateValidator.dateFormat]],
            relationDescription: ['']
        });
        this.FamiliesArray.push(newFamily);
        this.selectedFamilyIndex = this.FamiliesArray.length - 1;
    }

    isFamilyValid(): boolean {
        if (this.selectedFamilyIndex >= 0) {
            const familyForm = this.otherFamilyForm.get('listOfFamilies').value[this.selectedFamilyIndex];
            if (familyForm && familyForm.firstName && familyForm.lastName && familyForm.relationShip) {
                return true;
            }
        }
        if (this.selectedFamilyIndex === -1) {
            return true;
        }
        return false;
    }

    cancel() {
        this.otherFamilyForm.reset(this.othersMembers);
        this.activeModal.dismiss('cancel');
    }

    removeFamily(index: number): void {
        this.FamiliesArray.removeAt(index);
        this.othersMembers.splice(index, 1);
        if (index === this.selectedFamilyIndex && this.FamiliesArray.length > 0) {
            this.selectedFamilyIndex = Math.max(0, index - 1);
        } else if (this.FamiliesArray.length === 0) {
            this.selectedFamilyIndex = -1;
        } else if (index < this.selectedFamilyIndex) {
            this.selectedFamilyIndex -= 1;
        }
    }

    onFamilyUpdated(updatedFamily: any, index: number) {
        const hobbyControl = this.FamiliesArray.at(index);
        hobbyControl.patchValue(updatedFamily);
    }

    onUpdateSuccess() {
        this.toastService.show(`Données modifiées avec succès`, {classname: 'bg-success text-white', delay: 3000});
    }

    saveChanges() {
        this.errorMessage = null;
        this.formSubmitted = true;
        if (!this.otherFamilyForm.valid || !this.isFamilyValid()) {
            this.errorMessage = "Veuillez corriger les erreurs dans le formulaire avant de continuer.";
            return;
        }
        const listOfFamilies = this.otherFamilyForm.get('listOfFamilies').value;
        const formattedFamilies = listOfFamilies.map(family => {
            const person = { ...family };
            if (family.dateOfBirth && family.dateOfBirth.year && family.dateOfBirth.month && family.dateOfBirth.day) {
                // Construire une date au format dd/MM/yyyy
                const {year, month, day} = family.dateOfBirth;
                const formattedDate = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
                person.dateOfBirth = formattedDate;
                let newFamily : Family= {
                    idFamily : family.idFamily,
                    person: person,
                    relationShip: family.relationShip,
                    relationDescription: family.relationDescription
                };
                return newFamily;
            }else {
                let newFamily : Family = {
                    idFamily : family.idFamily,
                    person: person,
                    relationShip: family.relationShip,
                    relationDescription: family.relationDescription
                };
                return newFamily;
            }
        });
        const sanitizedFamilies = formattedFamilies.map(family => {
            const sanitizedFamily = { ...family }; // Créer une copie de l'objet

            // Parcourir chaque propriété de l'objet
            Object.keys(sanitizedFamily).forEach(key => {
                if (sanitizedFamily[key] === "") {
                    sanitizedFamily[key] = null; // Remplacer les chaînes vides par null
                }
            });

            return sanitizedFamily; // Retourner l'objet modifié
        });
        this.familyService.putFamilyforchildId(sanitizedFamilies).subscribe({
            next: () => {
                this.onUpdateSuccess();
                this.activeModal.close(this.otherFamilyForm.get('listOfFamilies').value);
            }, error: error => {
                console.error('Erreur lors de la sauvegarde des données :', error);
                if (error?.error?.message) {
                    this.errorMessage = error.error.message;
                } else {
                    this.errorMessage = "Erreur : impossible de sauvegarder les données";
                }
            }
        });

    }


}
