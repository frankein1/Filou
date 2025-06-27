// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from "@angular/common/http";
import { EnvService } from "../../shared/services/env.service";
import { Observable } from "rxjs";
import { Child } from 'src/app/shared/models/user';

@Injectable({
  providedIn: 'root'
})
export class OrganisationService {
  private readonly URI;

  constructor(
    private http: HttpClient,
    private env: EnvService) {
    this.URI = `${this.env.apiUrl}/structure`;
  }

  public putStructure(data: any): Observable<any> {
    return this.http.put(`${this.URI}/update`, data);
  }

  /**
   * Récupère la liste des structures avec support pour pagination, tri et filtre.
   * @param page Numéro de la page (par défaut : 0)
   * @param size Taille de la page (par défaut : 10)
   * @param sort Tri sous forme de `startDate,desc` (optionnel)
   * @param searchValue Filtre par Value (optionnel)
   * @returns Observable contenant la liste paginée des structures
   */
  getProfessionalStructures(
    page: number = 0,
    size: number = 10,
    sort?: string,
    searchValue?: string
  ): Observable<any> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (sort) {
      params = params.set('sort', sort);
    }

    if (searchValue) {
      params = params.set('searchValue', searchValue);
    }

    return this.http.get<any>(`${this.URI}`, { params });
  }

  public getChildOfStructure(): Observable<Child[]> {
    return this.http.get<Child[]>(`${this.URI}/getChildByStructure`);
  }

  public addEducateurOrAssistant(data: any): Observable<any> {
    return this.http.put(`${this.URI}/edit-educateur-assist-famil`, data, { responseType: 'text' });
  }

  public deletePro(proId: number, structId: number): Observable<void> {
    
    let params = new HttpParams()
    .set('proId', proId.toString())
    .set('structId', structId.toString());
    
    return this.http.post<void>(`${this.URI}/delete-educator-assistant`,null, { params });
  }
}
