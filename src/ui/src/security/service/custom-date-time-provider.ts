// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpClient } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { DateTimeProvider } from "angular-oauth2-oidc";
import { Observable, catchError, map } from "rxjs";
import { AuthentificationService } from "src/app/shared";
import { DateServeur } from "src/app/shared/models/date-serveur";
import { EnvService } from "src/app/shared/services/env.service";

@Injectable({ providedIn: 'root' })
export class CustomDateTimeProvider extends DateTimeProvider {
    decalageMillis : number = 0;

    constructor(private env: EnvService, private http: HttpClient,) {
        super();
    }

    getDate(): Observable<DateServeur> {
        return this.http.get<DateServeur>(`${this.env.apiUrl}/auth/date`);
    }

    refreshDecalageDate() : Observable<void>{
        return this.getDate().pipe(
            map((dateServeur) => {
                const isoDateFromServer = new Date(dateServeur.date);
                const currentDateBrowser = new Date();
                this.decalageMillis = currentDateBrowser.getTime() - isoDateFromServer.getTime();
            }),
            catchError((err) => {
                console.error('Error fetching decalage date:', err);
                throw err;
            })
        );
    }

    now(): number {
        return Date.now() - this.decalageMillis;
    }

    new(): Date {
        return new Date(this.now());
    }
}