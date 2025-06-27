// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable, OnDestroy } from '@angular/core';
import { interval, Subscription } from 'rxjs';
import { LoggerService } from 'src/app/shared/services/logger.service';
import { SecurityService } from 'src/security/service/oauth-security.service';

@Injectable({
  providedIn: 'root'
})
export class BackgroundTaskService implements OnDestroy {
  private intervalSubscription: Subscription;
  static NEXTCLOUD_TOKEN_REFRESH_INTERVAL = 5 * 60 * 1000;

  constructor(private securityService: SecurityService,
    private loggerService : LoggerService
  ) {
    this.startBackgroundTask();
  }

  startBackgroundTask(): void {
    this.intervalSubscription = interval(BackgroundTaskService.NEXTCLOUD_TOKEN_REFRESH_INTERVAL).subscribe(() => {
      this.securityService.silentRefreshNextcloudToken();
    });
  }

  ngOnDestroy(): void {
    if (this.intervalSubscription) {
      this.intervalSubscription.unsubscribe();
    }
  }

}