// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component } from '@angular/core';
import { Router } from "@angular/router";
import { NgbModal } from "@ng-bootstrap/ng-bootstrap";
import { ChildService } from 'src/app/child/service/child.service';
import { AutonomyService } from "../../service/autonomie.service";
import { AnswerService } from "../service/answer_service";
import { SecurityService } from 'src/security/service/oauth-security.service';
import { NavigationEnum } from "../../../shared/constants/navigation.enum";
import { NavigationService } from "../../../shared/services/navigation.service";

@Component({
  selector: 'app-answer-form-back-btn',
  templateUrl: './answer-form-back-btn.component.html',
  styleUrl: './answer-form-back-btn.component.scss'
})
export class AnswerFormBackBtnComponent {

  constructor(
    private router: Router,
    private childService: ChildService,
    private autonomieService: AutonomyService,
    private answerService: AnswerService,
    private securityService: SecurityService,
    private navigationService: NavigationService
  ) {
  }

  onBackBouttonClick() {

    const user = this.securityService.getConnectedUser();

    if (this.navigationService.routeContains(NavigationEnum.AUTONOMY_INTRO)) {
      this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_LIST_ANSWERS);
      this.autonomieService.setisAutonomyActive(false);
    }
    else if (this.navigationService.routeContains(NavigationEnum.AUTONOMY_RECAP)) {
      this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_LIST_ANSWERS);
      this.autonomieService.setisAutonomyActive(false);
    }
    else if (this.navigationService.routeContains(NavigationEnum.AUTONOMY_ANSWERS)) {
      this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_RECAP,
        {
          answerFormId: this.answerService.getAnswerFormId(),
          formId: this.answerService.getFormId()
        });
      this.autonomieService.setisAutonomyActive(true);
    }
    else if (this.navigationService.routeContains(NavigationEnum.AUTONOMY_WATCH)) {      
      
      if (!this.childService.isRoleChild(user)) {
        this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_CHILD_LIST, {  isChildSelected: this.isChildSelected()});
      }
      else {
        this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_LIST_ANSWERS);
      }

      this.autonomieService.setisAutonomyActive(false);
    }
  }

  isChildSelected(): boolean {
    return this.childService.isChildSelectedAndNotChild();
  }
}
