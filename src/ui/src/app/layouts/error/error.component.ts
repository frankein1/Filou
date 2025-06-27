// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit } from '@angular/core';
import { ErrorService } from 'src/app/shared/services/error.service';
import { SecurityService } from 'src/security/service/oauth-security.service';

@Component({
  selector: 'app-error',
  templateUrl: './error.component.html',
  styleUrls: ['./error.component.scss']
})
export class ErrorComponent implements OnInit {

  listeMsg: string[];

  constructor(private errorService: ErrorService, private securityService: SecurityService) { }

  ngOnInit() {
    if (this.errorService.errorMessage) {
      this.listeMsg = this.errorService.errorMessage;
    } else {
      this.listeMsg = ['La page que vous souhaitez consulter n\'est pas disponible.']
    }
    this.errorService.sendError();
  }

  logout(event: Event){
    event.preventDefault();
    this.securityService.logout();
  }
}
