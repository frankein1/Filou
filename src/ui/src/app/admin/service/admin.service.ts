// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpClient, HttpParams } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { Department } from "src/app/shared/models/department-dto";
import { PermissionSummary } from "src/app/shared/models/permission-dto";
import { Child, ChildLine } from "src/app/shared/models/user";
import { EnvService } from "src/app/shared/services/env.service";

@Injectable({
  providedIn: "root",
})
export class AdminService {
 

  private readonly URI : string;

  constructor(
    private env: EnvService, 
    private http: HttpClient) {
    this.URI = `${this.env.apiUrl}/admin`;
  }

  getPermissionsSummary(departmentId: number): Observable<PermissionSummary> {
    let params = new HttpParams().set('departmentId', departmentId);
    return this.http.get<PermissionSummary>(`${this.URI}/permission/summary`, {params});
  }

  getDepartmentsWithPermissions() : Observable<Department[]> {
    return this.http.get<Department[]>(`${this.URI}/permission/departments`);
  }

  searchChild(name: string, childAssociationOnly: boolean): Observable<ChildLine[]> {
    console.log(" seearch " + childAssociationOnly);
    return this.http.post<ChildLine[]>(`${this.URI}/child/search`, { "name" : name, "childAssociationOnly": childAssociationOnly });
  }

  getDepartmentsEnabled() {
    return this.http.get<Department[]>(`${this.URI}/active-departments`);
  }

  changeUserDepartment(departmentCode: string) {
    return this.http.post<Department[]>(`${this.URI}/user/change-department`, { departmentCode });
  }

  createLinkChildAdmin(childId : number) {
     return this.http.post<void>(`${this.URI}/add-link-child-admin`, {"childId" : childId});
  }

  removeLinkChildAdmin(childId : number) {
     return this.http.post<void>(`${this.URI}/remove-link-child-admin`, {"childId" : childId});
  }
  
}
