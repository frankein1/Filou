// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Location } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { CookieService } from 'ngx-cookie-service';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { EnvService } from '../app/shared/services/env.service';
import { EnvironmentService } from './context/environment.service';
import { LoggerService } from 'src/app/shared/services/logger.service';
import { ChildService } from 'src/app/child/service/child.service';
import { lastValueFrom } from 'rxjs';
import dayjs from 'dayjs';
import { BootService } from './services/boot-service.service';

@Component({
  selector: 'app-boot',
  template: `
    <router-outlet></router-outlet>`
})

export class BootComponent implements OnInit {

  constructor(
    private securityService: SecurityService,
    private environmentService: EnvironmentService,
    private location: Location,
    private loggerService: LoggerService,
    private router: Router,
    private bootService: BootService
  ) {
  }

  private static storeRedirectURI(uri: string) {
    const redirectUri = BootComponent.getStoredRedirectUri();
    if (uri && !redirectUri) {
      localStorage.setItem('redirectTo', uri);
    }
  }

  private static getStoredRedirectUri(): string {
    return localStorage.getItem('redirectTo') || '';
  }

  private static clearStoredRedirectUri() {
    localStorage.removeItem('redirectTo');
  }

  private static setPortalIdentifier(): void {
    sessionStorage.setItem('portail', 'gestionnaire');
  }

  ngOnInit() {
    this.securityService.initializeOauthConfiguration(this.environmentService.config.oauth);

    this.securityService.onErrorEvents().subscribe((e) => {
      console.error('onErrorEvents' + e);
      this.securityService.logout();
    });

    this.securityService.onInvalideNonceInState().subscribe(() => {
      this.securityService.tryOauth({
        onTokenReceived: () => {
          path = BootComponent.getStoredRedirectUri();
          BootComponent.clearStoredRedirectUri();
        }
      }).then(() => {
        this.router.navigateByUrl(this.location.path(true)).then();
      });
    });

    let path = this.location.path(true);
    if (path === '/error') {
      this.router.navigateByUrl(path).then();
      return;
    }
    const isPostLogin = path === '/post-login';

    this.securityService.onTokenReceived().subscribe(() => {
      this.loggerService.debug("New Keycloak token received ");
    });

    BootComponent.storeRedirectURI(path);
    this.securityService.tryOauth({
      onTokenReceived: () => {
        path = BootComponent.getStoredRedirectUri();
        BootComponent.clearStoredRedirectUri();
      },
      disableOAuth2StateCheck: true,
      disableNonceCheck: true
    })
      .then(() => {
        if (this.securityService.isUserAuthenticated() && isPostLogin) {
          return this.bootService.postLoginProcess();
        }
        return this.router.navigateByUrl(path);
      })
      .catch((error) => {
        // Gérer le cas où la promesse est rejetée
        console.error('Promise was rejected with error:', error);
        return this.router.navigateByUrl("/error");
      });
    BootComponent.setPortalIdentifier();
  }

}
