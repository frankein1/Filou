// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, Input, OnInit } from "@angular/core";
import { NgbActiveModal } from "@ng-bootstrap/ng-bootstrap";
import {
  AbstractControl,
  FormBuilder,
  FormGroup,
  ValidatorFn,
  Validators,
} from "@angular/forms";
import { ChildService } from "src/app/child/service/child.service";
import { ChildUser } from "src/app/child/dto/childUser.interface";
import { ToastService } from "src/app/shared/services/toast.service";
import { UtilsService } from "src/app/shared";
import { ChildReferent } from "src/app/child/dto/referent.interface";
import { Family } from "src/app/profile/dto/identity.interface";
import { FamilyService } from '../../../../profile/service/family.service';

@Component({
  selector: "app-create-user-modal",
  templateUrl: "./create-user-modal.component.html",
  styleUrl: "./create-user-modal.component.scss",
})
export class CreateUserModalComponent implements OnInit {
  userForm: FormGroup;
  isEmailValid = false;
  isSaveButtonDisabled = false;
  isError = false;
  errorMessage = "";
  @Input() child: ChildReferent;
  @Input() family: Family;

  customEmailValidator(): ValidatorFn {
    return (control: AbstractControl): { [key: string]: any } | null => {
      const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,4}$/;
      const valid = emailRegex.test(control.value);
      return valid ? null : { email: true };
    };
  }

  constructor(
    public activeModal: NgbActiveModal,
    private fb: FormBuilder,
    private childService: ChildService,
    private toastService: ToastService,
    private utilsService: UtilsService,
    private familyService: FamilyService,
  ) {
    this.userForm = this.fb.group({
      email: [
        "",
        [
          Validators.required,
          this.customEmailValidator(),
          Validators.maxLength(64),
        ],
      ],
    });
  }

  ngOnInit() {
    this.userForm.get("email")?.valueChanges.subscribe(() => {
      this.isEmailValid = this.userForm.get("email")?.valid;
    });
  }

  onUpdateSuccess(message: string) {
    this.toastService.show(message, {
      classname: "bg-success text-white",
      delay: 3000,
    });
  }
  onUpdateError(message: string) {
    this.toastService.show(message, {
      classname: "bg-danger text-white",
      delay: 3000,
    });
  }

  cancel() {
    this.activeModal.dismiss("cancel");
  }

  clearErrorMessage() {
    this.isError = false;
    this.errorMessage = "";
    this.isSaveButtonDisabled = false;
  }

  get name(): string {
    if (this.child) {
      return this.child.childName;
    }
    if (this.family) {
      return this.family.person?.firstAndLastName;
    }
    return "";
  }

  saveChanges() {
    this.isSaveButtonDisabled = true;
    const email = this.userForm.value.email;
    this.utilsService.showSpinner();

    if (!!this.child) {
      this.saveChildUser(email);
    } else if (!!this.family) {
      this.saveFamilyUser(email);
    }
  }

  private saveChildUser(email: string) {
    const childUser = {
      email: email,
      childId: Number(this.child.childId)
    };
    
    this.childService.createChild(childUser).subscribe(
      () => {
        this.activeModal.close();
        this.onUpdateSuccess("Le compte utilisateur a été créé avec succès.");
        this.utilsService.hideSpinner();
      },
      (error) => {
        this.isError = true;
        this.errorMessage = error.error.message;
        this.utilsService.hideSpinner();
      },
    );
  }

  private saveFamilyUser(email: string) {
    const familyUser = {
      email: email,
      childId: Number(this.family.childId),
      familyId: Number(this.family.idFamily)
    };
    
    this.familyService.createFamilyAccount(familyUser).subscribe(
      () => {
        this.activeModal.close();
        this.onUpdateSuccess("Le compte utilisateur a été créé avec succès.");
        this.utilsService.hideSpinner();
      },
      (error) => {
        this.isError = true;
        this.errorMessage = error.error.message;
        this.utilsService.hideSpinner();
      },
    );
  }
}
