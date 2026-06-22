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
  providedIn: "root",
})
export class AuthentificationService {

  constructor(private securityService: SecurityService) {}

  userHasPermission(permission: string): boolean {
    const userJson = sessionStorage.getItem("securityUser");
    if (!userJson) {
      return false;
    }
    const user = JSON.parse(userJson) as User;
    return user.permissions.includes(permission);
  }

  userHasAnyPermission(permissions: string[]): boolean {
    const userJson = sessionStorage.getItem("securityUser");
    if (!userJson) {
      return false;
    }
    const user = JSON.parse(userJson) as User;
    return permissions.some((p) => user.permissions.includes(p));
  }

  isUserWithProfile(profileCode: string, user?: User): boolean {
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

  hasPermissionToNavigate(permissionGroup: string): boolean {
    const user = this.securityService.getConnectedUser();
    return this.hasPermissionGroup(user, permissionGroup);
  }


  hasPermissionGroup(user: User, permissionGroup: string) {
    return user?.permissionsGroups?.includes(permissionGroup);
  }

  getCurrentUser(): Observable<User> {
    return of(JSON.parse(sessionStorage.getItem("securityUser")));
  }

  updateCurrentUser() {
    this.securityService.silentRefresh();
  }

  getFirstGrantedPageChildSelected(user: User): NavigationEnum {
    if (this.hasPermissionGroup(user, "CHILD_HOME")) {
      return NavigationEnum.HOME;
    } else if (this.hasPermissionGroup(user, "CHILD_PROFILE")) {
      return NavigationEnum.PROFILE;
    } else if (this.hasPermissionGroup(user, "DOCUMENT")) {
      return NavigationEnum.DOCUMENT;
    } else if (this.hasPermissionGroup(user, "SOUVENIR")) {
      return NavigationEnum.SOUVENIRS;
    } else if (this.hasPermissionGroup(user, "AGENDA")) {
      return NavigationEnum.AGENDA;
    } else if (this.hasPermissionGroup(user, "AUTONOMY")) {
      return NavigationEnum.AUTONOMY;
    } else if (this.hasPermissionGroup(user, "NOTIFICATIONS")) {
      return NavigationEnum.NOTIFICATION;
    } else {
      return NavigationEnum.ERROR;
    }
  }

  getFirstGrantedPage(user: User): NavigationEnum {
    if (this.hasPermissionGroup(user, "STRUCTURE") 
        && (user.structures?.length > 0 || user.profile.code === UserProfile.ManagerStructure)) {
      return NavigationEnum.ORGANISATION;
    } else if (this.hasPermissionGroup(user, "CHILD_LIST")) {
      return NavigationEnum.CHILD_LIST;
    } else if (this.hasPermissionGroup(user, "AUTONOMY")) {
      return NavigationEnum.AUTONOMY;
    } else if (this.hasPermissionGroup(user, "NOTIFICATIONS")) {
      return NavigationEnum.NOTIFICATION;
    } else if (this.hasPermissionGroup(user, "STRUCTURE")) {
      return NavigationEnum.ORGANISATION;
    } else {
      return NavigationEnum.ERROR;
    }
  }
}
