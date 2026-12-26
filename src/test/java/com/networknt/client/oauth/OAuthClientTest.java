package com.networknt.client.oauth;

import com.networknt.client.ClientConfig;
import com.networknt.config.Config;
import com.networknt.http.client.HttpClientRequest;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

@Isolated
class OAuthClientTest {
    private final Config cache = Config.getInstance();
    private final Map<String, Object> original = ClientConfig.get().getMappedConfig();
    private HttpServer direct;
    private HttpServer proxied;
    private HttpServer proxy;

    private static HttpServer start(String name) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try (exchange) {
                exchange.getRequestBody().readAllBytes();
                String version = "h2c".equals(exchange.getRequestHeaders().getFirst("Upgrade")) ? "h2c" : "http1";
                String value = name + "/" + version;
                if (exchange.getRequestURI().getPath().equals("/token")) {
                    value = "{\"access_token\":\"" + value + "\"}";
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                }
                byte[] body = value.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
            }
        });
        server.start();
        return server;
    }

    private void reload(Map<String, Object> settings) {
        cache.clearConfigCache(ClientConfig.CONFIG_NAME);
        cache.putInConfigCache(ClientConfig.CONFIG_NAME, settings);
    }

    @BeforeEach
    void setup() throws IOException {
        direct = start("direct");
        proxied = start("bypassed");
        proxy = start("proxy");
        reloadClient();
    }

    private void reloadClient() {
        var settings = new HashMap<>(original);
        settings.put("tls", Map.of("verifyHostname", true, "loadKeyStore", false, "loadTrustStore", false, "loadDefaultTrustStore", true));
        reload(settings);
    }

    @AfterEach
    void restore() {
        direct.stop(0);
        proxied.stop(0);
        proxy.stop(0);
        reload(original);
    }

    @Test
    void oneArgumentSamlRequestSendsBothAssertionsWithoutBasicAuth() throws Exception {
        record Submission(String method, String contentType, String authorization, String body) {}
        var received = new CompletableFuture<Submission>();
        direct.createContext("/saml", exchange -> {
            try (exchange) {
                var headers = exchange.getRequestHeaders();
                received.complete(new Submission(exchange.getRequestMethod(), headers.getFirst("Content-Type"),
                        headers.getFirst("Authorization"), new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
                byte[] response = "{\"access_token\":\"issued\"}".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);
            }
        });

        var request = new SAMLBearerRequest("saml+assertion/=", "client.assertion.fixture");
        request.setServerUrl(url(false));
        request.setUri("/saml");
        request.setProxyHost(null);
        try (var tls = mockStatic(HttpClientRequest.class)) {
            tls.when(HttpClientRequest::createSSLContext).thenReturn(SSLContext.getDefault());
            var result = OauthHelper.getTokenFromSamlResult(request);
            assertTrue(result.isSuccess());
            assertEquals("issued", result.getResult().getAccessToken());
        }

        var submission = received.get(5, TimeUnit.SECONDS);
        assertEquals("POST", submission.method());
        assertEquals("application/x-www-form-urlencoded", submission.contentType());
        var form = new HashMap<String, String>();
        for (String pair : submission.body().split("&")) {
            String[] field = pair.split("=", 2);
            form.put(field[0], URLDecoder.decode(field[1], StandardCharsets.UTF_8));
        }
        assertEquals("urn:ietf:params:oauth:grant-type:saml2-bearer", form.get("grant_type"));
        assertEquals("saml+assertion/=", form.get("assertion"));
        assertEquals("urn:ietf:params:oauth:client-assertion-type:jwt-bearer", form.get("client_assertion_type"));
        assertEquals("client.assertion.fixture", form.get("client_assertion"));
        assertNull(submission.authorization());
    }

    private enum Operation { TOKEN, SAML, EXCHANGE, SIGN, DEREF, INTROSPECT, KEY }

    private String url(boolean useProxy) {
        return "http://127.0.0.1:" + (useProxy ? proxied : direct).getAddress().getPort();
    }

    private TokenRequest tokenRequest(Operation operation) {
        if (operation == Operation.SAML) {
            var saml = mock(SAMLBearerRequest.class);
            when(saml.getSamlAssertion()).thenReturn("fixture");
            when(saml.getJwtClientAssertion()).thenReturn("assertion");
            return saml;
        }
        if (operation == Operation.EXCHANGE) {
            var exchange = mock(TokenExchangeRequest.class);
            when(exchange.getSubjectToken()).thenReturn("fixture");
            when(exchange.getSubjectTokenType()).thenReturn("urn:ietf:params:oauth:token-type:access_token");
            when(exchange.getGrantType()).thenReturn("urn:ietf:params:oauth:grant-type:token-exchange");
            return exchange;
        }
        var request = mock(TokenRequest.class);
        when(request.getGrantType()).thenReturn("client_credentials");
        return request;
    }

    private String call(Operation operation, boolean useProxy, boolean http2) throws Exception {
        String host = useProxy ? "127.0.0.1" : null;
        int port = useProxy ? proxy.getAddress().getPort() : 0;
        if (operation == Operation.KEY) {
            var request = new KeyRequest("fixture");
            request.setServerUrl(url(useProxy));
            request.setUri("/keys");
            request.setEnableHttp2(http2);
            request.setProxyHost(host);
            request.setProxyPort(port);
            return OauthHelper.getKey(request);
        }
        if (operation == Operation.INTROSPECT) {
            var request = new IntrospectionRequest("fixture");
            request.setServerUrl(url(useProxy));
            request.setUri("/inspect");
            request.setEnableHttp2(http2);
            request.setProxyHost(host);
            request.setProxyPort(port);
            return OauthHelper.getIntrospection("fixture", request).getResult();
        }
        if (operation == Operation.DEREF) {
            var request = mock(DerefRequest.class);
            when(request.getServerUrl()).thenReturn(url(useProxy));
            when(request.getUri()).thenReturn("/deref");
            when(request.isEnableHttp2()).thenReturn(http2);
            when(request.getProxyHost()).thenReturn(host);
            when(request.getProxyPort()).thenReturn(port);
            return OauthHelper.derefToken(request);
        }
        if (operation == Operation.SIGN) {
            var request = mock(SignRequest.class);
            when(request.getServerUrl()).thenReturn(url(useProxy));
            when(request.getUri()).thenReturn("/token");
            when(request.isEnableHttp2()).thenReturn(http2);
            when(request.getProxyHost()).thenReturn(host);
            when(request.getProxyPort()).thenReturn(port);
            return OauthHelper.getSignResult(request).getResult().getAccessToken();
        }
        var request = tokenRequest(operation);
        when(request.getClientId()).thenReturn("client");
        when(request.getClientSecret()).thenReturn("fixture");
        when(request.getServerUrl()).thenReturn(url(useProxy));
        when(request.getUri()).thenReturn("/token");
        when(request.isEnableHttp2()).thenReturn(http2);
        when(request.getProxyHost()).thenReturn(host);
        when(request.getProxyPort()).thenReturn(port);
        var response = switch (operation) {
            case SAML -> OauthHelper.getTokenFromSamlResult((SAMLBearerRequest) request, null);
            case EXCHANGE -> OauthHelper.getTokenFromTokenExchangeResult((TokenExchangeRequest) request, null);
            default -> OauthHelper.getTokenResult(request);
        };
        assertTrue(response.isSuccess());
        return response.getResult().getAccessToken();
    }

    @Test
    void signingAfterReloadDoesNotInvalidateAnInFlightTokenRequest() throws Exception {
        var selected = new CountDownLatch(1);
        var resume = new CountDownLatch(1);
        var request = tokenRequest(Operation.TOKEN);
        when(request.getClientId()).thenReturn("client");
        when(request.getClientSecret()).thenReturn("fixture");
        when(request.getUri()).thenReturn("/token");
        when(request.getServerUrl()).thenAnswer(invocation -> {
            selected.countDown();
            assertTrue(resume.await(10, TimeUnit.SECONDS));
            return url(false);
        });
        try (var pool = Executors.newVirtualThreadPerTaskExecutor(); var tls = mockStatic(HttpClientRequest.class)) {
            tls.when(HttpClientRequest::createSSLContext).thenReturn(SSLContext.getDefault());
            assertEquals("direct/http1", call(Operation.TOKEN, false, false));
            var token = pool.submit(() -> OauthHelper.getTokenResult(request));
            try {
                assertTrue(selected.await(5, TimeUnit.SECONDS));
                reloadClient();
                assertEquals("proxy/http1", call(Operation.SIGN, true, false));
            } finally {
                resume.countDown();
            }
            var response = token.get(10, TimeUnit.SECONDS);
            assertTrue(response.isSuccess());
            assertEquals("direct/http1", response.getResult().getAccessToken());
        }
    }

    @Test
    void separatesProxiesOnDifferentPortsOfTheSameHost() throws Exception {
        try (var tls = mockStatic(HttpClientRequest.class)) {
            tls.when(HttpClientRequest::createSSLContext).thenReturn(SSLContext.getDefault());
            assertEquals("proxy/http1", call(Operation.TOKEN, true, false));
            var request = mock(SignRequest.class);
            when(request.getServerUrl()).thenReturn(url(true));
            when(request.getUri()).thenReturn("/token");
            when(request.getProxyHost()).thenReturn("127.0.0.1");
            when(request.getProxyPort()).thenReturn(direct.getAddress().getPort());
            assertEquals("direct/http1", OauthHelper.getSignResult(request).getResult().getAccessToken());
            tls.verify(HttpClientRequest::createSSLContext, times(2));
        }
    }

    @Test
    void keyLookupsReuseOneClientUntilReload() throws Exception {
        try (var tls = mockStatic(HttpClientRequest.class)) {
            tls.when(HttpClientRequest::createSSLContext).thenReturn(SSLContext.getDefault());
            for (int i = 0; i < 3; i++) {
                assertEquals("direct/http1", call(Operation.KEY, false, false));
            }
            tls.verify(HttpClientRequest::createSSLContext, times(1));
            reloadClient();
            assertEquals("direct/http1", call(Operation.KEY, false, false));
            tls.verify(HttpClientRequest::createSSLContext, times(2));
        }
    }

    @Test
    void reusesClientsUntilConfigurationChanges() throws Exception {
        try (var tls = mockStatic(HttpClientRequest.class)) {
            tls.when(HttpClientRequest::createSSLContext).thenReturn(SSLContext.getDefault());
            for (Operation operation : Operation.values()) {
                assertEquals("direct/http1", call(operation, false, false));
                assertEquals("proxy/http1", call(operation, true, false));
            }
            tls.verify(HttpClientRequest::createSSLContext, times(2));
            reloadClient();
            assertEquals("direct/http1", call(Operation.INTROSPECT, false, false));
            tls.verify(HttpClientRequest::createSSLContext, times(3));
        }
    }

    @ParameterizedTest
    @EnumSource(Operation.class)
    void keepsProxySettingsSeparateInEitherOrder(Operation operation) throws Exception {
        try (var tls = mockStatic(HttpClientRequest.class)) {
            tls.when(HttpClientRequest::createSSLContext).thenReturn(SSLContext.getDefault());
            for (boolean first : new boolean[]{true, false}) {
                reloadClient();
                for (boolean useProxy : new boolean[]{first, !first, first}) {
                    assertEquals(useProxy ? "proxy/http1" : "direct/http1", call(operation, useProxy, false));
                }
            }
        }
    }

    @ParameterizedTest
    @EnumSource(Operation.class)
    void keepsHttpVersionsSeparateInEitherOrder(Operation operation) throws Exception {
        try (var tls = mockStatic(HttpClientRequest.class)) {
            tls.when(HttpClientRequest::createSSLContext).thenReturn(SSLContext.getDefault());
            for (boolean first : new boolean[]{true, false}) {
                reloadClient();
                for (boolean http2 : new boolean[]{first, !first, first}) {
                    assertEquals(http2 ? "direct/h2c" : "direct/http1", call(operation, false, http2));
                }
            }
        }
    }
}
