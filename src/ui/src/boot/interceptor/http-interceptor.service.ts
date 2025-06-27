// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpEvent, HttpHandler, HttpHeaders, HttpInterceptor, HttpRequest } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { StatusCodes } from 'http-status-codes';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ErrorService } from 'src/app/shared/services/error.service';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { EnvService } from '../../app/shared/services/env.service';
import { EnvironmentService } from '../context/environment.service';
import { ChildService } from 'src/app/child/service/child.service';

@Injectable()
export class AppHttpInterceptor implements HttpInterceptor {

  private readonly clientId;
  private readonly clientSecret;
  private readonly key;
  private readonly secret;

  constructor(private route: Router,
    private errorService: ErrorService,
    private environmentService: EnvironmentService,
    private securityService: SecurityService,
    private childService: ChildService,
    private env: EnvService) {
    this.clientId = this.env.clientId;
    this.clientSecret = this.environmentService.config.oauth.clientSecret;
    this.key = this.environmentService.config.key;
    this.secret = this.environmentService.config.secret;
  }


  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    req = req.clone({
      url: req.url,
      headers: this.getRequestHeaders(req.headers, req.url)
    });
    return next.handle(req).pipe(catchError((err: any) => this.handleErrors(err)));
  }

  private getRequestHeaders(headers: HttpHeaders, url: string): HttpHeaders {
    headers = headers || new HttpHeaders();

    //Do not send headers to Keycloak
    if (url.indexOf('openid-connect') === -1) {
      headers = headers.set('UI-Version', this.env.uiVersion);
      headers = headers.set('User-Time', Date.now().toString());
      
      if (url.indexOf('/auth/date') === -1 && !this.securityService.isUrlIgnore(url)) {
        headers.append('X-Requested-With', 'XMLHttpRequest');
        if (this.securityService.getAccessToken()) {
          headers = headers.set('Authorization', 'Bearer ' + this.securityService.getAccessToken());
        }
        if (this.securityService.getAccessTokenExpiration()) {
          headers = headers.set('Access-Token-Expiration', this.securityService.getAccessTokenExpiration().toString());
        }
        if (this.securityService.getRefreshTokenExpiration()) {
          headers = headers.set('Refresh-Token-Expiration', this.securityService.getRefreshTokenExpiration().toString());
        }
        const user = this.securityService.getConnectedUser();
        if (user) {
          if (user.nextcloudToken) {
            headers = headers.set('Nextcloud-Token', user.nextcloudToken);
          }
          if (user.nextcloudTokenExpiresAt) {
            headers = headers.set('Nextcloud-Token-Expiration', (user.nextcloudTokenExpiresAt*1000).toString());
          }
        }
        const childId = this.childService.getSelectedChidId();
        if (childId) {
          headers = headers.set('Child-Id', childId.toString());
        }
      } 
      if (!headers.has('Content-Type') && (url.indexOf('/upload') === -1)) {
        headers = headers.set('Content-Type', 'application/json');
      }
    }
    return headers;
  }

  private handleErrors(err) {
    if (err.status === StatusCodes.UNAUTHORIZED || err.status === StatusCodes.INTERNAL_SERVER_ERROR) {
      this.route.navigateByUrl('/error').then();
    }
    return throwError(err);
  }
}
