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
import { ErrorService } from "src/app/shared";
import {NavigationService} from "../../app/shared/services/navigation.service";
import {NavigationEnum} from "../../app/shared/constants/navigation.enum";

@Injectable({
  providedIn: 'root'
})
export class PermissionGuard {
  constructor(
    private securityService: SecurityService,
    private errorService: ErrorService,
    private authentificationService : AuthentificationService,
    private navigationService : NavigationService,
    private router: Router) {}

  canActivate(route: ActivatedRouteSnapshot,): boolean | Observable<boolean> | Promise<boolean> {
    if (!this.securityService.isUserAuthenticated()) {
      this.securityService.initCodeFlow();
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
        this.errorService.setError("MISSING_PERMISSION",
          [ "Vous n'avez pas les permissions pour accéder à la plateforme", 
          "Merci de contacter un administrateur."]);
          this.navigationService.absoluteNavigateTo(NavigationEnum.ERROR).then();
        return false;
      })
    );
  }
}
