// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from "@angular/core";
import {
  ActivatedRouteSnapshot,
  Router,
  RouterStateSnapshot,
} from "@angular/router";
import { SecurityService } from "./oauth-security.service";
import { lastValueFrom} from "rxjs";
import { ChildService } from "src/app/child/service/child.service";
import {of} from "rxjs/internal/observable/of";
import {NavigationService} from "../../app/shared/services/navigation.service";
import {NavigationEnum} from "../../app/shared/constants/navigation.enum";

@Injectable({
  providedIn: 'root'
})
export class MonServiceGuard {
  constructor(
    private securityService: SecurityService,
    private childService: ChildService,
    private router: Router,
    private navigationService : NavigationService
  ) {}

  async canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot) {
    const redirections: { [key: string]: string } = {
      "STRUCTURE": "/structure",
      "null": "/selection"
    };
    try {
      const user = await lastValueFrom(this.securityService.getAndLoadConnectedUser(false));
      if (user.structureType !== "SERVICE") {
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
