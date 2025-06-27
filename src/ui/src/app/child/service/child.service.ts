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
import { ChildUser } from '../dto/childUser.interface';
import { UserCreated } from '../dto/userCreated.interface';
import { UserProfile, User } from 'src/app/shared/models/user';
import { LoggerService } from 'src/app/shared/services/logger.service';
import { AuthentificationService } from '../../shared/services/authentification.service';
import { ProfileService } from 'src/app/profile/service/profile.service';
import { Contact } from 'src/app/contacts/model/contacts.iterface';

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
    localStorage.setItem(ChildService.CHILD_ID, childId.toString());
    if (childName) {
      localStorage.setItem(ChildService.CHILD_NAME, childName);
    } else {
      this.profileService.getProfile().subscribe(response => {
        childName = response.identity.firstName + " " + response.identity.lastName;
        localStorage.setItem(ChildService.CHILD_NAME, childName);
        }
      );
    }
  }

  getChildName() {
    if (localStorage.getItem(ChildService.CHILD_NAME)) {
      return localStorage.getItem(ChildService.CHILD_NAME);
    }
    return "";
  }

  getSelectedChidId() : number {
    if (localStorage.getItem(ChildService.CHILD_ID)) {
      return Number(localStorage.getItem(ChildService.CHILD_ID));
    }
    return null;
  }

  isRoleChild(user: User) : boolean{
    return this.authentificationService.isUserWithProfile(UserProfile.Young, user) || 
      this.authentificationService.isUserWithProfile(UserProfile.YoungAdult, user);
  }

  isRoleManager(user: User) : boolean{
    return this.authentificationService.isUserWithProfile(UserProfile.ManagerStructure, user);
  }

  isRoleReferent(user: User): boolean{
    return this.authentificationService.isUserWithProfile(UserProfile.Referent, user);
  }

  clearChildId() {
     if (localStorage.getItem(ChildService.CHILD_ID)) {
          localStorage.removeItem(ChildService.CHILD_ID);
     }
     if (localStorage.getItem(ChildService.CHILD_NAME)) {
      localStorage.removeItem(ChildService.CHILD_NAME);
     }
  }

  getNextcloudGroup(selectedChidlId: number) {
    return this.http.get(`${this.URI}/nextcloud-group`, { params: { childId: selectedChidlId },responseType: 'text'});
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

}
