// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { ErrorHandler, Injectable } from '@angular/core';
import { UtilsService } from 'src/app/shared';
import { ToastService } from 'src/app/shared/services/toast.service';

@Injectable()
export class GlobalErrorHandler implements ErrorHandler {

  constructor(
    private utilsService: UtilsService,
    private toastService: ToastService) { }

  handleError(error: any): void {
    this.utilsService.hideSpinner();
    console.error('An error occurred:', error);
    // this.toastService.show("Une erreur est survenue, impossible d'effectué l'action demandée",
    //      { classname: 'bg-danger text-white', delay: 3000 });
  }
}
