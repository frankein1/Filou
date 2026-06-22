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

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.UserDto;

import feign.Client;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class NextcloudUserConfiguration {

    @Value("${app.proxy.host:}")
    private String proxyHost;

    @Value("${app.proxy.port:0}")
    private Integer proxyPort;

    @Value("${app.proxy.enabled:false}")
    private boolean proxyEnabled;

    @Bean
    public Client feignClientUser() {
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
    public RequestInterceptor nextCloudUserInterceptor() {
        return (RequestTemplate template) -> {
            UserDto userDto = SecurityContext.getUser();
            template.header("Authorization", "Bearer " + userDto.getNextcloudToken());
            template.header("OCS-APIRequest", "true");
            template.header("content-type", MediaType.APPLICATION_JSON);
            template.header("Accept", MediaType.APPLICATION_JSON);
        };
    }
}
