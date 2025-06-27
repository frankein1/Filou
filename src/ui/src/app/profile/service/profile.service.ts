// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpClient, HttpParams } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { BehaviorSubject, Observable, Subject } from 'rxjs';
import { ProfileData } from "../dto/profile.interface";
import {EnvService} from "../../shared/services/env.service";
import { ResponseModel } from "../dto/events.interface";
import { EventDto, EventRequestDto } from "src/app/shared/models/event-dto";

@Injectable({
    providedIn: 'root'
})
export class ProfileService {
    private readonly URI;

    private profileDataSubject = new BehaviorSubject<ProfileData>(null);
    profileData$  = this.profileDataSubject.asObservable();

    constructor(
        private http: HttpClient,
        private env: EnvService) {
        this.URI = `${this.env.apiUrl}/child`;
    }

    public getProfile(): Observable<ProfileData> {
        return this.http.get<ProfileData>(`${this.URI}/profile`);
    }

    public loadProfileData(){
        this.getProfile().subscribe(profileData => this.profileDataSubject.next(profileData));
    }
   
    getLifePath(eventsRequest : EventRequestDto): Observable<ResponseModel> {

        let params = new HttpParams()
        .set('childId', eventsRequest.childId)
        .set('typeEvent', eventsRequest.typeEvent)
        if (eventsRequest.startDate) {
            params = params.set('startDate', this.formatDate(eventsRequest.startDate));
          }

          if (eventsRequest.endDate) {
            params = params.set('endDate', this.formatDate(eventsRequest.endDate));
          }

        return this.http.get<ResponseModel>(`${this.env.apiUrl}/event/get-events` , { params } )
    }

    public updateEvent(eventId: number, event:EventDto): Observable<EventDto>{
        let params = new HttpParams().set('eventId', eventId.toString())
        return this.http.post<EventDto>(`${this.env.apiUrl}/event/update`, event, { params });
    }

    public updateProcedure(procedureId: number,event:EventDto): Observable<EventDto>{
        let params = new HttpParams().set('procedureId', procedureId.toString())
        return this.http.post<EventDto>(`${this.env.apiUrl}/procedure/update`,event, { params });
    }

    public deleteEvent(eventId: number): Observable<void> {
        let params = new HttpParams().set('eventId', eventId.toString());
        return this.http.post<void>(`${this.env.apiUrl}/event/delete`,null, { params });
    }

    public deleteProcedure(procedureId: number): Observable<void> {
        let params = new HttpParams().set('procedureId', procedureId.toString());
        return this.http.post<void>(`${this.env.apiUrl}/procedure/delete`,null, { params });
    }

    private formatDate(date: Date): string {
        const year = date.getFullYear();
        const month = ('0' + (date.getMonth() + 1)).slice(-2);
        const day = ('0' + date.getDate()).slice(-2);
        return `${year}-${month}-${day}`;
      }


    scrollToSection(sectionId: string): void {
        const element = document.getElementById(sectionId);
        const offset = 16 * 16; // 16rem en pixels (1rem = 16px par défaut)

        if (element) {
            const elementPosition = element.getBoundingClientRect().top + window.pageYOffset;
            const offsetPosition = elementPosition - offset;

            window.scrollTo({
                top: offsetPosition,
                behavior: 'smooth'
            });
        }
    }

    scrollToTop() {
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

}