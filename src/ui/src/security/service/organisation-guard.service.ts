// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from "@angular/core";
import {ActivatedRouteSnapshot, Router, RouterStateSnapshot,} from "@angular/router";
import {SecurityService} from "./oauth-security.service";
import {lastValueFrom} from "rxjs";
import {ChildService} from "src/app/child/service/child.service";
import {of} from "rxjs/internal/observable/of";
import {NavigationService} from "../../app/shared/services/navigation.service";
import {NavigationEnum} from "../../app/shared/constants/navigation.enum";

@Injectable({
    providedIn: 'root'
  })
export class OrganisationGuard {
    constructor(private securityService: SecurityService, private childService: ChildService, private router: Router, private navigationService : NavigationService) {
    }

    async canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot) {
        try {
            const user = await lastValueFrom(this.securityService.getAndLoadConnectedUser(false));
            if (user.structureType == null) {
                this.navigationService.absoluteNavigateTo(NavigationEnum.ORGANISATION_SELECTION).then();
                return of(false);
            } else if (user.structureType == "STRUCTURE") {
                this.navigationService.absoluteNavigateTo(NavigationEnum.ORGANISATION_STRUCTURE).then();
                return of(false);
            } else if (user.structureType == "SERVICE") {
                this.navigationService.absoluteNavigateTo(NavigationEnum.ORGANISATION_SERVICE).then();
                return of(false);
            }
            return true ;
        } catch (error) {
            this.navigationService.absoluteNavigateTo(NavigationEnum.ERROR).then();
            return false;
        }
    }
}
