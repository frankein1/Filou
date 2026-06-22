// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ChildrenData } from '../dto/children.interface';
import { EnvService } from 'src/app/shared/services/env.service';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { ChildUser, FamilyUser } from '../dto/childUser.interface';
import { UserCreated } from '../dto/userCreated.interface';
import { UserProfile, User, ProfileType } from 'src/app/shared/models/user';
import { LoggerService } from 'src/app/shared/services/logger.service';
import { AuthentificationService } from '../../shared/services/authentification.service';
import { ProfileService } from 'src/app/profile/service/profile.service';
import {VaultStatusDto} from "../../shared/models/vault-status-dto";
import {VaultClientDto} from "../dto/vaultClientDto";

@Injectable({
  providedIn: 'root'
})
export class ChildService {
 
  static CHILD_ID = "childId";
  static CHILD_NAME = "childName";
  private readonly URI;

  constructor(
    private http: HttpClient,
    private env: EnvService,
    private loggerService : LoggerService,
    private authentificationService: AuthentificationService,
    private profileService: ProfileService,
    private securityService: SecurityService) {
    this.URI = `${this.env.apiUrl}/child`;
  }

  public getChildren(page: number, size: number): Observable<{ content: ChildrenData, totalElements: number }> {
    const params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    return this.http.get<{ content: ChildrenData, totalElements: number }>(`${this.URI}/list`, { params });
  }

  public createChild(childUser: ChildUser): Observable<UserCreated> {
      return this.http.post<UserCreated>(`${this.URI}/create-user`,  childUser);
  }

  setSelectedChildId(childId: number, childName? : string) {
    this.loggerService.debug("Selected child id is " + childId);
    sessionStorage.setItem(ChildService.CHILD_ID, childId.toString());
    if (childName) {
      sessionStorage.setItem(ChildService.CHILD_NAME, childName);
    } else {
      this.profileService.getProfile().subscribe(response => {
        childName = response.identity.firstName + " " + response.identity.lastName;
        sessionStorage.setItem(ChildService.CHILD_NAME, childName);
        }
      );
    }
  }

  getChildName() {
    if (sessionStorage.getItem(ChildService.CHILD_NAME)) {
      return sessionStorage.getItem(ChildService.CHILD_NAME);
    }
    return "";
  }

  getSelectedChidId() : number {
    if (sessionStorage.getItem(ChildService.CHILD_ID)) {
      return Number(sessionStorage.getItem(ChildService.CHILD_ID));
    }
    return null;
  }

  isRoleChild(user: User) : boolean{
    return user && user.profile && user.profile.type == ProfileType.Child;
  }

  isRoleReferent(user: User): boolean{
    return this.authentificationService.isUserWithProfile(UserProfile.Referent, user);
  }

  clearChildId() {
     if (sessionStorage.getItem(ChildService.CHILD_ID)) {
          sessionStorage.removeItem(ChildService.CHILD_ID);
     }
     if (sessionStorage.getItem(ChildService.CHILD_NAME)) {
      sessionStorage.removeItem(ChildService.CHILD_NAME);
     }
  }

  isChildSelected() : boolean {
    const childId = this.getSelectedChidId();
    return childId !== null && childId !== undefined;
  }

  isChildSelectedAndNotChild(): boolean{
    const childId = this.getSelectedChidId();
    const user = this.securityService.getConnectedUser();
    return childId !== null && childId !== undefined && !this.isRoleChild(user);
  }

  createVault(vaultClientToCreate: VaultClientDto): Observable<void> {
    return this.http.post<void>(`${this.URI}/create-vault`, vaultClientToCreate);
  }

  getVaultStatus() {
    return this.http.get<VaultStatusDto>(`${this.URI}/vault-status`);
  }

}
