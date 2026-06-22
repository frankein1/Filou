// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { EnvService } from "../../shared/services/env.service";
import { Observable } from "rxjs";
import { Family } from "../dto/identity.interface";
import { FamilyUser } from "src/app/child/dto/childUser.interface";
import { UserCreated } from "src/app/child/dto/userCreated.interface";

@Injectable({
  providedIn: "root",
})
export class FamilyService {
  private readonly URI;

  constructor(
    private http: HttpClient,
    private env: EnvService,
  ) {
    this.URI = `${this.env.apiUrl}/family`;
  }

  public getFamilyBychildId(): Observable<Family[]> {
    return this.http.get<Family[]>(`${this.URI}/get-by-child`);
  }

  public putFamilyforchildId(data: any[]): Observable<any> {
    return this.http.put(`${this.URI}/update`, data);
  }

  public createFamilyAccount(familyUser: FamilyUser): Observable<UserCreated> {
    return this.http.post<UserCreated>(
      `${this.URI}/create-user`,
      familyUser,
    );
  }
}
