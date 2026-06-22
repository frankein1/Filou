// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component} from '@angular/core';
import {Router} from "@angular/router";
import {AnswerService} from "../../child/service/answer_service";
import {
  AnswerFormDto,
  CommentaryDto,
  CommentaryType,
  FormDto,
  Question,
  ThematicSheetDto
} from "../../../shared/models/thematic-sheet-dto";
import {ProfileType, User} from 'src/app/shared/models/user';
import {ChildService} from 'src/app/child/service/child.service';
import {ToastService} from "../../../shared/services/toast.service";
import {AuthentificationService} from 'src/app/shared';
import {NavigationService} from "../../../shared/services/navigation.service";
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {AutonomyService} from "../../service/autonomie.service";
import {TagColor, TagSize} from "../../../shared/constants/tag.enum";
import {NgbModal} from "@ng-bootstrap/ng-bootstrap";
import {PercentageTutoComponent} from "./percentage-tuto/percentage-tuto.component";

@Component({
  selector: 'app-answer-form-view',
  templateUrl: './answer-form-view.component.html',
  styleUrl: './answer-form-view.component.scss'
})
export class AnswerFormViewComponent {
  protected formToShow: FormDto;
  protected answerToShow: AnswerFormDto;

  protected currentThematicSheet: ThematicSheetDto;
  protected currentQuestionList: Question[];

  protected childFullName: string;

  private comments: CommentaryDto[] = [];

  currentThematicCommentary: string = null;
  currentActionCommentary: string = null;
  answerGeneralCommentary: string = null;
  answerActionCommentary: string = null;
  syntheseClicked = false;

  //the correct string to show
  selectString: string;

  user: User;

  constructor(
    private answerService: AnswerService,
    protected router: Router,
    private autonomyService: AutonomyService,
    private childService: ChildService,
    private toastservice: ToastService,
    private authentificationService: AuthentificationService,
    private navigationService: NavigationService,
    private modalService: NgbModal,
  ) {
    this.init().then(() => {
    });
  }

  private async init(): Promise<void> {
    const answerFormId = this.navigationService.getQueryParams('answerFormId');
    const formId = this.navigationService.getQueryParams('formId');
    if (answerFormId && formId) {
      const answerFormConverted = Number(answerFormId);
      const formIdConverted = Number(formId);
      if (answerFormConverted && formIdConverted) {
        this.answerService.setAnswerFormId(answerFormConverted);
        this.answerService.setFormId(formIdConverted);
      }
    }
    this.answerService.updateAllDatas().then(() => {
      this.formToShow = this.answerService.getFormToAnswer();
      this.answerToShow = this.answerService.getAnswerToSend();

      this.currentThematicSheet = this.formToShow?.thematicSheets[0];

      this.generateStringToShow();
      this.generateQuestionList();

      if (this.hasPermissionComments()) {
        this.answerService.getComment().then(comments => {
          this.comments = comments;
          this.updateComments();
          this.answerService.getChildNameByAnswerId(this.answerToShow?.id).then(childInfos => {
            this.childFullName = childInfos?.firstAndLastName;
            this.initInfosUser();
            this.initAutonomyPercentage();
          });
        });
      }
    });
  }


  generateQuestionList() {
    this.currentQuestionList = [];
    //this.currentQuestionList = this.currentThematicSheet.questions;
    //pour chaques questions, on regarde si une réponse comporte une question dépendante
    this.currentThematicSheet?.questions.forEach((question) => {
      const subQuestions = [];
      //pour chaques question
      question.answers.forEach((answer) => {
        //si la réponse comporte une question dépendante
        if (answer.dependentQuestions) {
          //on regarde si elle a été répondue
          answer.dependentQuestions.forEach((subQuestion) => {
            subQuestion.isSubQuestion = true;
            //si elle a été répondue, on l'ajoute à la liste des questions
            const questionInAnswerForm = this.answerToShow.answers.find(question => question.questionId === subQuestion.id);
            if (questionInAnswerForm) {
              //on l'ajoute à la liste des questions
              subQuestions.push(subQuestion);
            }
          });
          //si non, on passe a la suivante
        }
      });
      this.currentQuestionList.push(question);
      this.currentQuestionList.push(...subQuestions);
    });
  }

  initInfosUser() {
    const utilisateurJson = sessionStorage.getItem('securityUser');
    if (!utilisateurJson) {
      return false;
    }
    this.user = JSON.parse(utilisateurJson) as User;
  }

  scrollToTop() {
    const largeur = window.innerWidth;
    let container = null;
    if (largeur > 992) {
      container = document.getElementById("thematic-answers-container");
    }
    if (container) {
      container.scrollTo({ top: 0, behavior: "smooth" });
    }
  }


  getAnswersFromQuestionId(questionId: number) {
    const questionInForm = this.currentQuestionList.find(question => question.id === questionId);
    const questionInAnswerForm = this.answerToShow.answers.find(question => question.questionId === questionId);
    if (!questionInAnswerForm) {
      return [];
    }
    return questionInForm.answers.filter(answer => questionInAnswerForm.answersId.includes(answer.id));
  }

  isDropdownOpen = false;

  toggleDropdown() {
    this.isDropdownOpen = !this.isDropdownOpen;
  }

  selectThematic(thematic: ThematicSheetDto) {
    this.syntheseClicked = false;
    this.currentThematicSheet = thematic;
    this.generateStringToShow();
    //this.editThematicSheetSelected();
    if (this.isDropdownOpen) {
      this.toggleDropdown();
    }
    this.scrollToTop();
    this.updateComments();
    this.generateQuestionList();
    this.scrollToThematic(thematic);
  }

  onPreviousThematic() {
    //if the user is on the synthese page, we go to the last thematic sheet
    if (this.hasPermissionComments() && this.syntheseClicked) {
      this.currentThematicSheet = this.formToShow.thematicSheets[this.formToShow.thematicSheets.length - 1];
      this.generateStringToShow();
      this.syntheseClicked = false;
      this.scrollToTop();
      this.updateComments();
      return;
    }

    if (this.currentThematicSheet.id === this.formToShow.thematicSheets[0].id) {
      return;
    }
    else {
      const currentIndex = this.formToShow.thematicSheets.indexOf(this.currentThematicSheet);
      this.currentThematicSheet = this.formToShow.thematicSheets[currentIndex - 1];
      this.generateStringToShow();
    }
    this.scrollToTop();
    this.updateComments();
    this.generateQuestionList();
    this.scrollToThematic(this.currentThematicSheet);
  }

  onNextThematic() {
    //if it's the last thematic sheet, we check if the user can go to the synthese page
    if (this.currentThematicSheet.id === this.formToShow.thematicSheets[this.formToShow.thematicSheets.length - 1].id) {
      //if yes, we go to the synthese page
      if (this.hasPermissionComments()) {
        this.onSyntheseClicked();
      }
      //otherwise, we do nothing
      return;
    }
    else {
      const currentIndex = this.formToShow.thematicSheets.indexOf(this.currentThematicSheet);
      this.currentThematicSheet = this.formToShow.thematicSheets[currentIndex + 1];
      this.generateStringToShow();
    }
    this.scrollToTop();
    this.updateComments();
    this.generateQuestionList();
    this.scrollToThematic(this.currentThematicSheet);
  }

  /* COMMENTARY */
  private updateComments() {
    //if the current thematic sheet is null, we donare on "synthese" page

    if (this.currentThematicSheet === null) {
      if (this.comments) {
        for (const comment of this.comments) {
          if (comment.type === CommentaryType.ANSWER_GENERAL) {
            this.answerGeneralCommentary = comment.commentary;
          }
          if (comment.type === CommentaryType.ANSWER_ACTION) {
            this.answerActionCommentary = comment.commentary;
          }
        }
      }
    }
    else {
      let thematicCommentaryHasChanged = false;
      let actionCommentaryHasChanged = false;
      if (this.comments) {
        for (const comment of this.comments) {
          if (comment.thematicSheetId === this.currentThematicSheet.id) {
            switch (comment.type) {
              case CommentaryType.THEMATIC_SHEET:
                this.currentThematicCommentary = comment.commentary;
                thematicCommentaryHasChanged = true;
                break;
              case CommentaryType.ACTION_PLAN:
                this.currentActionCommentary = comment.commentary;
                actionCommentaryHasChanged = true;
                break;
              case CommentaryType.ANSWER_GENERAL:
                this.answerGeneralCommentary = comment.commentary;
                break;
              case CommentaryType.ANSWER_ACTION:
                this.answerActionCommentary = comment.commentary;
                break;
            }
          }
        }
      }

      if (!thematicCommentaryHasChanged) { this.currentThematicCommentary = null; }
      if (!actionCommentaryHasChanged) { this.currentActionCommentary = null; }
    }

  }

  editThematicCommentary(type: CommentaryType) {
    let valueToSave: string = null;

    if (type === CommentaryType.THEMATIC_SHEET) { valueToSave = this.currentThematicCommentary; }
    else if (type === CommentaryType.ACTION_PLAN) { valueToSave = this.currentActionCommentary; }
    else if (type === CommentaryType.ANSWER_GENERAL) { valueToSave = this.answerGeneralCommentary; }
    else if (type === CommentaryType.ANSWER_ACTION) { valueToSave = this.answerActionCommentary; }
    else { return; }

    // If the commentary is empty, we set it to null
    if (valueToSave == '') { valueToSave = null; }

    //IF IT'S A ANSWER COMMENTARY (there is only one of them)
    if (type === CommentaryType.ANSWER_GENERAL || type === CommentaryType.ANSWER_ACTION) {
      for (const comment of this.comments) {
        if (comment.type === type) {
          // If the commentary already exists and the new value is empty, we delete it
          comment.commentary = valueToSave;
          return;
        }
      }
    }
    else {
      for (const comment of this.comments) {
        if (comment.thematicSheetId === this.currentThematicSheet.id && comment.type === type) {
          // If the commentary already exists and the new value is empty, we delete it
          comment.commentary = valueToSave;
          return;
        }
      }
    }

    //if the commentary does not exist, and the new value is empty, we do nothing
    if (valueToSave === null) { return; }
    //if the commentary does not exist, and the new value is not empty, we create it
    else {
      // If the commentary does not exist, we create it
      const newComment = new CommentaryDto();
      newComment.commentary = valueToSave;
      newComment.thematicSheetId = this.currentThematicSheet ? this.currentThematicSheet.id : null;
      newComment.answerFormId = this.answerToShow.id;
      newComment.type = type;
      this.comments.push(newComment);
      return;
    }
  }

  protected readonly CommentaryType = CommentaryType;

  saveCommentsAndLeave() {
    this.answerService.saveComments(this.comments).then(() => {
      this.toastservice.success('Les commentaires ont bien été enregistrés');
      this.autonomyService.setisAutonomyActive(false);
      this.leavePage();
    });
  }

  hasPermissionComments() {
    return this.userHasPermission("AUTONOMY_ANSWER_COMMENT_EDIT");
  }

  leavePage() {
    if (this.hasPermissionComments()) {
      this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_CHILD_LIST,{ isChildSelected: this.isChildSelected() });
    }
    else {
      this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_LIST_ANSWERS);
    }
  }

  isAChild(): boolean {
    return this.childService.isRoleChild(this.user);
  }

  isEnableSaveButton() {
    return (!this.isAChild() && !this.childService.isChildSelected());
  }

  userHasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  onSyntheseClicked() {
    this.syntheseClicked = true;
    this.currentThematicSheet = null;
    this.generateStringToShow();
    this.updateComments();
    if (this.isDropdownOpen) {
      this.toggleDropdown();
    }
  }

  private generateStringToShow() {
    if (this.currentThematicSheet) {
      this.selectString = this.currentThematicSheet.title;
    } else if (this.syntheseClicked) {
      this.selectString = "Synthèse";
    }
    else {
      this.selectString = "Selectionner...";
    }
  }

  private isChildSelected() {
    return this.childService.isChildSelected();
  }

  initAutonomyPercentage() {
    if (this.formToShow === null || this.answerToShow === undefined) {
      return;
    }

    //if the autonomyScoreInfos is null, we create it
    if (this.answerToShow.autonomyScoreInfos === null 
      || this.answerToShow.autonomyScoreInfos.userScore === null 
      || this.answerToShow.autonomyScoreInfos.maxScore === null
      || this.answerToShow.autonomyScoreInfos.maxScore == 0
    ) {
      return;
    }
    this.formToShow.avgUserScore = Math.round((this.answerToShow?.autonomyScoreInfos?.userScore / this.answerToShow?.autonomyScoreInfos?.maxScore) * 100);
    this.answerToShow.autonomyScoreInfos.autonomyPercentage.forEach((thematicInfos) => {
      const thematic = this.formToShow.thematicSheets.find(thematic => thematic.id === thematicInfos.thematicSheetId);
      if(thematicInfos.userThematicScore === null){
        thematic.scoreRatio = null;
      }
      else{
        if(thematicInfos.userThematicScore === 0){
            thematic.scoreRatio = 0;
        }
        thematic.scoreRatio = Math.round((thematicInfos.userThematicScore / thematicInfos.maxTheoricalScore) * 100);
      }
    });
  }

  private scrollToThematic(thematic: ThematicSheetDto) {
    setTimeout(() => {
      const el = document.getElementById('thematic-' + thematic.id);
      if (el) {
        el.scrollIntoView({ behavior: 'smooth', block: 'center' });
      }
    }, 0);
  }

  protected readonly TagColor = TagColor;
  protected readonly TagSize = TagSize;

    showPercentageTuto() {
      const modalRef = this.modalService.open(PercentageTutoComponent, {
        centered: true,
        backdrop: 'static',
        size: 'lg'
      });

      modalRef.componentInstance.body = 'Ce score représente une estimation de l\'autonomie de l\'enfant sur le sujet en question. Il est calculé à partir des réponses données par l\'enfant. ' +
          'Ce score donne une indication sur l\'autonomie, elle ne représente en aucun cas à 100% l\'autonomie réelle du jeune.'
    }

  showPercentageFinalTuto() {
    const modalRef = this.modalService.open(PercentageTutoComponent, {
      centered: true,
      backdrop: 'static',
      size: 'lg'
    });
    modalRef.componentInstance.body = 'Ce score représente une estimation de l\'autonomie finale de l\'enfant sur l\'ensemble des sujets en question. ' +
        'Il est calculé à partir des réponses données par l\'enfant. Ce score donne une indication sur l\'autonomie, elle ne représente en aucun cas à 100% l\'autonomie réelle du jeune.'
  }
}
