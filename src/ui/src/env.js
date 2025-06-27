// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

(function (window) {
  window.__env = window.__env || {};

  // API url
  window.__env.apiUrl = 'http://localhost:8080/api/v1';
  window.__env.debugging = true;
  window.__env.issuer = 'http://localhost:9000/realms/USERS';
  window.__env.redirectUri = 'http://localhost:4200/#/post-login';
  window.__env.authorizeEndpoint = 'http://localhost:9000/realms/USERS/protocol/openid-connect/auth';
  window.__env.tokenEndpoint = 'http://localhost:9000/realms/USERS/protocol/openid-connect/token';
  window.__env.revokeEndpoint = 'http://localhost:9000/realms/USERS/protocol/openid-connect/revoke';
  window.__env.logoutEndpoint = 'http://localhost:9000/realms/USERS/protocol/openid-connect/logout';
  window.__env.userInfoEndpoint = 'http://localhost:9000/realms/USERS/protocol/openid-connect/userinfo';
  window.__env.postLogoutRedirectUri = 'http://localhost:4200/#/';
  window.__env.useRecaptcha = true;
  window.__env.clientId = 'client-app';
  window.__env.domain = 'localhost';
  window.__env.uiVersion = '0.0.0 - LOCAL';
  window.__env.backendVersion = '0.0.0 - LOCAL';
}
(window));
