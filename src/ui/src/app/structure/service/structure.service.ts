// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from "@angular/common/http";
import { EnvService } from "../../shared/services/env.service";
import { Observable } from "rxjs";
import { Child, Profile } from 'src/app/shared/models/user';
import { Structure } from 'src/app/shared/models/structure-dto';
import { CreateProfessionalResponse, ProfessionalStructureResponse } from 'src/app/admin/service/professional-structure-dto';
import { ProfessionalStructureDto } from '../../admin/service/professional-structure-dto';

@Injectable({
  providedIn: 'root'
})
export class StructureService {
 
  
  private readonly URI;

  constructor(
    private http: HttpClient,
    private env: EnvService) {
    this.URI = `${this.env.apiUrl}/structure`;
  }

  public putStructure(data: any): Observable<any> {
    return this.http.put(`${this.URI}/update`, data);
  }

  getProfessionalsOfStructure(
    page: number = 0,
    size: number = 10,
    structure: Structure,
    sort?: string,
    searchValue?: string
  ): Observable<ProfessionalStructureResponse> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('page', page.toString())
      .set('structureId', structure.id);

    if (sort) {
      params = params.set('sort', sort);
    }

    if (searchValue) {
      params = params.set('searchValue', searchValue);
    }

    return this.http.get<any>(`${this.URI}/professionals`, { params });
  }

  createStructureUnit(parentStructure: Structure, structureName: string, selectedChildrenList: Child[]) : Observable<Structure> {
    const data = {structureId:parentStructure.id, children:selectedChildrenList, structureName: structureName};
    return this.http.post<Structure>(`${this.URI}/unit/create`, data);
  }

  updateStructureUnit(structure: Structure,structureName: string, selectedChildrenList: Child[]) {
    const data = {structureId:structure.id, children:selectedChildrenList, structureName: structureName};
    return this.http.post<void>(`${this.URI}/unit/update`, data);
  }
  
  deleteStructureUnit(structure: Structure) {
    let params = new HttpParams().set('structureId', structure.id);
    return this.http.post<void>(`${this.URI}/unit/delete`,null, { params });
  }

  public getChildOfStructure(structureId: number): Observable<Child[]> {
    let params = new HttpParams().set('structId', structureId);
    return this.http.get<Child[]>(`${this.URI}/getChildByStructure`, { params });
  }

  public getProfiles(): Observable<Profile[]> {
    return this.http.get<Profile[]>(`${this.URI}/profiles`);
  }

  public getStructureList(): Observable<Structure[]> {
    return this.http.get<Structure[]>(`${this.URI}`);
  }

  public getExistingProfessional(data: ProfessionalStructureDto): Observable<CreateProfessionalResponse> {
    return this.http.post<CreateProfessionalResponse>(`${this.URI}/existing-professional`, data);
  }

  public addUpdateProfessional(data: ProfessionalStructureDto): Observable<CreateProfessionalResponse> {
    return this.http.put<CreateProfessionalResponse>(`${this.URI}/add-update-professional`, data);
  }

  public deletePro(proId: number, structId: number): Observable<void> {
    let params = new HttpParams()
    .set('proId', proId.toString())
    .set('structId', structId.toString());
    return this.http.post<void>(`${this.URI}/delete-professional`,null, { params });
  }

}
