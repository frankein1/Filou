// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { CommonModule } from "@angular/common";
import { HTTP_INTERCEPTORS, HttpClient } from "@angular/common/http";
import {
  CUSTOM_ELEMENTS_SCHEMA,
  ErrorHandler,
  LOCALE_ID,
  NgModule,
} from "@angular/core";
import { ReactiveFormsModule } from "@angular/forms";
import {
  NgbActiveModal,
  NgbDateParserFormatter,
  NgbModule,
} from "@ng-bootstrap/ng-bootstrap";
import { TranslateLoader, TranslateModule } from "@ngx-translate/core";
import { TranslateHttpLoader } from "@ngx-translate/http-loader";
import { EnvironmentConfig } from "src/boot/context/environment-config";
import { EnvironmentService } from "src/boot/context/environment.service";
import { AuthGuard } from "src/security/service/auth-guard.service";
import { AppRoutingModule } from "./app-routing.module";
import { LayoutModule } from "./layouts/layout.module";
import { EnvServiceProvider } from "./shared/services/env.service.provider";
import { AppHttpInterceptor } from "src/boot/interceptor/http-interceptor.service";
import { NgxSpinnerModule } from "ngx-spinner";
import { registerLocaleData } from "@angular/common";
import localeFr from "@angular/common/locales/fr";
import { CustomDateParserFormatter } from "./shared/utils/CustomDateParserFormatter";
import { GlobalErrorHandler } from "src/boot/error/error.handler";
import { NgIdleModule } from "@ng-idle/core";
import { NgIdleKeepaliveModule } from "@ng-idle/keepalive";
import { AppTitleStrategy } from "src/boot/services/title-strategy.service";
import { TitleStrategy } from "@angular/router";

registerLocaleData(localeFr, "fr");

export function HttpLoaderFactory(http: HttpClient) {
  return new TranslateHttpLoader(
    http,
    "/assets/i18n/",
    ".json?cb=" + new Date().getTime()
  );
}

@NgModule({
  declarations: [],
  imports: [
    AppRoutingModule,
    CommonModule,
    NgbModule,
    TranslateModule.forRoot({
      loader: {
        provide: TranslateLoader,
        useFactory: HttpLoaderFactory,
        deps: [HttpClient],
      },
    }),
    NgxSpinnerModule.forRoot({ type: "ball-spin-clockwise" }),
    AppRoutingModule,
    ReactiveFormsModule,
    LayoutModule,
    NgIdleModule.forRoot(),
    NgIdleKeepaliveModule.forRoot(),
  ],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
  providers: [
    AuthGuard,
    EnvironmentConfig,
    EnvironmentService,
    EnvServiceProvider,
    { provide: TitleStrategy, useClass: AppTitleStrategy },
    { provide: NgbDateParserFormatter, useClass: CustomDateParserFormatter },
    { provide: HTTP_INTERCEPTORS, useClass: AppHttpInterceptor, multi: true },
    { provide: ErrorHandler, useClass: GlobalErrorHandler },
    { provide: LOCALE_ID, useValue: "fr" },
    NgbActiveModal,
  ],
})
export class AppModule {}
