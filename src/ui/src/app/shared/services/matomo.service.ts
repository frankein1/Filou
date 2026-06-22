// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable, inject } from "@angular/core";
import { throwError } from "rxjs";
import { EnvService } from "./env.service";
import { User } from "../models/user";
import { SecurityService } from "../../../security/service/oauth-security.service";

declare let window;

@Injectable({
  providedIn: "root",
})
export class MatomoService {
  private isLoaded = false;
  constructor(
    private env: EnvService,
    private securityService: SecurityService
  ) {}

  hashCode(s: string): number {
    return s.split("").reduce((a, b) => {
      a = (a << 5) - a + b.charCodeAt(0);
      return a & a;
    }, 0);
  }

  initMatomo() {
    if (this.isLoaded || !this.env.matomoIsActive) {
      return;
    }

    window._paq = window._paq || [];

    // Configuration AVANT chargement du script
    window._paq.push([
      "setTrackerUrl",
      this.env.matomoTrackerUrl + "matomo.php",
    ]);
    window._paq.push(["setSiteId", this.env.matomoSiteId]);

    const script = document.createElement("script");
    script.type = "text/javascript";
    script.async = true;
    script.src = this.env.matomoTrackerUrl + "matomo.js";

    script.onload = () => {
      this.isLoaded = true;
    };

    document.head.appendChild(script);
  }

  trackPage(title?: string) {
    if (!this.env.matomoIsActive) {
      return;
    }
    const pageUrl = window.location.href.split("?")[0];
    console.debug("Matomo tracking page: " + pageUrl + " title: " + title);
    (window as any)._paq.push(["setCustomUrl", pageUrl]);
    (window as any)._paq.push(["setDocumentTitle", title]);
    const user = this.securityService.getConnectedUser();
    if (user) {
      (window as any)._paq.push([
        "setUserId",
        this.hashCode(String(user.idUser)).toString(),
      ]);
    }
    (window as any)._paq.push(["trackPageView"]);
  }
}
