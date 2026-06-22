// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from "@angular/core";

@Injectable({
  providedIn: 'root'
})
export class EnvService {

  // The values that are defined here are the default values that can
  // be overridden by env.js

  // API url
  public apiUrl = 'http://localhost:8080/api/v1';
  public debugging = true;
  public issuer = 'https://localhost:8088/realms/ase';
  public redirectUri = 'http://localhost:4200/#/';
  public authorizeEndpoint = 'https://localhost:8088/realms/ase/protocol/openid-connect/auth';
  public tokenEndpoint = 'https://localhost:8088/realms/ase/protocol/openid-connect/token';
  public revokeEndpoint = 'https://localhost:8088/realms/ase/protocol/openid-connect/revoke';
  public logoutEndpoint = 'https://localhost:8088/realms/ase/protocol/openid-connect/logout';
  public userInfoEndpoint = 'https://localhost:8088/realms/ase/protocol/openid-connect/userinfo';
  public postLogoutRedirectUri = 'http://localhost:4200/#/';
  public useRecaptcha = true;
  public fichesPratiques = '';
  public ressourcesGenerales = '';
  public clientId = 'ase-app';
  public domain = 'localhost';
  public uiVersion = '0.0.0 - LOCAL';
  public backendVersion = '0.0.0 - LOCAL';
  public idleTimeoutSeconds = 15*60;
  public matomoIsActive = false;
  public matomoTrackerUrl = 'https://matomo.common.doca-easi.fr/';
  public matomoSiteId = '3';
}