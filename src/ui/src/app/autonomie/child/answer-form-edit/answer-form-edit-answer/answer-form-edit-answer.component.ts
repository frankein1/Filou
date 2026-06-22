// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, OnChanges, Output, SimpleChanges} from '@angular/core';
import {AllAnswerInformations, Answer, QuestionAnswerDto} from "../../../../shared/models/thematic-sheet-dto";
import {debounceTime, Subject} from "rxjs";

@Component({
  selector: 'app-answer-form-edit-answer',
  templateUrl: './answer-form-edit-answer.component.html',
  styleUrl: './answer-form-edit-answer.component.scss'
})
export class AnswerFormEditAnswerComponent implements OnChanges{
  @Input() allInfoAnswer: AllAnswerInformations;

  @Input() questionIndex: number;

  @Output() answer = new EventEmitter<QuestionAnswerDto>();

  freeTextAnswer: string;
  private freeTextChange$ = new Subject<string>();

  radioGroupName: string;

  constructor() {
    //Avoid to send too many requests
    this.freeTextChange$.pipe(debounceTime(200)).subscribe(() => {
      this.processFreeTextChange();
    });

    this.radioGroupName = 'radioGroup_' + Math.random().toString(36).substr(2, 9);
  }

  //if the question change, we reset the answer
  ngOnChanges(changes: SimpleChanges) {
    if (changes['question']) {
      this.allInfoAnswer.question = undefined;
      // Ici, vous pouvez déclencher une action spécifique
    }
    if(changes['qaAssociated']) {
      this.allInfoAnswer.qa = changes['qaAssociated'].currentValue;
    }

    if(this.allInfoAnswer.question.questionType === 'TEXT') {
      this.freeTextAnswer = this.allInfoAnswer.qa?.answerText;
    }
  }

  onMultipleChoicesChange($event: Event, option: Answer) {
    const target = $event.target as HTMLInputElement;
    //if the taregt is checked
    if (target.checked) {
      //and no answer yet (no exist)
      if (!this.allInfoAnswer.qa) {
        const qa = new QuestionAnswerDto();
        qa.questionId = this.allInfoAnswer.question.id;
        qa.answersId = [option.id];
        qa.answerText = undefined;
        this.allInfoAnswer.qa = qa;
      }
      //there is some answer, we add the new one
      else {
        this.allInfoAnswer.qa.answersId.push(option.id);
      }
    }
    //we remove the answer (it is unchecked)
    else {
      this.allInfoAnswer.qa.answersId = this.allInfoAnswer.qa.answersId.filter(id => id !== option.id);
    }
    this.answer.emit(this.allInfoAnswer.qa);
  }

  toggleMultipleChoice(answer: Answer) {
    const isChecked = this.isAnswerChecked(answer);
    if (isChecked) {
      // Uncheck: remove the answer
      this.allInfoAnswer.qa.answersId = this.allInfoAnswer.qa.answersId.filter(id => id !== answer.id);
    } else {
      // Check: add the answer
      if (!this.allInfoAnswer.qa) {
        const qa = new QuestionAnswerDto();
        qa.questionId = this.allInfoAnswer.question.id;
        qa.answersId = [answer.id];
        qa.answerText = undefined;
        this.allInfoAnswer.qa = qa;
      } else {
        this.allInfoAnswer.qa.answersId.push(answer.id);
      }
    }
    this.answer.emit(this.allInfoAnswer.qa);
  }

  onUniqueChoiceChange($event: Event, option: Answer) {
    const target = $event.target as HTMLInputElement;
    if (target.checked) {
      //Create new answer
      const qa = new QuestionAnswerDto();
      qa.questionId = this.allInfoAnswer.question.id;
      qa.answersId = [option.id];
      qa.answerText = undefined;
      this.allInfoAnswer.qa = qa;
      this.answer.emit(this.allInfoAnswer.qa);
    }
  }

  selectUniqueChoice(answer: Answer) {
    const qa = new QuestionAnswerDto();
    qa.questionId = this.allInfoAnswer.question.id;
    qa.answersId = [answer.id];
    qa.answerText = undefined;
    this.allInfoAnswer.qa = qa;
    this.answer.emit(this.allInfoAnswer.qa);
  }

  onFreeTextChange() {
    this.freeTextChange$.next(this.freeTextAnswer);
  }

  private processFreeTextChange() {
    const question_id = this.allInfoAnswer.question.id;

    // Create new answer
    const qa = new QuestionAnswerDto();
    qa.questionId = question_id;
    qa.answerText = this.freeTextAnswer;
    qa.answersId = undefined;
    this.allInfoAnswer.qa = qa;
    this.answer.emit(this.allInfoAnswer.qa);
  }

  isAnswerChecked(option: Answer) {
    return this.allInfoAnswer.qa !== undefined && this.allInfoAnswer.qa.answersId.includes(option.id);
  }

  getInstruction(question_type: string) {
    let strToReturn;
    switch (question_type) {
      case 'SINGLE_CHOICE': strToReturn = "Une seule réponse possible"; break;
      case 'MULTIPLE_CHOICE': strToReturn = "Plusieurs réponses possibles"; break;
      case 'TEXT': strToReturn = "Réponse libre"; break;
    }
    //if (this.isMandatoryQuestion()) {
    //  strToReturn += " | (obligatoire)";
    //}
    return strToReturn;
  }
}
