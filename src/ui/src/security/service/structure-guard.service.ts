// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from "@angular/core";
import {ActivatedRouteSnapshot, Router, RouterStateSnapshot,} from "@angular/router";
import {SecurityService} from "./oauth-security.service";
import {lastValueFrom} from "rxjs";
import {NavigationEnum} from "../../app/shared/constants/navigation.enum";
import {NavigationService} from "../../app/shared/services/navigation.service";

@Injectable({
  providedIn: 'root'
})
export class StructureGuard {
  constructor(
    private securityService: SecurityService,
    private router: Router,
    private navigationService : NavigationService
  ) { }

  async canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot) {
    try {
      const user = await lastValueFrom(this.securityService.getAndLoadConnectedUser(false));
      if (user.structureType !== "STRUCTURE") {
        this.navigationService.absoluteNavigateTo(NavigationEnum.ERROR).then();
        return false;
      }
      return true;
    } catch (error) {
      this.navigationService.absoluteNavigateTo(NavigationEnum.ERROR).then();
      return false;
    }
  }
}
