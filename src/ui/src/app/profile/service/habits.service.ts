// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { EnvService } from 'src/app/shared/services/env.service';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { Habits } from '../dto/habits.interface';

@Injectable({
  providedIn: 'root'
})
export class HabitsService {

  private readonly URI;

  constructor(
    private http: HttpClient,
    private env: EnvService,
    private securityService: SecurityService) {
    this.URI = `${this.env.apiUrl}/life-habits`;
  }

  public getHabits(childId: string): Observable<Habits> {
    const params = new HttpParams().set('childId', childId);
    return this.http.get<Habits>(`${this.URI}/list`, { params });
  }

  public putHygiene(habits: Habits): Observable<Habits> {
    return this.http.put<Habits>(`${this.URI}/hygiene/update`, habits);
}

public putSleep(habits: Habits): Observable<Habits> {
  return this.http.put<Habits>(`${this.URI}/sleep/update`, habits);
}

public putMeal(habits: Habits): Observable<Habits> {
  return this.http.put<Habits>(`${this.URI}/meal/update`, habits);
}
}
