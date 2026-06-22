// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {HttpClient, HttpResponse} from "@angular/common/http";
import {EnvService} from "./env.service";
import {AnswerFormDto, FormDto} from "../models/thematic-sheet-dto";
import {Injectable} from "@angular/core";
import {Person} from "../models/user";
import { Observable } from "rxjs";

@Injectable({
    providedIn: 'root'
})
export class FormsService{
    urlUniqueForm: string;
    urlUniqueAnswerForm: string;
    urlPostAnswer: string;
    urlFormsToAnswer:string

    constructor(private http: HttpClient, private env: EnvService) {
        this.urlUniqueForm = this.env.apiUrl + '/form/get?formId=';
        this.urlUniqueAnswerForm = this.env.apiUrl + '/form/answer/get?answerformId=';
        this.urlPostAnswer = this.env.apiUrl + '/form/answer';
        this.urlFormsToAnswer = this.env.apiUrl + '/form/answers/all';
    }

    getFormsToAnswer(){
        return this.http.get<AnswerFormDto[]>(this.urlFormsToAnswer);
    }

    getForm(formId: number) {
        return this.http.get<FormDto>(this.urlUniqueForm+formId);
    }

    submitAnswer(answerForm: AnswerFormDto) {
        return this.http.post<boolean>(this.urlPostAnswer, answerForm);
    }

    getAnswerForm(formId: number) {
        return this.http.get<AnswerFormDto>(this.urlUniqueAnswerForm+formId);
    }

    getChildNameByAnswerId(id: number) {
        return this.http.get<Person>(this.env.apiUrl + '/form/childinfo?answerId='+id);
    }

    updateAnswerStatus(answer: AnswerFormDto) {
        return this.http.post(this.env.apiUrl + '/form/answer/confirm', answer);
    }

    exportAsDocument(answerFormId: number) : Observable<HttpResponse<Blob>>{
        return this.http.get(this.env.apiUrl + '/form/answer/export?answerFormId='+answerFormId, { responseType: 'blob', observe: 'response' });
    }
}