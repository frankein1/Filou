// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { EnvService } from 'src/app/shared/services/env.service';

@Injectable({
  providedIn: 'root'
})
export class ValidationCguServiceService {

  private readonly URI;

  constructor(
    private http: HttpClient,
    private env: EnvService
  ) {
    this.URI = `${this.env.apiUrl}/user`;
   }


   accetpCgu(){
    return this.http.post<void>(`${this.URI}/acceptCgu`,null);
   }
}
