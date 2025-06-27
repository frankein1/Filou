// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from "@angular/core";
import {HttpClient} from "@angular/common/http";
import {EnvService} from "./env.service";
import {Observable} from "rxjs";
import {FormLinkDto, UtilsCardDto} from "../models/thematic-sheet-dto";

@Injectable({
    providedIn: 'root'
})
export class FormLinkService {
    private baseUrl: string;
    private urlLastFormUrls: string;
    private urlUrlClicked: string;

    constructor(private http: HttpClient, private env: EnvService) {
        this.baseUrl = this.env.apiUrl + '/base';
        this.urlLastFormUrls = this.baseUrl + '/lastanswer/urls';
        this.urlUrlClicked = this.baseUrl + '/clicked/url?url=';
    }

    getLastAnswersUrls(): Observable<UtilsCardDto[]> {
        return this.http.get<UtilsCardDto[]>(this.urlLastFormUrls);
    }

    sendUrlClicked(url: FormLinkDto): Observable<FormLinkDto> {
        return this.http.post<FormLinkDto>(this.urlUrlClicked, url);
    }
}