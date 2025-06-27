// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {OAuthConfig} from './oauthConfig';
import {Injectable} from '@angular/core';

@Injectable()
export class EnvironmentConfig {
  apiUrl: string;
  backendTimeout = 2000;
  securityActive: boolean;
  oauth: OAuthConfig;
  key: string;
  secret: string;
  urlSansAuthentification: string [];
}
