// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {LoginOptions, OAuthEvent, ValidationHandler} from 'angular-oauth2-oidc';
import {Observable} from 'rxjs';
import { ChildReferent } from 'src/app/child/dto/referent.interface';
import { User } from 'src/app/shared/models/user';
import {OAuthConfig} from 'src/boot/context/oauthConfig';

/*istanbul ignore file*/
export abstract class SecurityService {

  public abstract initializeOauthConfiguration(
    oauthConfig: OAuthConfig,
    tokenValidationHandler?: ValidationHandler
  ): void;

  public abstract onErrorEvents(): Observable<OAuthEvent>;

  public abstract getAccessToken(): string;

  public abstract getAccessTokenExpiration(): number;

  public abstract tryOauth(options?: LoginOptions): Promise<boolean>;

  public abstract getAndLoadConnectedUser(isConnection: boolean): Observable<User>;

  public abstract getConnectedUser(): User;

  public abstract logout(): void;

  public abstract isUserAuthenticated(): boolean;

  public abstract showHeaderMenu(): boolean;

  public abstract initCodeFlow(): void;

  public abstract initLoginFlow(): void;

  public abstract onAccessTokenExpireEvent(): Observable<OAuthEvent>;

  public abstract onInvalideNonceInState(): Observable<OAuthEvent>;

  public abstract onTokenReceived(): Observable<string>;

  public abstract isUrlIgnore(url: string): boolean;

  public abstract isSecurityActive(): boolean;

  public abstract silentRefresh(): void;

  public abstract silentRefreshToken(): void;

  public abstract silentRefreshUserInfo(): void;
  
  public abstract storeUser(user : User): void;

  public abstract clearSecurityUser() : void;

  public abstract hasNextcloudTokenValid() : boolean;
  
  public abstract silentRefreshNextcloudToken() : void;

  public abstract getRefreshTokenExpiration() : number;

  public abstract reloadUser() : Observable<User>;
  

}
