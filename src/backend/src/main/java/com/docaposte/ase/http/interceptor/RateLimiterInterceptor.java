// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http.interceptor;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.google.common.util.concurrent.RateLimiter;

import jakarta.annotation.PostConstruct;
import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;

@Component
public class RateLimiterInterceptor implements ClientRequestFilter {

    @Value("${app.keycloak.max-request-per-sec}")
    Integer threadPoolSize;
    RateLimiter rateLimiter;

    @PostConstruct
    public void init() {
        rateLimiter = RateLimiter.create(threadPoolSize);
    }

    @Override
    public void filter(ClientRequestContext requestContext) throws IOException {
        rateLimiter.acquire();
    }
}
