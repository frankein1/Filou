(function (window) {
  window.__env = window.__env || {};

  // API url
  window.__env.apiUrl = 'http://localhost:8080/api/v1';
  window.__env.debugging = true;
  window.__env.issuer = 'https://localhost:8888/auth/realms/ASE';
  window.__env.redirectUri = 'http://localhost:4200/#/post-login';
  window.__env.authorizeEndpoint = 'https://localhost:8888/auth/realms/ASE/protocol/openid-connect/auth';
  window.__env.tokenEndpoint = 'https://localhost:8888/auth/realms/ASE/protocol/openid-connect/token';
  window.__env.revokeEndpoint = 'https://localhost:8888/auth/realms/ASE/protocol/openid-connect/revoke';
  window.__env.logoutEndpoint = 'https://localhost:8888/auth/realms/ASE/protocol/openid-connect/logout';
  window.__env.userInfoEndpoint = 'https://localhost:8888/auth/realms/ASE/protocol/openid-connect/userinfo';
  window.__env.postLogoutRedirectUri = 'http://localhost:4200/#/';
  window.__env.idleTimeoutSeconds = 15*60;
  window.__env.useRecaptcha = true;
  window.__env.clientId = 'client-ui';
  window.__env.domain = 'localhost';
  window.__env.uiVersion = '0.0.0 - LOCAL';
  window.__env.backendVersion = '0.0.0 - LOCAL';
  window.__env.matomoIsActive = false;
  window.__env.matomoTrackerUrl = '';
  window.__env.matomoSiteId = '3';
  
}
(window));
