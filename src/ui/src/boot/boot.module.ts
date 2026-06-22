// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { APP_INITIALIZER, NgModule } from '@angular/core';
import { BrowserModule, Title } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { CookieService } from 'ngx-cookie-service';
import { AppModule } from '../app/app.module';
import { environment } from '../environments/environment';
import { SecurityModule } from '../security/security.module';
import { BootComponent } from './boot.component';
import { routing } from './boot.route';
import { EnvironmentConfig } from './context/environment-config';
import { EnvironmentService } from './context/environment.service';
import { HttpBackendClient } from './services/http-backend-client';
import { BackgroundTaskService } from './services/background-task.service';
import { MatomoService } from 'src/app/shared/services/matomo.service';

@NgModule({
  declarations: [
    BootComponent
  ],
  imports: [
    BrowserModule,
    routing,
    AppModule,
    BrowserAnimationsModule,
    SecurityModule
  ],
  providers: [
    CookieService,
    EnvironmentConfig,
    EnvironmentService,
    HttpBackendClient,
    MatomoService,
    BackgroundTaskService,
    Title,
    {
      provide: APP_INITIALIZER,
      useFactory: (config: EnvironmentService) => () => config.load(environment),
      deps: [EnvironmentService, BackgroundTaskService],
      multi: true
    }
  ],
  bootstrap: [BootComponent]
})
export class BootModule {

}
