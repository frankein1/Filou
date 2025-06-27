// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, Input} from '@angular/core';
import {TranslateModule} from "@ngx-translate/core";
import {Router} from "@angular/router";
import {NgbModal} from "@ng-bootstrap/ng-bootstrap";
import {AutonomyService} from "../../../service/autonomie.service";
import {NavigationEnum} from "../../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../../shared/services/navigation.service";

@Component({
  selector: 'app-answer-form-modal-submit',
  standalone: true,
    imports: [
        TranslateModule
    ],
  templateUrl: './answer-form-modal-submit.component.html',
  styleUrl: './answer-form-modal-submit.component.scss'
})
export class AnswerFormModalSubmitComponent {
  @Input() formMotif: string;

  constructor(
      private router: Router,
      private modalService: NgbModal,
      private autonomyService: AutonomyService,
      private navigationService: NavigationService
  ) {
  }

  navigateToFormList() {
    this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_LIST_ANSWERS);
    this.autonomyService.setisAutonomyActive(false);
    this.modalService.dismissAll();
  }
}
