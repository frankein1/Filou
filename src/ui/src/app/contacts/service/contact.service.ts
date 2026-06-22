// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from "@angular/core";
import {EnvService} from "../../shared/services/env.service";
import {BehaviorSubject, Observable} from "rxjs";
import {Contact, NeedTypeItemDto} from "../model/contacts.iterface";
import {HttpClient} from "@angular/common/http";
import {AuthentificationService} from "../../shared";
import {FilterEnum} from "../model/contacts-enums";
import {ActivatedRoute} from "@angular/router";

@Injectable({
    providedIn: 'root'
})
export class ContactService {
    private readonly URI;
    //event emitter of filterEnum
    currentCategoryToShow = new BehaviorSubject<FilterEnum>(FilterEnum.ALL);
    currentCategoryToShow$ = this.currentCategoryToShow.asObservable();

    constructor(
        private http: HttpClient,
        private env: EnvService,
        private authentificationService: AuthentificationService,
        private route: ActivatedRoute
    ) {
        this.URI = `${this.env.apiUrl}/contacts`;
        this.route.queryParams.subscribe(params => {
            const filterToApply: FilterEnum = FilterEnum[params['type']] === undefined ? FilterEnum.ALL : FilterEnum[params['type']];
            this.setCategoryToShow(filterToApply);
        });
    }

    getContacts(): Observable<Contact[]> {
        return this.http.get<Contact[]>(`${this.URI}/get`);
    }

    saveOrEditContact(contact: Contact): Observable<Contact> {
        return this.http.post<Contact>(`${this.URI}/saveOrEdit`, contact);
    }

    deleteContact(contact: Contact): Observable<boolean> {
        return this.http.delete<boolean>(`${this.URI}/delete`, {body: contact.id});
    }

    userHasPermission(permission: string): boolean {
        return this.authentificationService.userHasPermission(permission);
    }

    setCategoryToShow(category: FilterEnum) {
        //console.log("NEW CATEGORY TRIGGERED FROM SERVICE -> " + category);
        this.currentCategoryToShow.next(category);
    }

    getCurrentCategoryValue(): FilterEnum {
        return this.currentCategoryToShow.getValue();
    }

    getNeedTypeList(): Observable<NeedTypeItemDto[]>{
        return this.http.get<NeedTypeItemDto[]>(`${this.URI}/needTypeList`)
    }
}