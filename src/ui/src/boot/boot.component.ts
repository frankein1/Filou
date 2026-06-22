// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Location } from "@angular/common";
import { Component, OnInit } from "@angular/core";
import {
  ActivatedRoute,
  NavigationEnd,
  ResolveEnd,
  Router,
  TitleStrategy,
} from "@angular/router";
import { SecurityService } from "src/security/service/oauth-security.service";
import { EnvironmentService } from "./context/environment.service";
import { LoggerService } from "src/app/shared/services/logger.service";
import { filter } from "rxjs";
import { BootService } from "./services/boot-service.service";
import { MatomoService } from "../app/shared/services/matomo.service";

@Component({
  selector: "app-boot",
  template: ` <router-outlet></router-outlet>`,
})
export class BootComponent implements OnInit {
  constructor(
    private securityService: SecurityService,
    private environmentService: EnvironmentService,
    private location: Location,
    private loggerService: LoggerService,
    private router: Router,
    private bootService: BootService,
    private matomoService: MatomoService,
    private titleStrategy: TitleStrategy
  ) {}

  private static storeRedirectURI(uri: string) {
    const redirectUri = BootComponent.getStoredRedirectUri();
    if (uri && !redirectUri) {
      sessionStorage.setItem("redirectTo", uri);
    }
  }

  private static getStoredRedirectUri(): string {
    return sessionStorage.getItem("redirectTo") || "";
  }

  private static clearStoredRedirectUri() {
    sessionStorage.removeItem("redirectTo");
  }

  private static setPortalIdentifier(): void {
    sessionStorage.setItem("portail", "gestionnaire");
  }

  ngOnInit() {
    this.securityService.initializeOauthConfiguration(
      this.environmentService.config.oauth
    );

    this.securityService.onErrorEvents().subscribe((e) => {
      console.error("onErrorEvents" + e);
      this.securityService.logout();
    });

    this.initialiserMatomo();

    this.securityService.onInvalideNonceInState().subscribe(() => {
      this.securityService
        .tryOauth({
          onTokenReceived: () => {
            path = BootComponent.getStoredRedirectUri();
            BootComponent.clearStoredRedirectUri();
          },
        })
        .then(() => {
          this.router.navigateByUrl(this.location.path(true)).then();
        });
    });

    let path = this.location.path(true);
    if (path === "/login") {
      if (this.securityService.isUserAuthenticated()) {
        this.router.navigateByUrl("/").then();
      } else {
        this.securityService.initCodeFlow();
      }
      return;
    }
    if (path === "/error") {
      this.router.navigateByUrl(path).then();
      return;
    }
    const isPostLogin = path === "/post-login";

    this.securityService.onTokenReceived().subscribe(() => {
      this.loggerService.debug("New Keycloak token received ");
    });

    BootComponent.storeRedirectURI(path);
    this.securityService
      .tryOauth({
        onTokenReceived: () => {
          path = BootComponent.getStoredRedirectUri();
          BootComponent.clearStoredRedirectUri();
        },
        disableOAuth2StateCheck: true,
        disableNonceCheck: true,
      })
      .then(() => {
        if (this.securityService.isUserAuthenticated() && isPostLogin) {
          return this.bootService.postLoginProcess();
        }
        return this.router.navigateByUrl(path);
      })
      .catch((error) => {
        // Gérer le cas où la promesse est rejetée
        console.error("Promise was rejected with error:", error);
        return this.router.navigateByUrl("/error");
      });
    BootComponent.setPortalIdentifier();
  }

  private initialiserMatomo() {
    this.router.events
      .pipe(filter((event) => event instanceof NavigationEnd))
      .subscribe((_) => {
        const title = this.titleStrategy.buildTitle(
          this.router.routerState.snapshot
        );
        console.debug("Routing event - tracking page in Matomo " + title);
        this.matomoService.trackPage(title);
      });
      this.matomoService.initMatomo();
  }
}
