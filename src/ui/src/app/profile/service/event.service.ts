// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpClient, HttpParams } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { BehaviorSubject, Observable, Subject } from 'rxjs';
import { EnvService } from "../../shared/services/env.service";
import { ResponseModel } from "../dto/events.interface";
import { EventDto } from "src/app/shared/models/event-dto";
import { EventCategory } from "../dto/event-category";
import { EventHomeDto } from "src/app/shared/models/event-home-dto";

@Injectable({
  providedIn: 'root'
})
export class EventService {

  private readonly URI;

  constructor(
    private http: HttpClient,
    private env: EnvService) {
    this.URI = `${this.env.apiUrl}/event`;
  }

  getLifePath(eventsRequest): Observable<ResponseModel> {
    let params = new HttpParams()
      .set('childId', eventsRequest.childId)
      .set('typeEvent', eventsRequest.typeEvent)
    if (eventsRequest.startDate) {
      params = params.set('startDate', this.formatDate(eventsRequest.startDate));
    }
    if (eventsRequest.endDate) {
      params = params.set('endDate', this.formatDate(eventsRequest.endDate));
    }
    return this.http.get<ResponseModel>(`${this.URI}/get-events`, { params })
  }

  private formatDate(date: Date): string {
    const year = date.getFullYear();
    const month = ('0' + (date.getMonth() + 1)).slice(-2);
    const day = ('0' + date.getDate()).slice(-2);
    return `${year}-${month}-${day}`;
  }

  createEvent(event: EventDto): Observable<void> {
    return this.http.post<void>(`${this.URI}/create`, event);
  }

  getCategories(): Observable<EventCategory[]> {
    return this.http.get<EventCategory[]>(`${this.URI}/get-categories`);
  }

  public getLastProcedures(): Observable<EventHomeDto[]> {
    return this.http.get<EventHomeDto[]>(`${this.env.apiUrl}/procedure/list-last`);
  }

  public getLastAppointments(): Observable<EventHomeDto[]> {
    return this.http.get<EventHomeDto[]>(`${this.env.apiUrl}/agenda/list-last`);
  }

}