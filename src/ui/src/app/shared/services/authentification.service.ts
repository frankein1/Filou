// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { of } from 'rxjs/internal/observable/of';
import { SecurityService } from '../../../security/service/oauth-security.service';
import { UserProfile, User } from '../models/user';
import { NavigationEnum } from '../constants/navigation.enum';

@Injectable({
  providedIn: 'root'
})
export class AuthentificationService {
 
  user: User;

  constructor(private securityService: SecurityService) {
  }

  userHasPermission(permission: string): boolean {
    const userJson = localStorage.getItem('securityUser');
    if (!userJson) {
      return false;
    }
    this.user = JSON.parse(userJson) as User;
    return this.user.permissions.includes(permission);
  }

  userHasAnyPermission(permissions: string[]): boolean {
    const userJson = localStorage.getItem('securityUser');
    if (!userJson) {
      return false;
    }
    this.user = JSON.parse(userJson) as User;
    return permissions.some(p => this.user.permissions.includes(p));
  }

  isUserWithProfile(profileCode: string, user? : User): boolean {
    if (user) {
        return user.profile.code === profileCode;
    } else {
      const user = this.securityService.getConnectedUser();
      if (!user) {
        return false;
      }
      return user.profile.code === profileCode;
    }
  }

  hasPermissionToNavigate(permissionGroup: string) : boolean{
    const user = this.securityService.getConnectedUser();
    return this.hasPermissionGroup(user, permissionGroup);
  }

  isRoleManagerAndTypeStructure(type : string) : boolean{
    const userJson = localStorage.getItem('securityUser');
    if (!userJson) {
      return false;
    }
    this.user = JSON.parse(userJson) as User;
    return this.user.profile.code == UserProfile.ManagerStructure && this.user.structureType == type;
  }

  isTypeStructure(type : string) : boolean{
    const userJson = localStorage.getItem('securityUser');
    if (!userJson) {
      return false;
    }
    this.user = JSON.parse(userJson) as User;
    
    return this.user.structureType == type;
  }


  hasPermissionGroup(user: User, permissionGroup: string) {
    return user?.permissionsGroups?.includes(permissionGroup);
  }

  getCurrentUser(): Observable<User> {
    return of(JSON.parse(localStorage.getItem('securityUser')));
  }

  updateCurrentUser() {
    this.securityService.silentRefresh();
  }

  get userCode(): string {
    const userJson = localStorage.getItem('securityUser');
    if (!userJson) {
      return null;
    }
    this.user = JSON.parse(userJson) as User;
    return this.user.profile.code;
  }

   getFirstGrantedChildPage(user: User) : NavigationEnum{
    if (this.hasPermissionGroup(user, "CHILD_HOME")) {
      return NavigationEnum.HOME;
    } else  if (this.hasPermissionGroup(user, "CHILD_PROFILE")) {
      return NavigationEnum.PROFILE;
    } else  if (this.hasPermissionGroup(user, "DOCUMENT")) {
      return NavigationEnum.DOCUMENT;
    } else  if (this.hasPermissionGroup(user, "SOUVENIR")) {
      return NavigationEnum.SOUVENIRS;
    } else  if (this.hasPermissionGroup(user, "AGENDA")) {
      return NavigationEnum.AGENDA;
    }
  }

}
