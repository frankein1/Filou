// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {AfterContentChecked, Component} from '@angular/core';
import { AnswerService } from "../../service/answer_service";
import {AnswerFormDto, FormDto, ThematicSheetDto} from "../../../../shared/models/thematic-sheet-dto";
import {ActivatedRoute, Router} from "@angular/router";
import { NgbModal } from "@ng-bootstrap/ng-bootstrap";
import { AnswerFormModalSubmitComponent } from "../answer-form-modal-submit/answer-form-modal-submit.component";
import {NavigationEnum} from "../../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../../shared/services/navigation.service";
import {TagColor, TagLogo} from "../../../../shared/constants/tag.enum";

@Component({
  selector: 'app-thematic-recap',
  templateUrl: './thematic-recap.component.html',
  styleUrl: './thematic-recap.component.scss'
})
export class ThematicRecapComponent implements AfterContentChecked {
  currentForm: FormDto = null;
  currentAnswer: AnswerFormDto = null;
  canValidAnswer: boolean = false;
  alreadyScolled: boolean = false;
  protected loadDone: boolean = false;
  constructor(
    private answerService: AnswerService,
    private router: Router,
    private route: ActivatedRoute,
    private modalService: NgbModal,
    private navigationService: NavigationService
  ) {
    this.init().then(r => {
      this.canSendForm();
      this.loadDone = true;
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
    await this.answerService.updateAllDatas();
    this.currentForm = this.answerService.getFormToAnswer();
    this.currentAnswer = this.answerService.getAnswerToSend();
  }

  ngAfterContentChecked() {
    this.centerToLastThematicSheet();
  }

  remainingQuestions(thematicSheet: ThematicSheetDto): number {
    return this.totalQuestions(thematicSheet) - this.answeredQuestions(thematicSheet);
  }

  answeredQuestions(thematicSheet: ThematicSheetDto): number {
    let answeredQuestions = 0;
    thematicSheet.questions.forEach(question => {
      //pour chaques questions, on regarde si elle a des questions dépendantes
      question.answers.forEach(answer => {
        if (answer.dependentQuestions && answer.dependentQuestions.length > 0) {
          //on regarde si la question dépendante a été répondu
          answer.dependentQuestions.forEach(dependentQuestion => {
            const dependentAnswer = this.currentAnswer.answers.find(answer => answer.questionId === dependentQuestion.id);
            if (dependentAnswer) { answeredQuestions++; }
          });
        }
      })
      const answer = this.currentAnswer.answers.find(answer => answer.questionId === question.id);
      if (answer) { answeredQuestions++; }
    });
    return answeredQuestions;
  }

  totalQuestions(thematicSheet: ThematicSheetDto): number {
    let totalQuestions = thematicSheet.questions.length;
    //on regarde les questions qui ont été répondues
    this.currentAnswer.answers.forEach(answer => {
      //on recupere la reponse données
      answer.answersId?.forEach(answerId => {
        //on cherche parmis toutes les questions, celle qui contient la reponse avec le meme id
        const question = thematicSheet.questions.find(question => question.answers.some(answer => answer.id === answerId));
        //on regarde pour chaques reponses, celle qui a le meme id
        if(question){
          question.answers.forEach(answer => {
            if(answer.id === answerId){
              //on regarde si elle a des questions dépendantes
                if(answer.dependentQuestions && answer.dependentQuestions.length > 0){
                  //si oui, c'est que l'utilisateur doit repondre à ces questions
                  totalQuestions += answer.dependentQuestions.length;
                }
            }
          });
        }
      });
    });
    return totalQuestions;
  }


  isThematicCompleted(thematicSheet: ThematicSheetDto): boolean {
    return this.remainingQuestions(thematicSheet) === 0;
  }

  getProgress(thematicSheet: ThematicSheetDto): number {
    const answeredQuestions = this.answeredQuestions(thematicSheet);
    const numberOfQuestions = this.totalQuestions(thematicSheet);
    return (answeredQuestions * 100) / numberOfQuestions;
  }

  onThematicSheetClick(thematicsheet: ThematicSheetDto) {
    //if(this.isThematicCompleted(thematicsheet)){return;}
    this.answerService.setCurrentThematicSheet(thematicsheet);
    this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_ANSWERS, {
      answerFormId: this.answerService.getAnswerFormId(),
      formId: this.answerService.getFormId(),
      thematicSheetId: this.answerService.getCurrentThematicSheet().id,
      questionId: this.answerService.getCurrentThematicSheet().questions[0].id
    });
  }

  thematicNotCompleted: boolean = false;

  canSendForm() {
    this.currentForm.thematicSheets.forEach(thematicSheet => {
      if (!this.isThematicCompleted(thematicSheet)) {
        this.thematicNotCompleted = true;
        return;
      }
    });
    //if thematic not completed, can't send form
    this.thematicNotCompleted ? this.canValidAnswer = false : this.canValidAnswer = true;
  }

  submitAnswer() {
    //open popup
    this.answerService.updateAnswerStatusInBase(this.currentAnswer).then(response => {
      if (response) {
        this.openAnswerValidationModal();
      }
    });
  }

  openAnswerValidationModal() {
    const modalRef = this.modalService.open(AnswerFormModalSubmitComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.formMotif = this.currentForm.title;
  }

 private centerToLastThematicSheet() {
    // If the component is not loaded yet, do nothing
    if(!this.loadDone){return;}
    if(!this.alreadyScolled){
      const lastThematicSheet = this.answerService.getCurrentThematicSheet();
      if (lastThematicSheet) {
        const index = this.currentForm.thematicSheets.findIndex(ts => ts.id === lastThematicSheet.id);
        if (index !== -1) {
          const element = document.getElementById('thematic-' + lastThematicSheet.id);
          if (element) {
            this.alreadyScolled = true;
            element.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
            // Remove highlight class if it exists
            element.classList.remove('highlight-thematic');
            // Force reflow
            void element.offsetWidth;
            // Add highlight class
            element.classList.add('highlight-thematic');
          }
        }
      }
    }
  }

  protected readonly TagColor = TagColor;
  protected readonly TagLogo = TagLogo;
}
