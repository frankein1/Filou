// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from '@angular/core';
import { EnvironmentService } from 'src/boot/context/environment.service';
import { EnvService } from './env.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class ReferenceDataService {

 private readonly URI;

  constructor(
    private http: HttpClient,
    private env: EnvService) {
    this.URI = `${this.env.apiUrl}/reference-data`;
  }

  getMedicalProfessions(): Observable<string[]> {
    return this.http.get<string[]>(`${this.URI}/medical-professions`);
  }

}
