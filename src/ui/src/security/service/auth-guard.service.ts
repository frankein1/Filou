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
import { PublicService } from "./public.service";

@Injectable({
  providedIn: 'root'
})
export class AuthGuard {
  constructor(private securityService: SecurityService, private publicService: PublicService) {}

  canActivate(state: RouterStateSnapshot) {
    if (!this.securityService.isUserAuthenticated()) {
      this.publicService.redirectToPublicPage();
      return false;
    }
    if (!this.securityService.hasNextcloudTokenValid()) {
      this.securityService.silentRefreshUserInfo();
    }
    return true;
  }
}
