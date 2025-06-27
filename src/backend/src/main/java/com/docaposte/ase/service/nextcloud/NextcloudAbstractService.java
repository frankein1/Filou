// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.nextcloud;

import java.net.InetSocketAddress;
import java.net.ProxySelector;

import org.apache.commons.lang3.StringUtils;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Value;

import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.dto.nextcloud.NextcloudTokenDto;
import com.docaposte.ase.exceptions.GenericException;
import com.docaposte.ase.http.NextcloudAdminClient;
import com.docaposte.ase.nextcloud.NextcloudChildContext;
import com.docaposte.ase.nextcloud.NextcloudUserContext;
import com.docaposte.ase.repository.UserRepository;
import com.github.sardine.Sardine;
import com.github.sardine.impl.SardineImpl;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public abstract class NextcloudAbstractService {

    protected static final String REMOTE_DAV_FILE = "/remote.php/dav/files/";

    protected final NextcloudAdminClient nextcloudClient;
    protected final UserRepository userRepository;

    @Value("${app.proxy.host:}")
    protected String proxyHost;
    @Value("${app.proxy.port:0}")
    protected Integer proxyPort;
    @Value("${app.proxy.enabled:false}")
    protected boolean proxyEnabled;
    @Value("${app.nextcloud.user}")
    protected String nextcloudUser;
    @Value("${app.nextcloud.password}")
    protected String nextcloudPassword;
    @Value("${app.nextcloud.url}")
    protected String nextcloudUrl;
    protected Sardine sardineAdmin = null;
    @Value("${app.nextcloud.extra-users:}")
    protected String[] extraUsers;

    @PostConstruct
    public void init() {
        if (proxyEnabled) {
            sardineAdmin = new SardineImpl(nextcloudUser, nextcloudPassword, ProxySelector.of(new InetSocketAddress(proxyHost, proxyPort)));
        } else {
            sardineAdmin = new SardineImpl(nextcloudUser, nextcloudPassword);
        }
    }

    protected Sardine createSardineForUser(UserDto user) {
        if (StringUtils.isBlank(user.getNextcloudToken())) {
            throw new GenericException("The nextcloud token should not be null");
        }
        return new SardineImpl(user.getNextcloudToken());
    }

    protected Sardine getSardine(NextcloudChildContext context) {
        if (context.getUser() != null && context.getUser().getNextcloudId() != null) {
            return createSardineForUser(context.getUser());
        } else {
            return sardineAdmin;
        }
    }

    protected Sardine getSardine(NextcloudUserContext context) {
        if (context.getUser() != null && context.getUser().getNextcloudId() != null) {
            return createSardineForUser(context.getUser());
        } else {
            return sardineAdmin;
        }
    }

    protected String getNextcloudId(NextcloudChildContext context) {
        if (context.getUser() != null && context.getUser().getNextcloudId() != null) {
            return context.getUser().getNextcloudId();
        } else {
            return nextcloudUser;
        }
    }

    public String getAdminUser() {
        return nextcloudUser;
    }

    public NextcloudTokenDto getTokenFromKeycloakToken(String keycloakToken, String nextcloudId) {
        try {
            String result = nextcloudClient.getToken(keycloakToken, nextcloudId);
            JSONObject responseGroup = (JSONObject) new JSONParser().parse(result);
            JSONObject ocs = (JSONObject) responseGroup.get("ocs");
            JSONObject data = (JSONObject) ocs.get("data");
            String token = (String) data.get("access_token");
            Long expiresAt = (Long) data.get("expires_at");
            return new NextcloudTokenDto(token, expiresAt);
        } catch (ParseException e) {
            log.error("Error while getting Nextcloud token", e);
        }
        return null;
    }

}
