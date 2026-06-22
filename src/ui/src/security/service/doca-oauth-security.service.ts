// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { LoginOptions, OAuthEvent, OAuthService, ValidationHandler } from 'angular-oauth2-oidc';
import { OAuthConfig } from '../../boot/context/oauthConfig';
import { catchError, filter, map, switchMap, tap } from 'rxjs/operators';
import { SecurityService } from './oauth-security.service';
import { Observable, from, lastValueFrom, of, throwError } from 'rxjs';
import { EnvironmentService } from '../../boot/context/environment.service';
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { User } from '../../app/shared/models/user';
import { EnvService } from "../../app/shared/services/env.service";
import { CookieService } from 'ngx-cookie-service';
import { CustomDateTimeProvider } from './custom-date-time-provider';
import { UserService } from 'src/app/shared/services/userService';
import { LoggerService } from 'src/app/shared/services/logger.service';
import { Router } from '@angular/router';
import {NavigationService} from "../../app/shared/services/navigation.service";
import {NavigationEnum} from "../../app/shared/constants/navigation.enum";

@Injectable({
  providedIn: "root",
})
export class DocaOauthSecurityService extends SecurityService {
  private revokeEndpoint: string;
  private flowType: string;
  private clientId: string;

  constructor(
    private customDateTimeProvider: CustomDateTimeProvider,
    private oauthService: OAuthService,
    private environmentService: EnvironmentService,
    private httpClient: HttpClient,
    private cookieService: CookieService,
    private env: EnvService,
    private userService: UserService,
    private loggerService: LoggerService,
    private router: Router,
    private navigationService: NavigationService
  ) {
    super();
  }

  public initializeOauthConfiguration(
    oauthConfig: OAuthConfig,
    tokenValidationHandler?: ValidationHandler
  ) {
    this.flowType = oauthConfig.flowType;
    this.revokeEndpoint = oauthConfig.revokeEndpoint;
    this.clientId = this.env.clientId;
    this.oauthService.configure({
      responseType: oauthConfig.flowType,
      redirectUri: this.env.redirectUri,
      loginUrl: this.env.authorizeEndpoint,
      logoutUrl: this.env.logoutEndpoint,
      userinfoEndpoint: this.env.userInfoEndpoint,
      tokenEndpoint: this.env.tokenEndpoint,
      clientId: this.env.clientId,
      scope: oauthConfig.scope,
      issuer: this.env.issuer,
      postLogoutRedirectUri: this.env.postLogoutRedirectUri,
      useSilentRefresh: false,
      customTokenParameters: ["refresh_expires_in"],
      // ,requestAccessToken: true,
      // oidc: false
    });

    this.oauthService.setStorage(sessionStorage);
    this.oauthService.clearHashAfterLogin = false;
    this.oauthService.setupAutomaticSilentRefresh();
    this.oauthService.customQueryParams =  {
      prompt: 'login'
    }
  }

  public onErrorEvents(): Observable<OAuthEvent> {
    return this.oauthService.events.pipe(
      filter(
        (e) =>
          e.type === "user_profile_load_error" ||
          e.type === "silent_refresh_error" ||
          e.type === "silent_refresh_timeout" ||
          e.type === "token_error" ||
          e.type === "token_validation_error" ||
          e.type === "token_refresh_error"
      )
    );
  }

  public isUrlIgnore(url: string): boolean {
    const urlFind = this.environmentService.config.urlSansAuthentification.find(
      (u) => url.indexOf(u) !== -1
    );
    return urlFind !== undefined;
  }

  public isSecurityActive(): boolean {
    return this.environmentService.config.securityActive;
  }

  public onAccessTokenExpireEvent(): Observable<OAuthEvent> {
    return this.oauthService.events.pipe(
      filter((e) => e.type === "token_expires")
    );
  }

  public onInvalideNonceInState(): Observable<OAuthEvent> {
    return this.oauthService.events.pipe(
      filter((e) => e.type === "invalid_nonce_in_state")
    );
  }

  onTokenReceived(): Observable<string> {
    return new Observable<string>((sub) => {
      this.oauthService.events
        .pipe(filter((e) => e.type === "token_received"))
        .subscribe(() => {
          return sub.next(this.oauthService.getIdToken());
        });
    });
  }

  public async tryOauth(options?: LoginOptions): Promise<boolean> {
    try {
      await lastValueFrom(this.customDateTimeProvider.refreshDecalageDate());
      return this.oauthService.tryLogin(options);
    } catch (error) {
      console.error("Error during OAuth process:", error);
      throw error;
    }
  }

  public initCodeFlow(): void {
    this.oauthService.initCodeFlow(undefined, {
      customQueryParams: {
        prompt: 'login'
      }
    });
  }

  public initLoginFlow(): void {
    this.oauthService.initLoginFlow();
  }

  public getAccessToken(): string {
    return this.oauthService.getAccessToken();
  }

  public getAccessTokenExpiration(): number {
    return this.oauthService.getAccessTokenExpiration();
  }

  public getRefreshTokenExpiration(): number {
    if (sessionStorage.getItem("refresh_expires_in")) {
      const refreshExpiresIn = sessionStorage.getItem("refresh_expires_in");
      const expiresInMilliSeconds = Number(refreshExpiresIn) * 1000;
      const now = this.customDateTimeProvider.now();
      return now + expiresInMilliSeconds;
    }
    return null;
  }

  public getConnectedUser(): User {
    if (sessionStorage.getItem("securityUser")) {
      return JSON.parse(sessionStorage.getItem("securityUser"));
    } else {
      return null;
    }
  }

  public getAndLoadConnectedUser(
    isConnection: boolean = false
  ): Observable<User> {
    if (sessionStorage.getItem("securityUser")) {
      this.loggerService.debug("Load user data from local storage");
      return of(JSON.parse(sessionStorage.getItem("securityUser")));
    } else {
      return this.loadUser(isConnection);
    }
  }

  public isUserAuthenticated(): boolean {
    return (
      this.oauthService.hasValidIdToken() &&
      this.oauthService.hasValidAccessToken()
    );
  }

  public hasNextcloudTokenValid(): boolean {
    const user = this.getConnectedUser();
    const now = this.customDateTimeProvider.now();
    return (
      user &&
      user.nextcloudToken &&
      user.nextcloudTokenExpiresAt &&
      user.nextcloudTokenExpiresAt > now / 1000
    );
  }

  public silentRefreshNextcloudToken() {
    const user = this.getConnectedUser();
    const now = this.customDateTimeProvider.now();
    //If Nextcloud token expires in less than 5 minutes, we refresh it
    if (
      !user ||
      !user.nextcloudTokenExpiresAt ||
      user.nextcloudTokenExpiresAt > now / 1000 - 5 * 60
    ) {
      this.silentRefreshUserInfo();
    }
  }

  public showHeaderMenu(): boolean {
    return !!sessionStorage.getItem("securityUser");
  }

  public silentRefresh(): void {
    this.oauthService
      .refreshToken()
      .then(() => this.loadUser(false))
      .catch((reason) => console.error("Refresh error :", reason));
  }

  public async silentRefreshUserInfo(): Promise<void> {
    this.loggerService.debug("Silen refresh User Info");
    const user = await lastValueFrom(this.getAndLoadConnectedUser(false));
    if (user) {
      this.userService.getUserInfo(false).subscribe({
        next: (userData) => {
          Object.assign(user, userData);
          this.storeUser(user);
          this.loggerService.debug(
            "After refresh Nextcloud token is now " + userData.nextcloudToken
          );
        },
        error: (error) => {
          console.error("Error while refreshing token", error);
          this.logout();
        },
      });
    }
  }

  public clearSecurityUser(): void {
    if (sessionStorage.getItem("securityUser")) {
      sessionStorage.removeItem("securityUser");
    }
  }

  public silentRefreshToken(): void {
    this.oauthService.refreshToken().catch(() => this.logout());
  }

  public buildLogoutUrl(): string {
    const url = new URL(this.env.logoutEndpoint);
    url.searchParams.set("post_logout_redirect_uri", this.env.postLogoutRedirectUri);
    url.searchParams.set("client_id", this.env.clientId);
    return url.toString();
  }

  public logout(): void {
    sessionStorage.removeItem("securityUser");
    sessionStorage.removeItem("childId");
    if (sessionStorage.getItem("id_token")) {
      this.oauthService.logOut();
    } else {
      window.location.href = this.buildLogoutUrl();
    }
  }

  private loadUser(isConnection: boolean): Observable<User> {
    this.loggerService.debug("Really load user data from keycloak and backend");
    return this.userService.getUserInfo(isConnection).pipe(
      tap((user) => {
        this.storeUser(user);
      }),
      catchError((error) => {
        this.loggerService.error("Error while loading user data", error);
        this.navigationService.absoluteNavigateTo(NavigationEnum.ERROR).then();
        throw error;
      })
    );
  }

  reloadUser(): Observable<User> {
    this.clearSecurityUser();
    return this.getAndLoadConnectedUser(false);
  }

  storeUser(user: User) {
    sessionStorage.setItem("securityUser", JSON.stringify(user));
  }
}
