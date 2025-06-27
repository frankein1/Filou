// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from '@angular/core';
import { EnvironmentConfig } from './environment-config';

declare let require: any;

@Injectable()
export class EnvironmentService {
  public config: EnvironmentConfig;
  environment: any;

  load(env?) {
    this.environment = env;
    return new Promise((resolve) => {
      this.config = require('./context.json');
      resolve(true);
    }).catch(err => console.error(err));
  }
}
