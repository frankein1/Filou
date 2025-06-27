// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { ValidationCguServiceService } from '../../service/validation-cgu-service.service';
import { UtilsService } from 'src/app/shared';
import { UserService } from 'src/app/shared/services/userService';
import { ToastService } from 'src/app/shared/services/toast.service';
import { BootService } from 'src/boot/services/boot-service.service';

@Component({
  selector: 'app-validation-cgu-modal',
  templateUrl: './validation-cgu-modal.component.html',
  styleUrl: './validation-cgu-modal.component.scss'
})
export class ValidationCguModalComponent {

  isCheckCgu = false;

  constructor(public activeModal: NgbActiveModal,
    private securityService: SecurityService,
    private cguService: ValidationCguServiceService,
    private utilsService: UtilsService,
    private userService: UserService,
    private toastService: ToastService,
    private bootService: BootService
  ) { }

  cancel() {
    this.activeModal.dismiss('cancel');
  }

  checkCgu() {
    this.isCheckCgu = !this.isCheckCgu;
  }

  acceptCgu() {
    this.utilsService.showSpinner();
    this.cguService.accetpCgu().subscribe(
      response => {
        this.securityService.reloadUser().subscribe({
          next: (user) => {
            this.userService.publishUser();
            this.utilsService.hideSpinner();
            this.bootService.postLoginProcess();
            this.activeModal.close();
          }, error: () => {
            this.utilsService.hideSpinner();
            this.toastService.show("Erreur lors de la validation des cgu", { classname: 'bg-danger text-light', delay: 5000 });
          }
        });
      }
    )
  }

  logout() {
    return this.securityService.logout();
  }
}