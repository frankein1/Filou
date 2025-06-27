// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {EnvService} from "../../shared/services/env.service";
import {Observable} from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class PortraitService {

  private readonly URI;

  constructor(
      private http: HttpClient,
      private env: EnvService) {
    this.URI = `${this.env.apiUrl}/portrait-data`;
  }
  public putCenterOfInterest(data: any): Observable<any> {
    return this.http.put(`${this.URI}/centerOfInterest`, data);
  }
  public putCaractereOfChild(data: any): Observable<any> {
    return this.http.put(`${this.URI}/caractereOfChild`, data);
  }
  public putMyCaractere(data: any): Observable<any> {
    return this.http.put(`${this.URI}/myCaractere`, data);
  }

}
