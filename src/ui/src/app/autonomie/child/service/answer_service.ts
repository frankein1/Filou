// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from "@angular/core";
import {AnswerFormDto, CommentaryDto, FormDto, ThematicSheetDto} from "../../../shared/models/thematic-sheet-dto";
import {FormsService} from "../../../shared/services/FormsService";
import {firstValueFrom} from "rxjs";
import {AutonomyService} from "../../service/autonomie.service";
import {Person} from "../../../shared/models/user";

@Injectable({
    providedIn: 'root'
})
export class AnswerService {
    private formToAnswer: FormDto = null ;
    private currentThematicSheet: ThematicSheetDto = null;
    private answerToSend: AnswerFormDto = null;

    private formId: number = null;
    private answerFormId: number = null;


    constructor(
        private formService: FormsService,
        private autonomyService: AutonomyService
    ) {
    }

    public setFormToAnswer(form: FormDto){
        this.formToAnswer = form;
    }
    public getFormToAnswer(): FormDto{
        return this.formToAnswer;
    }

    public setAnswerToSend(answer: AnswerFormDto){
        this.answerToSend = answer;
    }

    public getAnswerToSend(): AnswerFormDto{
        return this.answerToSend;
    }

    public async getComment(): Promise<CommentaryDto[]> {
        try {
           return await firstValueFrom(this.autonomyService.getComments(this.answerFormId));
        }
        catch (e) {console.error(e);}
    }

    public setCurrentThematicSheet(thematicSheet: ThematicSheetDto){
        this.currentThematicSheet = thematicSheet;
    }

    public getCurrentThematicSheet(): ThematicSheetDto{
        return this.currentThematicSheet;
    }

    public setFormId(formId: number){
        this.formId = formId;
    }
    public setAnswerFormId(answerFormId: number){
        this.answerFormId = answerFormId;
    }

    public getFormId(): number{
        return this.formId;
    }

    public getAnswerFormId(): number{
        return this.answerFormId;
    }

    exportAsDocument(answerFormId: number) {
      this.formService.exportAsDocument(answerFormId).subscribe({
        next: (response) => {
          const blob = response.body;
          const contentDisposition = response.headers.get('Content-Disposition');
          let fileName = 'Questionnaire autonomie.docx';
          if (contentDisposition) {
            const match = contentDisposition.match(/filename[^;=\n]*=(['"])?(.*?)\1?;?$/i);
            if (match && match[2]) {
              fileName = match[2];
            }
          }
          const url = window.URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = url;
          a.download = fileName;
          document.body.appendChild(a);
          a.click();
          document.body.removeChild(a);
          window.URL.revokeObjectURL(url);
        },
        error: (err) => console.error('Erreur lors du téléchargement du document', err)
      });
    }

    public async updateAnswerInBase(answer: AnswerFormDto): Promise<void>{
        await firstValueFrom(this.formService.submitAnswer(answer));
        return;
    }

    public async updateAnswerStatusInBase(answer: AnswerFormDto){
        return await firstValueFrom(this.formService.updateAnswerStatus(answer));
    }

    public async updateAnswerFromBase(answerid: number): Promise<void> {
        try{
            const answerToSet: AnswerFormDto = await firstValueFrom(this.formService.getAnswerForm(answerid));
            this.setAnswerToSend(answerToSet);
        }
        catch (e) {console.error(e);}
    }

    public async updateFormFromBase(formid: number): Promise<void> {
        try{
            const formToSet: FormDto = await firstValueFrom(this.formService.getForm(formid));
            this.setFormToAnswer(formToSet);
        }
        catch (e) {console.error(e);}
    }

    public async updateAllDatas(): Promise<void> {
        if(this.formId === null || this.answerFormId === null){
            return;
        }
        try {
            const form = await firstValueFrom(this.formService.getForm(this.formId));
            this.setFormToAnswer(form);
            const answer = await firstValueFrom(this.formService.getAnswerForm(this.answerFormId));
            this.setAnswerToSend(answer);this.autonomyService.setisAutonomyActive(true);
        }
        catch (e) {console.error(e);}
    }

    async saveComments(comments: CommentaryDto[]) {
        try {
            return await firstValueFrom(this.autonomyService.saveComments(comments));
        } catch (e) {
            console.error(e);
        }
    }

    public async getChildNameByAnswerId(id: number): Promise<Person> {
        try {
            const value = await firstValueFrom(this.formService.getChildNameByAnswerId(id));
            return value;
        }
        catch (e) {console.error(e);}
    }
}
