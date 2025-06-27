// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.config;
import java.io.IOException;
import java.time.Instant;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.docaposte.ase.config.security.SecurityUserDto;
import com.docaposte.ase.entity.TrackingRequest;
import com.docaposte.ase.service.TrackingRequestService;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Profile("debug-request")
public class TrackingRequestFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(TrackingRequestFilter.class);
    private static final String HEADER_UI_VERSION = "UI-Version";
    private static final String HEADER_USER_TIME = "User-Time";
    private static final String HEADER_ACCESS_EXPIRATION = "Access-Token-Expiration";
    private static final String HEADER_NEXTCLOUD_EXPIRATION = "Nextcloud-Token-Expiration";
    private static final String HEADER_REFRESH_EXPIRATION = "Refresh-Token-Expiration";

    private final TrackingRequestService requestInfoService;

    @Value("${app.debug-request.ignored-uri-list:}")
    private List<String> ignoredUriList;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        if (isUriIgnored(httpRequest)) {
            //Do not do anything
            chain.doFilter(request, response);

        } else {
            Long userId = null;
            long startTime = System.currentTimeMillis();
            try {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (authentication != null && authentication instanceof SecurityUserDto securityUserDto && securityUserDto.getUserDto() != null) {
                    userId = securityUserDto.getUserDto().getIdUser();
                }
            } catch (Exception e) {
                logger.error("Error saving request ingo request", e);
            }
            try {
                chain.doFilter(request, response);
            } finally {
                try {
                    long duration = System.currentTimeMillis() - startTime;
                    TrackingRequest requestInfo = TrackingRequest.builder()
                            .creationDate(Instant.now())
                            .durationMs(duration)
                            .userId(userId)
                            .uri(httpRequest.getRequestURI())
                            .responseCode(httpResponse.getStatus())
                            .uiVersion(httpRequest.getHeader(HEADER_UI_VERSION))
                            .userTime(timestampToInstant(httpRequest.getHeader(HEADER_USER_TIME)))
                            .accessTokenExpirationDate(timestampToInstant(httpRequest.getHeader(HEADER_ACCESS_EXPIRATION)))
                            .nextcloudTokenExpirationDate(timestampToInstant(httpRequest.getHeader(HEADER_NEXTCLOUD_EXPIRATION)))
                            .refreshTokenExpirationDate(timestampToInstant(httpRequest.getHeader(HEADER_REFRESH_EXPIRATION)))
                            .build();
                    requestInfoService.save(requestInfo);
                } catch (Exception e) {
                    logger.error("Error saving request ingo request", e);
                }
            }

        }
    }

    private boolean isUriIgnored(HttpServletRequest httpRequest) {
        return ignoredUriList != null &&
                ignoredUriList
                    .stream()
                    .anyMatch(uri -> StringUtils.contains(httpRequest.getRequestURI(), uri));
    }

    private Instant timestampToInstant(String timestamp) {
        if (timestamp == null) {
            return null;
        }
        return Instant.ofEpochMilli(Long.parseLong(timestamp));
    }
}
