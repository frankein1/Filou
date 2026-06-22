// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.nextcloud;

import java.net.InetSocketAddress;
import java.net.ProxySelector;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import com.github.sardine.Sardine;
import com.github.sardine.impl.SardineImpl;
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
import com.docaposte.ase.CustomSardineImpl;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public abstract class NextcloudAbstractService {

    protected static final String REMOTE_DAV_FILE = "/remote.php/dav/files/";

    protected final NextcloudAdminClient nextcloudAdminClient;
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
    @Value("${app.nextcloud.extra-users:}")
    protected String[] extraUsers;

    /**
     * Pool of Sardine instances keyed by admin username.
     * Populated at startup with one entry per extraUser (or the default nextcloudUser if none configured).
     * getSardineAdmin() picks a random entry and, for context-based calls, stores
     * the chosen username on the context so callers can build matching WebDAV URLs.
     */
    private Map<String, Sardine> sardinePool;
    private List<String> sardineKeys; // ordered key list for O(1) random access
    private final Random random = new Random();

    /**
     * Cache of Sardine instances keyed by user Bearer token.
     * Entries expire 5 minutes after last access to avoid holding stale tokens indefinitely.
     */
    private final Cache<String, Sardine> userSardineCache = Caffeine.newBuilder()
            .expireAfterAccess(5, TimeUnit.MINUTES)
            .maximumSize(500)
            .build();

    @PostConstruct
    public void init() {
        String[] allUsers = (extraUsers != null && extraUsers.length > 0)
                ? extraUsers
                : new String[]{nextcloudUser};

        sardinePool = new LinkedHashMap<>(allUsers.length);
        for (String user : allUsers) {
            sardinePool.put(user, buildSardine(user, nextcloudPassword));
        }
        sardineKeys = new ArrayList<>(sardinePool.keySet());
        log.info("Sardine admin pool initialised with {} account(s) : {}", sardinePool.size(), sardineKeys);
    }

    private Sardine buildSardine(String user, String password) {
        CustomSardineImpl sardine;
        if (proxyEnabled) {
            sardine = new CustomSardineImpl(user, password, ProxySelector.of(new InetSocketAddress(proxyHost, proxyPort)));
        } else {
            sardine = new CustomSardineImpl(user, password);
        }
        // Enable preemptive Basic authentication to avoid the 401‑challenge round trip on every request.
        // Without this, each WebDAV call does 2 HTTP round trips instead of 1.
        try {
            sardine.enablePreemptiveAuthentication(new java.net.URL(nextcloudUrl));
        } catch (java.net.MalformedURLException e) {
            log.warn("Could not enable preemptive authentication — nextcloudUrl may be invalid: {}", nextcloudUrl);
        }
        return sardine;
    }

    private Sardine randomSardine() {
        return sardinePool.get(sardineKeys.get(random.nextInt(sardineKeys.size())));
    }

    private String randomAdminUsername() {
        return sardineKeys.get(random.nextInt(sardineKeys.size()));
    }

    protected Sardine createSardineForUser(UserDto user) {
        if (StringUtils.isBlank(user.getNextcloudToken())) {
            throw new GenericException("The nextcloud token should not be null");
        }
        // Reuse cached instance for same token to avoid rebuilding HttpClient on every call
        return userSardineCache.get(user.getNextcloudToken(), token -> new SardineImpl(token));
    }

    /**
     * Picks a random admin Sardine from the pool and stores the matching username on the context,
     * so callers can use context.getNextcloudUser() to build the correct WebDAV URL.
     */
    protected Sardine getSardineAdmin(NextcloudChildContext context) {
        String username = randomAdminUsername();
        context.setNextcloudUser(username);
        return sardinePool.get(username);
    }

    /**
     * Returns a random Sardine admin instance from the pool.
     */
    protected Sardine getSardineAdmin() {
        return randomSardine();
    }

    protected Sardine getSardine(NextcloudChildContext context) {
        if (context.getUser() != null && context.getUser().getNextcloudId() != null) {
            return createSardineForUser(context.getUser());
        } else {
            return getSardineAdmin(context);
        }
    }

    protected Sardine getSardine(NextcloudUserContext context) {
        if (context.getUser() != null && context.getUser().getNextcloudId() != null) {
            return createSardineForUser(context.getUser());
        } else {
            return getSardineAdmin();
        }
    }

    protected String getNextcloudId(NextcloudChildContext context) {
        if (context.getUser() != null && context.getUser().getNextcloudId() != null) {
            return context.getUser().getNextcloudId();
        } else if (context.getNextcloudUser() != null) {
            return context.getNextcloudUser();
        } else {
            return nextcloudUser;
        }
    }

    public String getAdminUser() {
        return nextcloudUser;
    }

    public NextcloudTokenDto getTokenFromKeycloakToken(String keycloakToken, String nextcloudId) {
        try {
            String result = nextcloudAdminClient.getToken(keycloakToken, nextcloudId);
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
