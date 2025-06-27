// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export class FormDto{
    title: string;
    id: number
    thematicSheets: ThematicSheetDto[];
    avgUserScore: number;
}
export class ThematicSheetDto {
  title: string;
  id?: number;
  questions: Question[];
  scoreRatio: number;
}

export class Question{
    id?: number;
    question: string;
    questionType: string;
    answers?: Answer[];
    mandatory: boolean;
    isSubQuestion: boolean;
}

export class Answer{
    id: number;
    answerText: string;
    answerScore: number;
    dependentQuestions: Question[];
}

export class AnswerFormDto{
    id: number;
    formId: number;
    startedDate: Date;
    endedDate: Date;
    answers: QuestionAnswerDto[];
    status: AnswerFormStatus;
    autonomyScoreInfos: AutonomyScore;
    motif: string;
    proId: number;
    childId: number;
    email: string;
}

export class AutonomyScore{
    userScore: number;
    maxScore: number;
    autonomyPercentage: AutonomyPercentage[];
}

export class AutonomyPercentage {
    thematicSheetId: number;
    userThematicScore: number
    maxTheoricalScore: number;
}

export class FormLinkDto {
    category: string;
    url: string;
    title: string;
    id?: number;
}

export enum AnswerFormStatus{
    NOT_STARTED="NOT_STARTED",
    STARTED="STARTED",
    FINISHED="FINISHED"
}

export class QuestionAnswerDto{
    questionId: number;
    answersId?: number[];
    answerText?: string;
}

export class AllAnswerInformations{
    qa: QuestionAnswerDto;
    question: Question;
    answerIndex: number;
    questionIndex: number;
}

export class CommentaryDto{
    id: number;
    commentary: string;
    thematicSheetId: number;
    answerFormId: number;
    type: string;
}

export enum CommentaryType{
    THEMATIC_SHEET="THEMATIC_SHEET",
    ACTION_PLAN="ACTION_PLAN",
    ANSWER_GENERAL="ANSWER_GENERAL",
    ANSWER_ACTION="ANSWER_ACTION"
}

export class UtilsCardDto {
    cardLabel: string;
    formLinks: FormLinkDto[];
}