// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from '@angular/core';
import {Router} from '@angular/router';
import {ChildService} from 'src/app/child/service/child.service';
import {LoggerService} from 'src/app/shared/services/logger.service';
import {SecurityService} from 'src/security/service/oauth-security.service';
import {lastValueFrom} from 'rxjs';
import {AuthentificationService} from 'src/app/shared';
import {User} from 'src/app/shared/models/user';
import {NavigationService} from "../../app/shared/services/navigation.service";
import {NavigationEnum} from "../../app/shared/constants/navigation.enum";

@Injectable({
  providedIn: 'root'
})
export class BootService {

  constructor(
    private securityService: SecurityService,
    private loggerService: LoggerService,
    private router: Router,
    private childService: ChildService,
    private authentificationService: AuthentificationService,
    private navigationService: NavigationService
  ) { }


  postLoginProcess(): Promise<boolean> {
    this.securityService.clearSecurityUser();
    this.childService.clearChildId();
    return lastValueFrom(this.securityService.getAndLoadConnectedUser(true)).then(user => {
      this.loggerService.debug("Connected with user : " + JSON.stringify(user));
      const url = this.getRedirectUrlForUser(user);
      return this.navigationService.absoluteNavigateTo(url);
    });
  }

  userHasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  getRedirectUrlForUser(user: User): NavigationEnum {
   if (user.cguValidationDate === null) {
     return NavigationEnum.CGU;
   } else if (this.childService.isRoleChild(user)) {
     this.childService.setSelectedChildId(user.childId, user.person.firstAndLastName);
     return NavigationEnum.HOME;
   } else if (this.userHasPermission("STRUCTURE_EDIT")) {
     if (user.structureType == null) {
       return NavigationEnum.ORGANISATION_SELECTION;
     } else if (user.structureType == "STRUCTURE") {
       return NavigationEnum.ORGANISATION_STRUCTURE;
     } else if (user.structureType == "SERVICE") {
       return NavigationEnum.ORGANISATION_SERVICE;
     }
   } else {
     return NavigationEnum.CHILD;
   }
  }
}



