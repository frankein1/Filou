// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase;

import com.github.sardine.impl.SardineImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.HttpResponseException;
import org.apache.http.client.ResponseHandler;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.config.Registry;
import org.apache.http.conn.HttpClientConnectionManager;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;

import java.io.IOException;
import java.net.ProxySelector;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Custom Sardine implementation that fixes performance issues with the default SardineImpl:
 * <ul>
 *   <li>Increases the HTTP connection pool limits (default is only 2 per route)</li>
 *   <li>Fixes a thread-safety issue: the default SardineImpl writes USER_TOKEN back to
 *       the shared HttpClientContext in a finally block, causing race conditions when
 *       the same instance is used concurrently from multiple threads (admin pool use case).</li>
 * </ul>
 * Preemptive Basic authentication should be enabled after construction via
 * {@link #enablePreemptiveAuthentication(String)} to avoid the 401-challenge round trip
 * on every request.
 */
@Slf4j
public class CustomSardineImpl extends SardineImpl {

    private static final Logger sardineLog = Logger.getLogger(CustomSardineImpl.class.getName());

    /** Maximum total connections across all routes. */
    private static final int MAX_TOTAL_CONNECTIONS = 50;

    /** Maximum connections per single route (= per Nextcloud host). */
    private static final int MAX_CONNECTIONS_PER_ROUTE = 20;

    public CustomSardineImpl(String username, String password) {
        super(username, password);
    }

    public CustomSardineImpl(String bearerToken) {
        super(bearerToken);
    }

    public CustomSardineImpl(String username, String password, ProxySelector selector) {
        super(username, password, selector);
    }

    /**
     * Overrides the default connection manager to raise the per-route and total limits.
     * The default PoolingHttpClientConnectionManager uses maxPerRoute=2, maxTotal=20,
     * which causes severe queuing under concurrent load.
     */
    @Override
    protected HttpClientConnectionManager createDefaultConnectionManager(
            Registry<ConnectionSocketFactory> schemeRegistry) {
        PoolingHttpClientConnectionManager cm = new PoolingHttpClientConnectionManager(schemeRegistry);
        cm.setMaxTotal(MAX_TOTAL_CONNECTIONS);
        cm.setDefaultMaxPerRoute(MAX_CONNECTIONS_PER_ROUTE);
        return cm;
    }

    /**
     * Thread-safe execute: does NOT write USER_TOKEN back to the shared HttpClientContext.
     * <p>
     * The default SardineImpl.execute() has a finally block that writes the USER_TOKEN
     * from the per-request child context back to the shared parent context. When multiple
     * threads share the same SardineImpl instance (as in the admin pool), this is a race
     * condition that causes connection affinity corruption and unpredictable behaviour.
     * Omitting the write-back is safe: the PoolingHttpClientConnectionManager still reuses
     * connections correctly by route (host:port), and USER_TOKEN is only an optional
     * connection-pinning hint.
     * </p>
     */
    @Override
    protected <T> T execute(HttpClientContext sharedContext,
                            HttpRequestBase request,
                            ResponseHandler<T> responseHandler) throws IOException {
        HttpContext requestLocalContext = new BasicHttpContext(sharedContext);
        long start = System.nanoTime();
        try {
            if (responseHandler != null) {
                return this.client.execute(request, responseHandler, requestLocalContext);
            } else {
                @SuppressWarnings("unchecked")
                T result = (T) this.client.execute(request, requestLocalContext);
                return result;
            }
        } catch (HttpResponseException e) {
            // Don't abort — caller may want to retry.
            throw e;
        } catch (IOException e) {
            request.abort();
            throw e;
        } finally {
            double elapsed = (System.nanoTime() - start) / 1_000_000_000.0;
            log.debug(String.format("WebDAV %s %s — %.3f s", request.getMethod(), request.getURI(), elapsed));
        }
    }
}

