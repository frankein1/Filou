// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from "@angular/core";
import { SecurityService } from "./oauth-security.service";
import { lastValueFrom, map, Observable } from "rxjs";
import { BootService } from "src/boot/services/boot-service.service";
import { Router, UrlTree } from "@angular/router";

@Injectable({
  providedIn: 'root'
})
export class RedirectionGuard {

  constructor(
    private securityService: SecurityService,
    private router: Router,
    private bootService: BootService) {}

  canActivate(): Observable<UrlTree>{
    return this.securityService.getAndLoadConnectedUser(false).pipe(
      map(user => {
        const url = this.bootService.getRedirectUrlForUser(user);
        return this.router.createUrlTree([url]);
      })
    );
  }
}
