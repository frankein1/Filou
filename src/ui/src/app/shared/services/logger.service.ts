// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from '@angular/core';
import { EnvironmentService } from 'src/boot/context/environment.service';
import { EnvService } from './env.service';

@Injectable({
  providedIn: 'root',
})
export class LoggerService {

constructor(private envService: EnvService) { }

  private isDebugEnabled = this.envService.debugging;

  enableDebug(): void {
    this.isDebugEnabled = true;
    console.log('Debugging enable');
  }

  disableDebug(): void {
    this.isDebugEnabled = false;
    console.log('Debugging disabled');
  }

  debug(message: string, ...optionalParams: any[]): void {
    if (this.isDebugEnabled) {
      console.debug(`[DEBUG] ${message}`, ...optionalParams);
    }
  }

  info(message: string, ...optionalParams: any[]): void {
    console.info(`[INFO] ${message}`, ...optionalParams);
  }

  warn(message: string, ...optionalParams: any[]): void {
    console.warn(`[WARN] ${message}`, ...optionalParams);
  }

  error(message: string, ...optionalParams: any[]): void {
    console.error(`[ERROR] ${message}`, ...optionalParams);
  }
}
