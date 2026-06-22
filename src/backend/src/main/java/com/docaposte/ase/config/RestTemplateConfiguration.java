// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.config;

import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.routing.DefaultProxyRoutePlanner;
import org.apache.hc.core5.http.HttpHost;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class RestTemplateConfiguration {

    @Value("${app.sms.api-key:}")
    private String apiKey;

    @Value("${app.proxy.host:}")
    private String proxyHost;

    @Value("${app.proxy.port:0}")
    private Integer proxyPort;

    @Value("${app.proxy.enabled:false}")
    private boolean proxyEnabled;
    
    @Bean
    public RestTemplate restTemplate() {
        HttpClientBuilder httpBuilder = HttpClients.custom();
        
        if (proxyEnabled) {
            HttpHost proxy = new HttpHost(proxyHost, proxyPort);
            httpBuilder = httpBuilder.setRoutePlanner(new DefaultProxyRoutePlanner(proxy));
        }

        return new RestTemplate(new HttpComponentsClientHttpRequestFactory(httpBuilder.build()));
    }

}
