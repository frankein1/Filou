// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { EnvService } from 'src/app/shared/services/env.service';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { LoggerService } from 'src/app/shared/services/logger.service';
import { AuthentificationService } from '../../shared/services/authentification.service';
import { BehaviorSubject, Observable } from 'rxjs';
import { AutonomyDto } from '../dto/AutonomyDto';
import { ProfileData } from 'src/app/profile/dto/profile.interface';
import { InvitationDto } from '../dto/InvitationDto';
import { ChildrenFormDto } from '../dto/ChildrenFormDto';
import {CommentaryDto} from "../../shared/models/thematic-sheet-dto";

@Injectable({
    providedIn: 'root'
})
export class AutonomyService {

    private readonly URI;


    constructor(
        private http: HttpClient,
        private env: EnvService,
        private loggerService: LoggerService,
        private authentificationService: AuthentificationService,
        private securityService: SecurityService) {
        this.URI = `${this.env.apiUrl}/answer-form`;
    }

    private currentUserHaveAnswerFormToComplete: boolean = false;
    public isAutonomyActive: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
    public isAutonomyActive$ = this.isAutonomyActive.asObservable();

    getChildrenForm(page: number, size: number, childId: string): Observable<{ content: ChildrenFormDto[], totalElements: number }> {
        const params = new HttpParams().set('page', page.toString()).set('size', size.toString()).set('childId', childId);
        return this.http.get<{ content: ChildrenFormDto[], totalElements: number }>(`${this.URI}/get-children-form`, { params });
    }

    getData(childId: string): Observable<AutonomyDto> {
        const params = new HttpParams().set('childId', childId);
        return this.http.get<AutonomyDto>(`${this.URI}/get-data`, {params});
    }

    sendInvitation(invitation: InvitationDto): Observable<InvitationDto[]> {
        return this.http.post<any>(`${this.URI}/send-invitation`, invitation);
    }

    updateIsFormToAnswer(): void{
        this.http.get<boolean>(`${this.URI}/is-form-to-answer`).subscribe(response =>{
            this.currentUserHaveAnswerFormToComplete = response;
        })
    }

    getCurrentUserHaveAnswerFormToComplete(): boolean{
        return this.currentUserHaveAnswerFormToComplete;
    }

    getComments(answerFormId: number) {
        return this.http.get<CommentaryDto[]>(`${this.URI}/comments?answerformId=`+answerFormId);
    }

    saveComments(comments: CommentaryDto[]){
        return this.http.post(`${this.URI}/save-comments`, comments);
    }

    // Méthode pour changer la valeur
    setisAutonomyActive(value: boolean) {
        this.isAutonomyActive.next(value);
    }

}
