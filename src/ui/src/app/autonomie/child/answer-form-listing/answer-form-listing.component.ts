// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, OnInit} from '@angular/core';
import {Router} from "@angular/router";
import {AnswerFormDto, AnswerFormStatus, FormLinkDto, UtilsCardDto} from "../../../shared/models/thematic-sheet-dto";
import {FormsService} from "../../../shared/services/FormsService";
import {AnswerService} from "../service/answer_service";
import {FormLinkService} from "../../../shared/services/form-link.service";
import { AuthentificationService } from 'src/app/shared';
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";

@Component({
  selector: 'app-autonomie',
  templateUrl: './answer-form-listing.component.html',
  styleUrl: './answer-form-listing.component.scss'
})
export class AnswerFormListingComponent implements OnInit{
  formsToAnswer: AnswerFormDto[];
  cardsToShow: UtilsCardDto[];

  constructor(
      private router: Router,  // Injection du service Router
      private formsService: FormsService,
      private answerService: AnswerService,
      private formLinkService: FormLinkService,
      private authentificationService: AuthentificationService,
      private navigationService: NavigationService
  ) {
  }


  ngOnInit(){
    this.formsToAnswer = [];
    this.getFormsToAnswer();
    this.formLinkService.getLastAnswersUrls().subscribe((cardsFromBack) => {
      this.cardsToShow = cardsFromBack !== null ? cardsFromBack : null; // Conversion en Map
    });
  }

  getFormsToAnswer() {
    // Get all forms from the API
    this.formsService.getFormsToAnswer().subscribe((formsAnswer: AnswerFormDto[]) => {
      formsAnswer.forEach(forms =>{
        if(forms.startedDate !== null){forms.startedDate = new Date(forms.startedDate);}
        if(forms.endedDate !== null){forms.endedDate = new Date(forms.endedDate);}
        this.formsToAnswer.push(forms);
      })
    });
  }


  formatDate(input: Date){
    if(input === null){return "-";}
    return  input.toLocaleDateString();
  }

  formatClickableMessage(input: string){
    //TODO: Traduire avec les fr.json / en.json...
    switch (input){
      case AnswerFormStatus.NOT_STARTED: return "Commencer";
      case AnswerFormStatus.STARTED: return "Continuer";
      case AnswerFormStatus.FINISHED: return "Voir";
    }
  }

  onFormClick(formClicked: AnswerFormDto) {
    this.answerService.setAnswerFormId(formClicked.id);
    this.answerService.setFormId(formClicked.formId);

    if (formClicked.status === AnswerFormStatus.NOT_STARTED || formClicked.status === AnswerFormStatus.STARTED) {
      this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_INTRO,{
        answerId: this.answerService.getAnswerFormId(),
        formId: this.answerService.getFormId()
      })
    } else if (formClicked.status === AnswerFormStatus.FINISHED) {
      this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_WATCH,{
        answerId: this.answerService.getAnswerFormId(),
        formId: this.answerService.getFormId()
      });
    }
  }


  onUrlClicked($event: FormLinkDto) {
      this.formLinkService.sendUrlClicked($event).subscribe((url) => {
      });
    }

    userHasPermission(permission: string): boolean {
      return this.authentificationService.userHasPermission(permission);
    }

    isComplete(statut: string): Boolean {
      return statut === "FINISHED"
    }
}
