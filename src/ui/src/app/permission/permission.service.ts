// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { LoggerService } from 'src/app/shared/services/logger.service';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { ChildUserPermission, ChildUserPermissionResponse } from '../shared/models/permission-dto';
import { EnvService } from '../shared/services/env.service';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PermissionService {
 
 
  private readonly URI;

  constructor(
    private http: HttpClient,
    private env: EnvService,
    private loggerService : LoggerService,
    private securityService: SecurityService) {
      this.URI = `${this.env.apiUrl}/permission`;
    }

  getChildrenPermission() : Observable<ChildUserPermissionResponse> { 
      return this.http.get<ChildUserPermissionResponse>(`${this.URI}/children`);
  }

  saveChildUserPermissions(childPermission: ChildUserPermission) : Observable<Object> {
    return this.http.post<ChildUserPermissionResponse>(`${this.URI}/update`, childPermission);
  }

}
