// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from "@angular/core";
import {ActivatedRouteSnapshot, Router, RouterStateSnapshot,} from "@angular/router";
import {SecurityService} from "./oauth-security.service";
import {lastValueFrom} from "rxjs";
import {LoggerService} from "src/app/shared/services/logger.service";
import {ChildService} from "src/app/child/service/child.service";
import {NavigationEnum} from "../../app/shared/constants/navigation.enum";
import {NavigationService} from "../../app/shared/services/navigation.service";

@Injectable({
  providedIn: 'root'
})
export class ChildSelectedGuard {
  constructor(
    private loggerService : LoggerService,
    private securityService : SecurityService,
    private childService : ChildService,
    private navigationService : NavigationService,
    private router: Router
  ) {}

  async canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot) {
    const redirections: { [key: string]: NavigationEnum } = {
      "noRole": NavigationEnum.CHILD,
      "manager": NavigationEnum.ORGANISATION
    };
    if (this.childService.isChildSelected()) {
      this.loggerService.debug("Child is selected, going to requested page");
      return true;
    }
    try {
      const user = await lastValueFrom(this.securityService.getAndLoadConnectedUser(false));
      const targetRoute = this.childService.isRoleManager(user)
          ? redirections["manager"]
          : (!this.childService.isRoleChild(user) ? redirections["noRole"] : null);
      if (targetRoute) {
        this.loggerService.debug(`No child selected or manager role detected => redirect to ${targetRoute}`);
        this.navigationService.relativeNavigateTo(targetRoute);
        return false;
      }
      return false;
    } catch (error) {
      this.navigationService.absoluteNavigateTo(NavigationEnum.ERROR).then();
      return false;
    }
  }
}
