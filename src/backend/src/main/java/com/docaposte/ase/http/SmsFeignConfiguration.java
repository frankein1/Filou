// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http;

import java.net.InetSocketAddress;
import java.net.Proxy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

import feign.Client;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SmsFeignConfiguration {

    @Value("${app.sms.api-key:}")
    private String apiKey;

    @Value("${app.proxy.host:}")
    private String proxyHost;

    @Value("${app.proxy.port:0}")
    private Integer proxyPort;

    @Value("${app.proxy.enabled:false}")
    private boolean proxyEnabled;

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

    @Bean
    public RequestInterceptor nextCloudAdminInterceptor() {
        return (RequestTemplate template) -> {
            template.header("api-key", apiKey);
            template.header("content-type", MediaType.APPLICATION_JSON);
            template.header("Accept", MediaType.APPLICATION_JSON);
        };
    }
}
