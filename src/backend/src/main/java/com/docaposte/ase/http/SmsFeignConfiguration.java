// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http;

import java.net.InetSocketAddress;
import java.net.Proxy;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocketFactory;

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
        SSLSocketFactory sslSocketFactory = (SSLSocketFactory) SSLSocketFactory.getDefault();
        HostnameVerifier hostnameVerifier = HttpsURLConnection.getDefaultHostnameVerifier();

        if (proxyEnabled) {
            Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(proxyHost, proxyPort));
            return new Client.Proxied(sslSocketFactory, hostnameVerifier, proxy);
        } else {
            return new Client.Default(sslSocketFactory, hostnameVerifier);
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
