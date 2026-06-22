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
import { map, Observable } from "rxjs";
import { AuthentificationService } from '../../app/shared/services/authentification.service';
import { User } from "src/app/shared/models/user";
import {NavigationService} from "../../app/shared/services/navigation.service";
import {NavigationEnum} from "../../app/shared/constants/navigation.enum";
import { PublicService } from "./public.service";

@Injectable({
  providedIn: 'root'
})
export class PermissionGuard {
  constructor(
    private securityService: SecurityService,
    private authentificationService : AuthentificationService,
    private navigationService : NavigationService,
    private publicService: PublicService,
    private router: Router) {}

  canActivate(route: ActivatedRouteSnapshot,): boolean | Observable<boolean> | Promise<boolean> {
    if (!this.securityService.isUserAuthenticated()) {
      this.publicService.redirectToPublicPage();
      return false;
    }
    if (!this.securityService.hasNextcloudTokenValid()) {
      this.securityService.silentRefreshUserInfo();
    }

    return this.securityService.getAndLoadConnectedUser(false).pipe(
      map((user: User | null) => {
        const requiredPermissionGroup: string = route.data['permission'];
        if (user) {
          if (this.authentificationService.hasPermissionToNavigate(requiredPermissionGroup)) {
            return true;
          }
        }
        console.error("User does not exist or missing permissions " + requiredPermissionGroup);
        this.navigationService.absoluteNavigateTo(NavigationEnum.ROOT).then();
        return false;
      })
    );
  }
}
