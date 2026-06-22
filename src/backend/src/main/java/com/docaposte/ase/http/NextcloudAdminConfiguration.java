// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.ByteArrayEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

import feign.Client;
import feign.Request;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import feign.Response;
import jakarta.annotation.PostConstruct;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NextcloudAdminConfiguration {

    @Value("${app.nextcloud.user}")
    private String username;

    @Value("${app.nextcloud.extra-users:}")
    private String[] extraUsers;

    @Value("${app.nextcloud.password}")
    private String password;

    @Value("${app.proxy.host:}")
    private String proxyHost;

    @Value("${app.proxy.port:0}")
    private Integer proxyPort;

    @Value("${app.proxy.enabled:false}")
    private boolean proxyEnabled;

    /**
     * List of admin usernames. A random account is picked for each request.
     */
    private String[] adminUsers;

    private final Random random = new Random();

    /**
     * Shared HTTP client with connection pooling.
     * Reusing TLS connections avoids the costly handshake on every request.
     */
    private CloseableHttpClient httpClient;

    @PostConstruct
    public void init() {
        // Admin account list
        adminUsers = (extraUsers != null && extraUsers.length > 0) ? extraUsers : new String[]{username};
        log.info("NextcloudAdmin client configured with {} admin account(s) : {}", adminUsers.length, Arrays.asList(adminUsers));

        // Pooled HTTP client — one shared instance, keep-alive connections reused across requests
        var connManager = PoolingHttpClientConnectionManagerBuilder.create()
                .setMaxConnTotal(200)
                .setMaxConnPerRoute(100)
                .setDefaultConnectionConfig(ConnectionConfig.custom()
                        .setConnectTimeout(Timeout.ofSeconds(10))
                        .setSocketTimeout(Timeout.ofSeconds(60))
                        .build())
                .build();

        var defaultRequestConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(Timeout.ofSeconds(30))
                .setResponseTimeout(Timeout.ofSeconds(60))
                .build();

        var builder = HttpClients.custom()
                .setConnectionManager(connManager)
                .evictExpiredConnections()
                .setDefaultRequestConfig(defaultRequestConfig)
                .evictIdleConnections(TimeValue.ofMinutes(3))
                .disableAutomaticRetries();

        if (proxyEnabled) {
            builder.setProxy(new org.apache.hc.core5.http.HttpHost(proxyHost, proxyPort));
        }

        httpClient = builder.build();
        log.info("Nextcloud HTTP connection pool initialized (maxTotal=200, maxPerRoute=100)");
    }

    @Bean
    public Client feignClientAdmin() {
        return (feignRequest, options) -> {
            String user = adminUsers[random.nextInt(adminUsers.length)];
            String authHeader = "Basic " + Base64.getEncoder()
                    .encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));

            // Build Apache HC5 request
            HttpUriRequestBase hcRequest = new HttpUriRequestBase(
                    feignRequest.httpMethod().name(),
                    URI.create(feignRequest.url()));

            // Copy Feign headers — skip transport headers managed by HC5 (Content-Length, Transfer-Encoding)
            // to avoid "Content-Length header already present" ProtocolException
            feignRequest.headers().forEach((name, values) -> {
                if (!name.equalsIgnoreCase("Content-Length") && !name.equalsIgnoreCase("Transfer-Encoding")) {
                    values.forEach(v -> hcRequest.addHeader(name, v));
                }
            });

            // Inject / overwrite Authorization with the borrowed admin account
            hcRequest.setHeader("Authorization", authHeader);

            // Body
            if (feignRequest.body() != null) {
                String ct = feignRequest.headers().getOrDefault(
                        "content-type", List.of("application/json")).iterator().next();
                hcRequest.setEntity(new ByteArrayEntity(feignRequest.body(), ContentType.parse(ct)));
            }

            long start = System.currentTimeMillis();
            try (var hcResponse = httpClient.execute(hcRequest)) {
                long elapsed = System.currentTimeMillis() - start;
                log.debug("NextcloudAdmin [{}] {} {} → {}.{}s",
                        user, feignRequest.httpMethod(), feignRequest.url(),
                        elapsed / 1000, String.format("%03d", elapsed % 1000));

                // Convert HC5 response → Feign Response
                int status = hcResponse.getCode();
                Map<String, Collection<String>> respHeaders = new HashMap<>();
                for (var h : hcResponse.getHeaders()) {
                    respHeaders.computeIfAbsent(h.getName(), k -> new ArrayList<>()).add(h.getValue());
                }
                byte[] body = hcResponse.getEntity() != null
                        ? EntityUtils.toByteArray(hcResponse.getEntity()) : null;

                return Response.builder()
                        .status(status)
                        .headers(respHeaders)
                        .body(body)
                        .request(feignRequest)
                        .build();
            }
        };
    }

    @Bean
    public RequestInterceptor nextCloudAdminInterceptor() {
        // Authorization is injected by the Client above — this interceptor only sets static OCS headers
        return (RequestTemplate template) -> {
            template.header("OCS-APIRequest", "true");
            template.header("content-type", MediaType.APPLICATION_JSON);
            template.header("Accept", MediaType.APPLICATION_JSON);
        };
    }
}
