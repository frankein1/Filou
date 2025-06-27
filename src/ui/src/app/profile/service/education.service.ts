// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpClient } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from 'rxjs';
import {EnvService} from "../../shared/services/env.service";

@Injectable({
    providedIn: 'root'
})
export class EducationService {
    private readonly URI;

    constructor(
        private http: HttpClient,
        private env: EnvService) {
        this.URI = `${this.env.apiUrl}/education-data`;
    }
    public putEducation(idChild: number, data: any[]): Observable<any> {
        return this.http.put(`${this.URI}/update?idChild=${idChild}`, data);
    }

    public getEducation(idChild: number): Observable<any[]> {
        return this.http.get<any[]>(`${this.URI}/get`, {
            params: { idChild: idChild.toString() }
        });
    }

}