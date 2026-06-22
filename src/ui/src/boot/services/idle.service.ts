// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from '@angular/core';
import { Idle, DEFAULT_INTERRUPTSOURCES } from '@ng-idle/core';
import { Keepalive } from '@ng-idle/keepalive';
import { Subject } from 'rxjs';
import { EnvService } from 'src/app/shared/services/env.service';

@Injectable({
  providedIn: 'root',
})
export class IdleService {
  public onIdleStart$ = new Subject<void>();

  constructor(private idle: Idle, 
    private env: EnvService,
    private keepalive: Keepalive) {
    this.configure();
  }

  private configure(): void {
    this.idle.setIdle(this.env.idleTimeoutSeconds);
    this.idle.setTimeout(0);
    this.idle.setInterrupts(DEFAULT_INTERRUPTSOURCES);

    this.idle.onIdleStart.subscribe(() => {
      console.debug('User logout because inactive for more than idle time');
      this.onIdleStart$.next();
    });


    this.idle.watch();
  }

  public stopWatching(): void {
    this.idle.stop();
  }

  public reset(): void {
    this.idle.watch();
  }
}
