// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, Input, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, Validators } from "@angular/forms";
import { NgbActiveModal } from "@ng-bootstrap/ng-bootstrap";
import { ToastService } from "../../../../../shared/services/toast.service";
import { TranslateService } from "@ngx-translate/core";
import { HealthService } from "../../../../service/health.service";
import { Health } from 'src/app/profile/dto/health.interface';
import {DatePipe} from "@angular/common";
import {
    VerticalTab,
    VerticalTabElement
} from "../../../../../shared/component/vertical-tab/vertical-tab-dto";

@Component({
    selector: 'app-edit-healthy-modal',
    templateUrl: './edit-healthy-modal.component.html',
    styleUrl: './edit-healthy-modal.component.scss'
})
export class EditHealthyModalComponent implements OnInit, VerticalTab {
    @Input() healthyData: Health;
    profilMedicalForm: FormGroup;
    selectedSuiviIndex: number = 0;

    //TAB MANAGER
    tabs: VerticalTabElement[];
    activeTab: VerticalTabElement;

    onTabChange(newTab: VerticalTabElement): void {
        this.activeTab = newTab;
    }

    get genTabsVerticalTabs(): VerticalTabElement[] {
        return [
            { label: this.translate.instant('menuProfilEnfant.popupHealthy.profil'), value: 'profil' },
            { label: this.translate.instant('menuProfilEnfant.popupHealthy.medecinTrait'), value: 'medecinTrait' },
            { label: this.translate.instant('menuProfilEnfant.popupHealthy.suiviMedic'), value: 'suiviMedic' }
        ];
    }

    constructor(public activeModal: NgbActiveModal, private fb: FormBuilder, private healthService: HealthService,
        private toastService: ToastService, private translate: TranslateService, private  datePipe : DatePipe) {
        this.profilMedicalForm = this.fb.group({
            mdphNotification: [''],
            referent: ['', [Validators.maxLength(99)]],
            allergies: this.fb.array([]),
            operations: this.fb.array([]),
            appareillages: this.fb.array([]),
            medecinName: ['', [Validators.maxLength(99)]],
            medecinPhone: ['', [Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
            medicalFollowUps: this.fb.array([])
        });

        this.tabs = this.genTabsVerticalTabs;
        this.activeTab = this.tabs.length > 0 ? this.tabs[0] : null;
    }

    get appareillages(): FormArray {
        return this.profilMedicalForm.get('appareillages') as FormArray;
    }

    get medicalFollowUps(): FormArray {
        return this.profilMedicalForm.get('medicalFollowUps') as FormArray;
    }

    get allergies(): FormArray {
        return this.profilMedicalForm.get('allergies') as FormArray;
    }

    get operations(): FormArray {
        return this.profilMedicalForm.get('operations') as FormArray;
    }

    ngOnInit() {

        if (this.healthyData) {
            this.profilMedicalForm.patchValue({
                mdphNotification: this.healthyData.mdphNotification, referent: this.healthyData.referent,
            });

            if (this.healthyData.allergies) {
                this.healthyData.allergies.forEach((allergy: string) => {
                    this.allergies.push(this.fb.control(allergy, Validators.maxLength(100)));
                });
            }

            if (this.healthyData.operations) {
                this.healthyData.operations.forEach((operation: string) => {
                    this.operations.push(this.fb.control(operation, Validators.maxLength(100)));
                });
            }

            if (this.healthyData.appareillages) {
                this.healthyData.appareillages.forEach((appareil: string) => {
                    this.appareillages.push(this.fb.control(appareil, Validators.maxLength(100)));
                });
            }
            if (this.healthyData?.primaryDoctor) {
                this.profilMedicalForm.patchValue({
                    medecinName: this.healthyData.primaryDoctor.name,
                    medecinPhone: this.healthyData.primaryDoctor.mobile
                });
            }

            if (this.healthyData.medicalFollowUps) {
                this.healthyData.medicalFollowUps.forEach((followUp: any) => {
                    const suiviForm = this.fb.group({
                        name: [followUp.name, [Validators.required, Validators.maxLength(100)]],
                        mobile: [followUp.mobile, [Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
                        suivi: [followUp.suivi,],
                        specialite: [followUp.specialite, Validators.required],
                    });
                    this.medicalFollowUps.push(suiviForm);
                });

            }
            if (!this.healthyData.medicalFollowUps || this.healthyData.medicalFollowUps.length === 0) {
                this.selectedSuiviIndex = -1
            }
        }
    }

    addAllergy(event: KeyboardEvent): void {
        event.preventDefault();
        const input = (event.target as HTMLInputElement).value.trim();

        if (input && input.length <= 40 && this.allergies.length < 10) {
            this.allergies.push(this.fb.control(input, Validators.maxLength(40)));
            this.profilMedicalForm.markAsDirty();
            (event.target as HTMLInputElement).value = '';
        } else if (input.length > 40) {
            this.toastService.show(`L'allergie est trop longue, max : 40 caractères.`, {
                classname: 'bg-danger text-white',
                delay: 3000
            });
        } else if (this.allergies.length >= 10) {
            this.toastService.show(`Maximum de 10 allergies atteint.`, {
                classname: 'bg-danger text-white',
                delay: 3000
            });
        }
    }


    removeAllergy(index: number): void {
        this.allergies.removeAt(index);
        this.profilMedicalForm.markAsDirty();
    }

    handleBackspaceOperation(event: KeyboardEvent) {
        const inputElement = event.target as HTMLInputElement;
        if (event.key === 'Backspace' && inputElement.value.trim() === '') {
            event.preventDefault();
            if (this.operations.length > 0) {
                this.operations.removeAt(this.operations.length - 1);
                this.profilMedicalForm.markAsDirty();
            }
        }
    }

    handleBackspaceAllergy(event: KeyboardEvent): void {
        const inputElement = event.target as HTMLInputElement;
        if (event.key === 'Backspace' && inputElement.value.trim() === '') {
            event.preventDefault();
            if (this.allergies.length > 0) {
                this.allergies.removeAt(this.allergies.length - 1);
                this.profilMedicalForm.markAsDirty();
            }
        }
    }


    addOperation(event: KeyboardEvent): void {
        event.preventDefault();
        const input = (event.target as HTMLInputElement).value.trim();

        if (input && input.length <= 30 && this.operations.length < 10) {
            this.operations.push(this.fb.control(input, Validators.maxLength(30)));
            this.profilMedicalForm.markAsDirty();
            (event.target as HTMLInputElement).value = '';
        } else if (input.length > 30) {
            this.toastService.show(`L'opération est trop longue, max : 30 caractères.`, {
                classname: 'bg-danger text-white',
                delay: 3000
            });
        } else if (this.operations.length >= 10) {
            this.toastService.show(`Maximum de 10 opérations atteint.`, {
                classname: 'bg-danger text-white',
                delay: 3000
            });
        }
    }


    virguleKeydownAllergy(event: KeyboardEvent) {
        const inputElement = event.target as HTMLInputElement;
        const input = inputElement.value.trim();

        if (event.key === ',') {
            event.preventDefault();
            if (input) {
                if (!this.allergies.controls.some(option => option.value === input)) {
                    this.allergies.push(this.fb.control(input));
                    this.profilMedicalForm.markAsDirty();
                }
                inputElement.value = '';
            }
        }
    }

    virguleKeydownOperation(event: KeyboardEvent) {
        const inputElement = event.target as HTMLInputElement;
        const input = inputElement.value.trim();

        if (event.key === ',') {
            event.preventDefault();
            if (input) {
                if (!this.operations.controls.some(option => option.value === input)) {
                    this.operations.push(this.fb.control(input));
                    this.profilMedicalForm.markAsDirty();
                }
                inputElement.value = '';
            }
        }
    }


    removeOperation(index: number): void {
        this.operations.removeAt(index);
        this.profilMedicalForm.markAsDirty();
    }

    addAppareillage(event: KeyboardEvent): void {
        event.preventDefault();
        const input = (event.target as HTMLInputElement).value.trim();

        if (input && input.length <= 30 && this.appareillages.length < 10) {
            this.appareillages.push(this.fb.control(input, Validators.maxLength(30)));
            this.profilMedicalForm.markAsDirty();
            (event.target as HTMLInputElement).value = '';
        } else if (input.length > 30) {
            this.toastService.show(`L'appareillage est trop long, max : 30 caractères.`, {
                classname: 'bg-danger text-white',
                delay: 3000
            });
        } else if (this.appareillages.length >= 10) {
            this.toastService.show(`Maximum de 10 appareillages atteint.`, {
                classname: 'bg-danger text-white',
                delay: 3000
            });
        }
    }


    removeAppareillage(index: number): void {
        this.appareillages.removeAt(index);
        this.profilMedicalForm.markAsDirty();
    }

    handleBackspaceAppareillage(event: KeyboardEvent) {
        const inputElement = event.target as HTMLInputElement;
        if (event.key === 'Backspace' && inputElement.value.trim() === '') {
            event.preventDefault();
            if (this.appareillages.length > 0) {
                this.appareillages.removeAt(this.appareillages.length - 1);
                this.profilMedicalForm.markAsDirty();
            }
        }
    }

    virguleKeydownAppareillage(event: KeyboardEvent) {
        const inputElement = event.target as HTMLInputElement;
        const input = inputElement.value.trim();

        if (event.key === ',') {
            event.preventDefault();
            if (input) {
                if (!this.appareillages.controls.some(option => option.value === input)) {
                    this.appareillages.push(this.fb.control(input));
                    this.profilMedicalForm.markAsDirty();
                }
                inputElement.value = '';
            }
        }
    }


    saveChanges() {

        if (!this.profilMedicalForm.valid || !this.isSuiviValid()) {
            this.toastService.show('Veuillez corriger les erreurs dans le formulaire avant de continuer.', {
                classname: 'bg-danger text-light',
                delay: 5000
            });
            return;
        }
        const updatedData = {
            mdphNotification: this.profilMedicalForm.value.mdphNotification,
            referent: this.profilMedicalForm.value.referent,
            allergies: this.profilMedicalForm.value.allergies,
            operations: this.profilMedicalForm.value.operations,
            appareillages: this.profilMedicalForm.value.appareillages,
            primaryDoctor: {
                name: this.profilMedicalForm.value.medecinName, mobile: this.profilMedicalForm.value.medecinPhone
            },
            medicalFollowUps: this.profilMedicalForm.value.medicalFollowUps
        };

        const currentDate = this.datePipe.transform(new Date(), 'dd/MM/yyyy');
        const payload = {
            ...updatedData,
            lastEdit: currentDate
        };
        const childId = sessionStorage.getItem('childId');
        this.healthService.putHealth(payload).subscribe({
            next: () => {
                this.onUpdateSuccess();
                this.activeModal.close(updatedData);
            }, error: error => {
                console.error('Erreur lors de la sauvegarde des données :', error);
                this.activeModal.dismiss(error);
                this.onUpdateError()
            }
        });
    }

    addSuivi(): void {
        const newSuivi = this.fb.group({
            name: ['', [Validators.required, Validators.maxLength(99)]],
            mobile: ['', [Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
            suivi: ['', [Validators.maxLength(99)]],
            specialite: ['', [Validators.required]]
        });
        this.medicalFollowUps.push(newSuivi);
        this.selectedSuiviIndex = this.medicalFollowUps.length - 1;
    }

    selectSuivi(index: number): void {
        this.selectedSuiviIndex = index;
    }

    onSuiviUpdated(index: number, updatedSuivi: any): void {
        this.medicalFollowUps.at(index).patchValue(updatedSuivi);
        this.profilMedicalForm.markAsDirty();
    }

    removeSuivi(index: number): void {
        this.medicalFollowUps.removeAt(index);
        this.profilMedicalForm.markAsDirty();
        if (index === this.selectedSuiviIndex && this.medicalFollowUps.length > 0) {
            this.selectedSuiviIndex = Math.max(0, index - 1);
        } else if (this.medicalFollowUps.length === 0) {
            this.selectedSuiviIndex = -1;
        }
    }


    isSuiviValid(): boolean {
        if (this.selectedSuiviIndex >= 0) {
            const suivi = this.medicalFollowUps.at(this.selectedSuiviIndex).value;
            if (suivi && suivi.name && suivi.specialite) {
                return true;
            }
        }
        if (this.selectedSuiviIndex === -1) {
            return true;
        }
        return false;
    }


    cancel() {
        if (this.selectedSuiviIndex !== -1) {
            this.removeSuivi(this.selectedSuiviIndex);
        }

        // Vérifie si `this.healthyData` est défini et initialise les valeurs manquantes
        const resetData = {
            mdphNotification: this.healthyData?.mdphNotification || '',
            referent: this.healthyData?.referent || '',
            allergies: this.healthyData?.allergies || [],
            operations: this.healthyData?.operations || [],
            appareillages: this.healthyData?.appareillages || [],
            medecinName: this.healthyData?.primaryDoctor?.name || '',
            medecinPhone: this.healthyData?.primaryDoctor?.mobile || '',
            medicalFollowUps: this.healthyData?.medicalFollowUps || []
        };

        this.profilMedicalForm.reset(resetData);
        this.activeModal.dismiss('cancel');
    }


    onUpdateSuccess() {
        this.toastService.show(`Données modifiées avec succès`, { classname: 'bg-success text-white', delay: 3000 });
    }

    onUpdateError() {
        this.toastService.show(`Erreur lors de la mise à jour des données.`, {
            classname: 'bg-danger text-white',
            delay: 3000
        });
    }
    canSave(): boolean {
        return this.profilMedicalForm.valid && this.isSuiviValid();
    }
}
