package com.itpc.system.utils;

import com.itpc.system.exceptions.ApiException;
import javax.net.ssl.*;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.Base64;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;

public class ApiClient {
    private static final String CONFIG_FILE = "/config.properties";
    private static final Properties config = loadConfig();
    private static final String BASE_URL = config.getProperty("server.url");
    private static final SSLContext sslContext = initSSLContext();
    private static final HttpClient httpClient = buildHttpClient();
    private static String authToken;

    private static Properties loadConfig() {
        Properties props = new Properties();
        try (InputStream input = ApiClient.class.getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new ApiException("No se pudo cargar el archivo de configuración");
            }
            props.load(input);
        } catch (IOException e) {
            throw new ApiException("Error al leer configuración", e);
        }
        return props;
    }

    private static SSLContext initSSLContext() {
        try {
            // Cargar keystore del cliente
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            try (InputStream is = ApiClient.class.getResourceAsStream("/security/client-keystore.p12")) {
                if (is == null) {
                    throw new ApiException("Keystore del cliente no encontrado");
                }
                keyStore.load(is, config.getProperty("ssl.keystore.password", "changeit").toCharArray());
            }

            // Configurar TrustManager personalizado (en producción usar CA real)
            TrustManager[] trustManagers;
            if ("true".equalsIgnoreCase(config.getProperty("ssl.trust.all", "false"))) {
                trustManagers = new TrustManager[]{
                    new X509TrustManager() {
                        public void checkClientTrusted(X509Certificate[] chain, String authType) {}
                        public void checkServerTrusted(X509Certificate[] chain, String authType) {}
                        public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                    }
                };
            } else {
                TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
                tmf.init(keyStore);
                trustManagers = tmf.getTrustManagers();
            }

            SSLContext context = SSLContext.getInstance("TLSv1.3");
            context.init(null, trustManagers, new SecureRandom());
            return context;
        } catch (Exception e) {
            throw new ApiException("Error al configurar SSL", e);
        }
    }

    private static HttpClient buildHttpClient() {
        return HttpClient.newBuilder()
            .sslContext(sslContext)
            .connectTimeout(Duration.ofSeconds(30))
            .version(HttpClient.Version.HTTP_2)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .priority(256) // Prioridad alta para HTTP/2
            .build();
    }

    public static void setAuthToken(String token) {
        authToken = token;
    }

    public static CompletableFuture<HttpResponse<String>> getAsync(String endpoint) {
        return sendAsync(endpoint, "GET", null);
    }

    public static CompletableFuture<HttpResponse<String>> postAsync(String endpoint, String body) {
        return sendAsync(endpoint, "POST", body);
    }

    public static CompletableFuture<HttpResponse<String>> putAsync(String endpoint, String body) {
        return sendAsync(endpoint, "PUT", body);
    }

    public static CompletableFuture<HttpResponse<String>> deleteAsync(String endpoint) {
        return sendAsync(endpoint, "DELETE", null);
    }

    private static CompletableFuture<HttpResponse<String>> sendAsync(String endpoint, String method, String body) {
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + endpoint))
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .timeout(Duration.ofSeconds(30));

        if (authToken != null && !authToken.isEmpty()) {
            requestBuilder.header("Authorization", "Bearer " + authToken);
        }

        if (body != null && !body.isEmpty()) {
            requestBuilder.method(method, HttpRequest.BodyPublishers.ofString(body));
        } else {
            requestBuilder.method(method, HttpRequest.BodyPublishers.noBody());
        }

        return httpClient.sendAsync(requestBuilder.build(), HttpResponse.BodyHandlers.ofString())
            .exceptionally(e -> {
                throw new ApiException("Error en comunicación con el servidor: " + e.getMessage());
            });
    }

    public static HttpResponse<String> send(String endpoint, String method, String body) throws ApiException {
        try {
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(30));

            if (authToken != null && !authToken.isEmpty()) {
                requestBuilder.header("Authorization", "Bearer " + authToken);
            }

            if (body != null && !body.isEmpty()) {
                requestBuilder.method(method, HttpRequest.BodyPublishers.ofString(body));
            } else {
                requestBuilder.method(method, HttpRequest.BodyPublishers.noBody());
            }

            return httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new ApiException("Error al comunicarse con el servidor", e);
        }
    }

    public static boolean checkServerAvailability() {
        try {
            HttpResponse<String> response = get("/api/auth/health", null);
            return response.statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    public static HttpResponse<String> get(String endpoint, String token) throws ApiException {
        return send(endpoint, "GET", null);
    }

    public static HttpResponse<String> post(String endpoint, String body, String token) throws ApiException {
        return send(endpoint, "POST", body);
    }

    // Método para autenticación básica (usuario/contraseña)
    public static HttpResponse<String> authenticate(String username, String password) throws ApiException {
        try {
            String auth = username + ":" + password;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Basic " + encodedAuth)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new ApiException("Error en autenticación", e);
        }
    }

    // Método para recuperación de contraseña
    public static HttpResponse<String> requestPasswordRecovery(String email) throws ApiException {
        try {
            String requestBody = String.format("{\"email\":\"%s\"}", email);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/auth/recovery"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new ApiException("Error en solicitud de recuperación", e);
        }
    }
}