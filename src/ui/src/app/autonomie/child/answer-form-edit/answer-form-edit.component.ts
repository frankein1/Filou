// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component } from '@angular/core';
import { AnswerService } from "../service/answer_service";
import {ActivatedRoute, Router} from "@angular/router";
import {
    AllAnswerInformations,
    AnswerFormDto,
    Question, QuestionAnswerDto,
    ThematicSheetDto
} from "../../../shared/models/thematic-sheet-dto";
import {ToastService} from "../../../shared/services/toast.service";
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";

@Component({
    selector: 'app-answer-form-edit',
    templateUrl: './answer-form-edit.component.html',
    styleUrl: './answer-form-edit.component.scss'
})
export class AnswerFormEditComponent {

    currentThematicSheet: ThematicSheetDto;
    currentQuestionIndex: number = 0;

    currentQuestion: Question;
    currentQA: QuestionAnswerDto;

    currentAllInfoAnswer: AllAnswerInformations;

    subAllAnswerInformations: AllAnswerInformations[] = [];

    canSkip: boolean = false;

    answerToSend: AnswerFormDto;

    private canScroll = true; //Scroll flag
    protected loadDone = false; //Flag to check if the component has loaded

    //Swipe variables for mobile version
    private touchStartY = 0;
    private touchEndY = 0;

    constructor(
        private answerService: AnswerService,
        private router: Router,
        private route: ActivatedRoute,
        private toastService: ToastService,
        private navigationService: NavigationService
    ) {
        //*****************START OF URL PARAMS***************//
        const answerFormId = this.navigationService.getQueryParams('answerFormId');
        const formId = this.navigationService.getQueryParams('formId');
        const thematicSheetId = this.navigationService.getQueryParams('thematicSheetId');
        const currentQuestionId = Number(this.navigationService.getQueryParams('questionId'));
        if(answerFormId && formId && thematicSheetId && currentQuestionId){
            const answerFormConverted = Number(answerFormId);
            const formIdConverted = Number(formId);
            const thematicSheetIdConverted = Number(thematicSheetId);
            const currentQuestionIdConverted = Number(currentQuestionId);
            if(answerFormConverted && formIdConverted && thematicSheetIdConverted && currentQuestionIdConverted){
                this.answerService.setAnswerFormId(answerFormConverted);
                this.answerService.setFormId(formIdConverted);
        //*****************END OF URL PARAMS***************//
                this.answerService.updateAllDatas().then(() => {
                    this.answerService.getFormToAnswer().thematicSheets.forEach((thematicSheet: ThematicSheetDto) => {
                        if (thematicSheet.id === thematicSheetIdConverted) {
                            this.answerService.setCurrentThematicSheet(thematicSheet);
                            this.currentThematicSheet = thematicSheet;
                            this.currentQuestionIndex = thematicSheet.questions.findIndex(q => q.id === currentQuestionIdConverted);
                            if (this.currentQuestionIndex === -1) {
                                console.error("La question n'existe pas dans la liste des questions");
                                return;
                            }
                        }
                    });
                    this.currentThematicSheet = this.answerService.getCurrentThematicSheet();
                    this.answerToSend = this.answerService.getAnswerToSend();
                    this.currentQuestion = this.currentThematicSheet.questions[this.currentQuestionIndex];
                    this.currentQA = this.answerToSend.answers.find(qa => qa.questionId === this.currentQuestion.id);
                    this.currentAllInfoAnswer = this.generateAllInfoAnswer();
                    this.buildSubQA();

                    //this.setTextIfItIsQuestionText();
                    this.checkIfSkipAvailable();

                    // Scroll event listener for desktop
                    document.addEventListener("wheel", (event) => this.handleScroll(event));

                    // swipe event listener for mobile
                    document.addEventListener("touchstart", (event) => this.handleTouchStart(event));
                    document.addEventListener("touchend", (event) => this.handleTouchEnd(event));

                    //loadDone
                    this.loadDone = true;
                });
            }
        }
    }

    /* MOBILE VERSION */
    private handleTouchStart(event: TouchEvent) {
        this.touchStartY = event.touches[0].clientY;
    }
    private handleTouchEnd(event: TouchEvent) {
        this.touchEndY = event.changedTouches[0].clientY;

        // Vérifie si le doigt a commencé sur un élément scrollable
        if (this.isPointerOnScrollableElement(event.target as HTMLElement)) return;

        this.detectSwipe();
    }

    /* Check if element interacted is scrollable */
    private isPointerOnScrollableElement(element: HTMLElement): boolean {
        while (element) {
            if (element.scrollHeight > element.clientHeight) {
                return true; // is a scrollable element
            }
            element = element.parentElement as HTMLElement;
        }
        return false;
    }

    private detectSwipe() {
        const deltaY = this.touchStartY - this.touchEndY;

        if (!this.canScroll) return;
        this.canScroll = false;

        if (deltaY > 30) {
            // Swipe vers le haut → aller à la question suivante
            this.goNextQuestion();
        } else if (deltaY < -30) {
            // Swipe vers le bas → aller à la question précédente
            this.goPreviousQuestion();
        }

        setTimeout(() => {
            this.canScroll = true;
        }, 400);
    }

    /* DESKTOP VERSION */
    private handleScroll(event: WheelEvent) {
        if (!this.canScroll || this.isPointerOnScrollableElement(event.target as HTMLElement)) return;
        this.canScroll = false;

        if (event.deltaY < 0) {
            this.goPreviousQuestion();
        } else {
            this.goNextQuestion();
        }

        setTimeout(() => {
            this.canScroll = true;
        }, 400);
    }

    /* LOGIC */
    buildSubQA() {
        this.subAllAnswerInformations = [];

        // Pour toutes les réponses de la question actuelle
        this.currentQuestion.answers.forEach(answer => {
            // Si la réponse apparait dans les réponses à envoyer
            this.answerToSend.answers.forEach(qa => {
                // Vérifie que qa.answersId existe avant de chercher answer.id dedans
                if (qa?.answersId && qa.answersId.includes(answer.id)) {
                    // Je regarde si elle a une question dépendante
                    if (answer.dependentQuestions != null) {
                        answer.dependentQuestions.forEach(subQuestion => {
                            const subAllInfoAnswer = new AllAnswerInformations();
                            subAllInfoAnswer.question = subQuestion;
                            subAllInfoAnswer.qa = this.answerToSend.answers.find(qa => qa.questionId === subQuestion.id);
                            subAllInfoAnswer.questionIndex = this.currentQuestionIndex;
                            subAllInfoAnswer.answerIndex = this.subAllAnswerInformations.length + 1;
                            this.subAllAnswerInformations.push(subAllInfoAnswer);
                        });
                    }
                }
            });
        });
    }

    generateAllInfoAnswer(): AllAnswerInformations {
        return {
            qa: this.currentQA,
            question: this.currentQuestion,
            questionIndex: this.currentQuestionIndex,
            answerIndex: 0
        };
    }

    isLastThematicQuestion() {
        return this.currentThematicSheet.questions.length === this.currentQuestionIndex + 1;
    }

    isMandatoryQuestion() {
        return this.currentQuestion.mandatory;
    }

    checkIfSkipAvailable() {
        //If it's an optional answer, it's not mandatory to answer
        if (!this.isMandatoryQuestion()) { this.canSkip = true; return; }
        const question_type = this.currentQuestion.questionType;
        const question_id = this.currentQuestion.id;

        const answer = this.answerToSend.answers.find(qa => qa.questionId === question_id);
        if (!answer) { this.canSkip = false; return; }
        if (question_type === 'SINGLE_CHOICE') {
            this.canSkip = answer.answersId.length === 1;
        }
        else if (question_type === 'MULTIPLE_CHOICE') {
            this.canSkip = answer.answersId.length > 0;
        }
        else if (question_type === 'TEXT') {
            this.canSkip = answer.answerText !== '';
        }
    }

    goNextQuestion() {
        if(this.isLastThematicQuestion() || !this.canSkip) return;
        this.scrollToQuestion("first-question");
        this.onNextClick();
        this.updateUrlParams();
    }

    goPreviousQuestion() {
        if(this.currentQuestionIndex<1 || !this.canSkip) return;
        this.scrollToQuestion("first-question");
        this.onPreviousClick();
        this.updateUrlParams();
    }

    onNextClick() {
        //if it remains questions
        if (this.currentThematicSheet.questions.length > this.currentQuestionIndex + 1) {
            this.currentQuestionIndex++;
            this.currentQuestion = this.currentThematicSheet.questions[this.currentQuestionIndex];
            this.currentQA = this.answerToSend.answers.find(qa => qa.questionId === this.currentQuestion.id);

            this.currentAllInfoAnswer = this.generateAllInfoAnswer();
        }
        //else, no more questions
        else {
            this.submitAnswer().then(() => {
                this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_RECAP,
                    {
                        answerId: this.answerService.getAnswerFormId(),
                        formId: this.answerService.getFormId()
                    });
            });
        }
        //this.setTextIfItIsQuestionText();
        this.canSkip = false;
        this.checkIfSkipAvailable();
        //save anwers when next is clicked
        this.answerService.setAnswerToSend(this.answerToSend);
        this.buildSubQA();
    }

    onPreviousClick() {
        this.currentQuestionIndex--;
        this.currentQuestion = this.currentThematicSheet.questions[this.currentQuestionIndex];
        this.currentQA = this.answerToSend.answers.find(qa => qa.questionId === this.currentQuestion.id);

        this.currentAllInfoAnswer = this.generateAllInfoAnswer();

        //this.setTextIfItIsQuestionText();
        this.canSkip = false;
        this.checkIfSkipAvailable();
        //save anwers when next is clicked
        this.answerService.setAnswerToSend(this.answerToSend);
        this.buildSubQA();
    }

    get progress() {
        return ((this.currentQuestionIndex + 1) * 100) / this.currentThematicSheet.questions.length;
    }

    async submitAnswer(): Promise<void> {
        await this.answerService.updateAnswerInBase(this.answerToSend);
    }

    saveAndLeave() {
        this.submitAnswer().then(() => {
            this.toastService.success("Ton avancée a été sauvegardée !");
            this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_RECAP,
                {
                    answerId: this.answerService.getAnswerFormId(),
                    formId: this.answerService.getFormId()
                });
        });
    }

    checkAnswerIntegrity(parentQuestion: Question, qaReceived: QuestionAnswerDto){
        //si on trouve pas la question parent dans la liste, c'est que c'est une sous-question
        //si non répond a une sous-question, on ne fait rien
        if(parentQuestion) {
            //je regarde si la question pour laquelle on a reçu une reponse contient une ou plusieurs questions dépendantes
            const answerWithDependent = parentQuestion.answers.filter(a => a.dependentQuestions !== null);

            //s'il y a bien au moins une réponse qui a une question dépendante
            if(answerWithDependent.length > 0){
                // on regarde si la réponse qui possède une question dépendante est dans la liste des réponses
                //pour chaques réponses qui ont une question dépendante
                answerWithDependent.forEach(answer => {
                    //on regarde si elle est dans la liste des réponses reçu
                    const answerExist = qaReceived.answersId.includes(answer.id);
                    //si elle n'apparait pas, on retire la question dépendante des réponses (si elle existe)
                    if(answerExist === false){
                        answer.dependentQuestions.forEach(subQuestion => {
                            this.answerToSend.answers = this.answerToSend.answers.filter(qa => qa.questionId !== subQuestion.id);
                        });
                    }
                }) ;
            }
        }
    }

    editAnswer(qaSend: QuestionAnswerDto) {
        let questionToCheck = this.currentThematicSheet.questions.find(q => q.id === qaSend.questionId);
        if(!questionToCheck) {
            //si on ne trouve pas la question, c'est que c'est une sous-question
            questionToCheck = this.subAllAnswerInformations.find(q => q.question.id === qaSend.questionId).question;
            if(!questionToCheck) {
                console.error("La question n'existe pas dans la liste des réponses");
                return;
            }
        }
        this.checkAnswerIntegrity(questionToCheck, qaSend);
        //delete the answer if already exist
        this.answerToSend.answers = this.answerToSend.answers.filter(qa => qa.questionId !== qaSend.questionId);

        this.answerToSend.answers.push(qaSend);

        if(questionToCheck.isSubQuestion === false){
            //check if the question as a dependent question
            this.buildSubQA();
        }
    }

    private scrollToQuestion(id: string) {
        const element = document.querySelector('#' + id);
        const finalElement = element.getElementsByClassName("question-title").item(0);
        if (finalElement) {
            finalElement.scrollIntoView({
                behavior: 'smooth',
                block: 'end',
                inline: 'nearest'
            });
        }
    }

    private updateUrlParams() {
        const answerFormId = this.answerService.getAnswerFormId();
        const formId = this.answerService.getFormId();
        const thematicSheetId = this.currentThematicSheet.id;
        const questionId = this.currentQuestion.id;
        this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_ANSWERS,{
            answerFormId: answerFormId,
            formId: formId,
            questionId: questionId,
            thematicSheetId: thematicSheetId
        });
    }
}
