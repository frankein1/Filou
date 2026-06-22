// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component} from '@angular/core';
import {AnswerService} from "../service/answer_service";
import {StepIntro, Step} from "../entity/stepintro";
import {ActivatedRoute, Router} from "@angular/router";
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";

@Component({
  selector: 'app-answer-form-intro',
  templateUrl: './answer-form-intro.component.html',
  styleUrl: './answer-form-intro.component.scss'
})
export class AnswerFormIntroComponent {
  stepsToShow: StepIntro[];
  motif: string = null;
  constructor(
      private answerService: AnswerService,
      private router: Router,
      private route: ActivatedRoute,
      private navigationService: NavigationService
  ) {
    this.init().then(r => {
      this.stepsToShow = [];
      const stepsToShow1 = new StepIntro();
      stepsToShow1.title = "Remplis ton questionnaire";
      stepsToShow1.image =  "assets/images/forms/Writing.svg";
      stepsToShow1.steps = [];
      const step1 = new Step();
      step1.content = "Prévois 20 minutes environ pour compléter ton questionnaire";
      step1.image = "assets/images/forms/clock.svg";
      stepsToShow1.steps.push(step1);
      const step2 = new Step();
      step2.content = "Tu peux t'arrêter à tout moment et revenir plus tard, tes réponses sont enregistrées au fur et à mesure mais il est nécessaire que tu répondes à toutes les questions pour bien évaluer là où tu en es";
      step2.image = "assets/images/forms/floppy.svg";
      stepsToShow1.steps.push(step2);
      const step3 = new Step();
      step3.content = "Une fois ton questionnaire rempli, ton référent en sera averti par sms/e-mail.";
      step3.image = "assets/images/forms/person.svg";
      stepsToShow1.steps.push(step3);
      this.stepsToShow.push(stepsToShow1);

      if(this.motif){
        const stepsToShow2 = new StepIntro();
        stepsToShow2.title = this.motif;
        stepsToShow2.image = "assets/images/forms/Chatting.svg";
        stepsToShow2.steps = [];
        const step4 = new Step();
        step4.content = "Lors de cet entretien organisé par ton référent, vous pourrez échanger sur tes réponses à tes questionnaires d'auto-évaluation.";
        step4.image = "assets/images/forms/chat_bubble.svg";
        stepsToShow2.steps.push(step4);
        this.stepsToShow.push(stepsToShow2);
      }
      const stepsToShow3 = new StepIntro();
        stepsToShow3.title = "Création du plan d'action";
        stepsToShow3.image = "assets/images/forms/Assisting.svg";
        stepsToShow3.steps = [];
        const step5 = new Step();
        step5.content = "Ton référent mettra en place un plan d'action personnalisé pour t'aider et te guider vers plus d'autonomie.";
        step5.image = "assets/images/forms/pencil.svg";
        stepsToShow3.steps.push(step5);
      this.stepsToShow.push(stepsToShow3);
    });
  }

  private async init(): Promise<void> {
    const answerFormId = this.navigationService.getQueryParams('answerFormId');
    const formId = this.navigationService.getQueryParams('formId');
    if(answerFormId && formId){
      const answerFormConverted = Number(answerFormId);
      const formIdConverted = Number(formId);
      if(answerFormConverted && formIdConverted){
        this.answerService.setAnswerFormId(answerFormConverted);
        this.answerService.setFormId(formIdConverted);
      }
    }
    await this.answerService.updateAllDatas(); // Attend que les données soient mises à jour
    this.motif = this.answerService.getFormToAnswer().title;
  }

  navigateToRecapPage() {
    this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_RECAP,
        {
          answerFormId: this.answerService.getAnswerFormId(),
          formId: this.answerService.getFormId()
        });
  }
}
