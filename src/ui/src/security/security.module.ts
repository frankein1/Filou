// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {AuthGuard} from './service/auth-guard.service';
import {DateTimeProvider, OAuthModule, OAuthService} from 'angular-oauth2-oidc';
import {HttpClient, HttpClientModule} from '@angular/common/http';
import {SecurityService} from 'src/security/service/oauth-security.service';
import {EnvironmentService} from 'src/boot/context/environment.service';
import {DocaOauthSecurityService} from "./service/doca-oauth-security.service";
import {EnvService} from "../app/shared/services/env.service";
import {CookieService} from "ngx-cookie-service";
import { CustomDateTimeProvider } from './service/custom-date-time-provider';
import { UserService } from 'src/app/shared/services/userService';
import { ChildSelectedGuard } from './service/child-selected-guard.service';
import { ProfessionalGuard } from './service/professsional-guard.service';
import { LoggerService } from 'src/app/shared/services/logger.service';
import { Router } from '@angular/router';
import {OrganisationGuard} from "./service/organisation-guard.service";
import {StructureGuard} from "./service/structure-guard.service";
import {MonServiceGuard} from "./service/mon-service-guard.service";
import { PermissionGuard } from './service/permission-guard.service';
import {NavigationService} from "../app/shared/services/navigation.service";


export function securityServiceFactory(
  oauthService: OAuthService,
  environmentService: EnvironmentService,
  httpClient: HttpClient,
  cookieService: CookieService,
  env: EnvService,
  customDateTimeProvider : CustomDateTimeProvider,
  userService : UserService,
  loggerService: LoggerService,
  router: Router,
  navigationService : NavigationService) {
  return new DocaOauthSecurityService(
    customDateTimeProvider,
    oauthService, 
    environmentService, 
    httpClient, 
    cookieService,
    env,
    userService,
    loggerService,
    router,
    navigationService);
}

@NgModule({
  imports: [CommonModule, OAuthModule.forRoot(), HttpClientModule],
  providers: [
    LoggerService,
    DocaOauthSecurityService,
    {
      provide: SecurityService,
      useFactory: securityServiceFactory,
      deps: [OAuthService, EnvironmentService,  HttpClient, CookieService, EnvService, 
        DateTimeProvider, UserService,LoggerService, Router, NavigationService]
    },
    { provide: DateTimeProvider, useClass: CustomDateTimeProvider }
  ]
})
export class SecurityModule {
}
