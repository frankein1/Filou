// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Random;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

import feign.Client;
import feign.RequestInterceptor;
import feign.RequestTemplate;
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

    Random random = new Random();

    @Bean
    public Client feignClientAdmin() {
        if (proxyEnabled) {
            return new Client.Proxied(null, null,
                    new Proxy(Proxy.Type.HTTP,
                            new InetSocketAddress(proxyHost, proxyPort)));
        } else {
            return new Client.Default(null, null);
        }
    }

    @PostConstruct
    public void init() {
        if (extraUsers != null && extraUsers.length > 0) {
            log.info("NextcloudAdmin client configured with extra admin users : " + Arrays.asList(extraUsers));
        }
    }

    @Bean
    public RequestInterceptor nextCloudAdminInterceptor() {
        return (RequestTemplate template) -> {
            String user = username;
            if (extraUsers != null && extraUsers.length > 0) {
                user = extraUsers[random.nextInt(extraUsers.length)];
            }
            String auth = user + ":" + password;
            byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.UTF_8));
            String authHeader = "Basic " + new String(encodedAuth);
            template.header("Authorization", authHeader);
            template.header("OCS-APIRequest", "true");
            template.header("content-type", MediaType.APPLICATION_JSON);
            template.header("Accept", MediaType.APPLICATION_JSON);
        };
    }
}
