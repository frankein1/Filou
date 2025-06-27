// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from "@angular/core";
import {ActivatedRouteSnapshot, Router, RouterStateSnapshot,} from "@angular/router";
import {SecurityService} from "./oauth-security.service";
import {lastValueFrom} from "rxjs";
import {ChildService} from "src/app/child/service/child.service";
import {NavigationEnum} from "../../app/shared/constants/navigation.enum";
import {NavigationService} from "../../app/shared/services/navigation.service";

@Injectable({
  providedIn: 'root'
})
export class ProfessionalGuard {
  constructor(
    private securityService: SecurityService,
    private childService: ChildService,
    private navigationService: NavigationService,
    private router: Router
  ) {}

  async canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot) {
    try {
      const user = await lastValueFrom(this.securityService.getAndLoadConnectedUser(false));
      if (this.childService.isRoleChild(user) || this.childService.isRoleManager(user)) {
        this.navigationService.relativeNavigateTo(NavigationEnum.ROOT);
        return false;
      }
      return true;
    } catch (error) {
      this.navigationService.absoluteNavigateTo(NavigationEnum.ERROR);
      return false;
    }
  }
}
