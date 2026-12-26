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
import org.junit.jupiter.params.provider.ValueSource;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;

@Isolated
class IntrospectionClientTest {
    private final Config cache = Config.getInstance();
    private final Map<String, Object> original = ClientConfig.get().getMappedConfig();
    private HttpServer direct;
    private HttpServer proxied;
    private HttpServer proxy;

    private static HttpServer start(String name) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/inspect", exchange -> {
            try (exchange) {
                exchange.getRequestBody().readAllBytes();
                String version = "h2c".equals(exchange.getRequestHeaders().getFirst("Upgrade")) ? "h2c" : "http1";
                byte[] body = (name + "/" + version).getBytes(StandardCharsets.UTF_8);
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

    private String inspect(boolean useProxy, boolean http2) throws Exception {
        var request = new IntrospectionRequest("fixture");
        var target = useProxy ? proxied : direct;
        request.setServerUrl("http://127.0.0.1:" + target.getAddress().getPort());
        request.setUri("/inspect");
        request.setEnableHttp2(http2);
        if (useProxy) {
            request.setProxyHost("127.0.0.1");
            request.setProxyPort(proxy.getAddress().getPort());
        }
        return OauthHelper.getIntrospection("fixture", request).getResult();
    }

    @Test
    void reusesClientsUntilConfigurationChanges() throws Exception {
        try (var tls = mockStatic(HttpClientRequest.class)) {
            tls.when(HttpClientRequest::createSSLContext).thenReturn(SSLContext.getDefault());
            assertEquals("direct/http1", inspect(false, false));
            assertEquals("proxy/http1", inspect(true, false));
            assertEquals("direct/http1", inspect(false, false));
            tls.verify(HttpClientRequest::createSSLContext, times(2));
            reloadClient();
            assertEquals("direct/http1", inspect(false, false));
            tls.verify(HttpClientRequest::createSSLContext, times(3));
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void keepsProxySettingsSeparateInEitherOrder(boolean proxyFirst) throws Exception {
        try (var tls = mockStatic(HttpClientRequest.class)) {
            tls.when(HttpClientRequest::createSSLContext).thenReturn(SSLContext.getDefault());
            for (boolean useProxy : new boolean[]{proxyFirst, !proxyFirst, proxyFirst}) {
                assertEquals(useProxy ? "proxy/http1" : "direct/http1", inspect(useProxy, false));
            }
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void keepsHttpVersionsSeparateInEitherOrder(boolean http2First) throws Exception {
        try (var tls = mockStatic(HttpClientRequest.class)) {
            tls.when(HttpClientRequest::createSSLContext).thenReturn(SSLContext.getDefault());
            for (boolean http2 : new boolean[]{http2First, !http2First, http2First}) {
                assertEquals(http2 ? "direct/h2c" : "direct/http1", inspect(false, http2));
            }
        }
    }
}
