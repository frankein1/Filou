// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.time.Instant;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocketFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.docaposte.ase.http.dto.VaultToken;
import com.fasterxml.jackson.core.JsonProcessingException;

import feign.Client;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.annotation.PostConstruct;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class VaultConfiguration {

    @NonNull
    private RestTemplate restTemplate;

    private String vaultToken;
    private Instant tokenExpiryTime;
    @Value("${app.proxy.host:}")
    private String proxyHost;
    @Value("${app.proxy.port:0}")
    private Integer proxyPort;
    @Value("${app.proxy.enabled:false}")
    private boolean proxyEnabled;
    @Value("${app.vault.client_id:}")
    private String clientId;
    @Value("${app.vault.client_secret:}")
    private String clientSecret;
    @Value("${app.vault.url}")
    private String baseVaultUrl;
    private String tokenUrl;

    @PostConstruct
    public void init() {
        tokenUrl = baseVaultUrl + "/api/token";
    }

    @Bean
    public Client feignVaultClient() {
        SSLSocketFactory sslSocketFactory = (SSLSocketFactory) SSLSocketFactory.getDefault();
        HostnameVerifier hostnameVerifier = HttpsURLConnection.getDefaultHostnameVerifier();

        if (proxyEnabled) {
            Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(proxyHost, proxyPort));
            return new Client.Proxied(sslSocketFactory, hostnameVerifier, proxy);
        } else {
            return new Client.Default(sslSocketFactory, hostnameVerifier);
        }
    }

    private String getToken() throws JsonProcessingException {
        if(vaultToken == null || tokenExpiryTime == null || Instant.now().isAfter(tokenExpiryTime)) {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.set("Authorization", "Bearer");

            // Body parameters
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("client_id", clientId);
            body.add("grant_type", "client_credentials");
            body.add("client_secret", clientSecret);

            // Combine headers and body
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(body, headers);

            // Send the request
            ResponseEntity<VaultToken> response = restTemplate.postForEntity(tokenUrl, requestEntity, VaultToken.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                VaultToken responseBody = response.getBody();
                vaultToken = responseBody.getAccessToken();
                tokenExpiryTime = Instant.now().plusSeconds(responseBody.getExpiresIn());
                return vaultToken;
            } else {
                log.error("Failed to retrieve token: " + response.getStatusCode());
            }
        }
        return vaultToken;
    }

    @Bean
    public RequestInterceptor vaultInterceptor() {
        return (RequestTemplate template) -> {
            String authHeader = null;
            try {
                authHeader = "Bearer " + getToken();
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
            template.header("Authorization", authHeader);
        };
    }
}
