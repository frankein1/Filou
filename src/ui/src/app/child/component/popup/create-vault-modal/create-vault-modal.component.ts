// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {
    AbstractControl,
    FormBuilder,
    FormGroup,
    ValidatorFn,
    Validators
} from "@angular/forms";
import {NgbActiveModal} from "@ng-bootstrap/ng-bootstrap";
import {ToastService} from "../../../../shared/services/toast.service";
import {VaultClientDto} from "../../../dto/vaultClientDto";

@Component({
  selector: 'app-create-vault-modal',
  templateUrl: './create-vault-modal.component.html',
  styleUrl: './create-vault-modal.component.scss'
})
export class CreateVaultModalComponent implements OnInit {
    @Input() customChildDto: any;

    @Output() vaultClientToCreate: EventEmitter<VaultClientDto> = new EventEmitter();

    newVaultForm: FormGroup;
    isError = false;
    errorMessage = '';
    errorFirstName = '';
    errorLastName = '';
    childId: number;
    customEmailValidator(): ValidatorFn {
        return (control: AbstractControl): { [key: string]: any } | null => {
            const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,4}$/;
            const valid = emailRegex.test(control.value);
            return valid ? null : { 'email': true };
        };
    }

    constructor(public activeModal: NgbActiveModal,
                private fb: FormBuilder,
                private toastService: ToastService) {
    }

    ngOnInit() {
        this.newVaultForm = this.fb.group({
            email: [{ value: '', disabled: true }, [Validators.required, this.customEmailValidator(), Validators.maxLength(64)]],
            firstName: [{ value: '', disabled: true }, [Validators.required,    Validators.maxLength(64)]],
            lastName: [{ value: '', disabled: true }, [Validators.required, Validators.maxLength(64)]],
            dateOfBirth: [{ value: '', disabled: true }, [Validators.required]],
            phoneNumber: ['',[Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]]
        });

        //init informations with child in Input
        if (this.customChildDto) {
            const dateOfBirth = this.convertDateStrToISO(this.customChildDto.birthDate);
            this.newVaultForm.patchValue({
                firstName: this.customChildDto.firstName,
                lastName: this.customChildDto.lastName,
                email: this.customChildDto.emailUser,
                dateOfBirth: dateOfBirth,
            });
        }

        this.newVaultForm.markAllAsTouched();
    }

    private convertDateStrToISO(dateStr: string): string {
        const [day, month, year] = dateStr.split('/');
        return `${year}-${month.padStart(2, '0')}-${day.padStart(2, '0')}`;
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

    isValidName(value: string): boolean {
        const regex = /^[A-Za-zÀ-ÖØ-öø-ÿ]+([ -][A-Za-zÀ-ÖØ-öø-ÿ]+)*$/;
        return regex.test(value);
    }

    clearErrorMessage() {
        this.isError = false;
        this.errorMessage = '';
    }

    saveChanges() {
        const firstName = this.newVaultForm.get('firstName')?.value;
        const lastName = this.newVaultForm.get('lastName')?.value;
        if (!this.isValidName(lastName)) {
            this.errorLastName =  "Le nom doit seulement contenir des lettres et des tirets";
            return;
        }
        if (!this.isValidName(firstName)) {
            this.errorFirstName =  "Le prénom doit seulement contenir des lettres et des tirets";
            return;
        }
        console.debug("CREATE VAULT MODAL SAVE CHANGES");
        const vaultClientDto = new VaultClientDto(
            this.newVaultForm.value.phoneNumber,
            this.customChildDto.childId
        );
        this.vaultClientToCreate.emit(vaultClientDto);
    }

    canSave() {
        return this.newVaultForm.valid;
    }
}
