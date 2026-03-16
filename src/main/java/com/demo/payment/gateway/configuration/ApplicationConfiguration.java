package com.demo.payment.gateway.configuration;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.util.Timeout;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class ApplicationConfiguration {

    @Bean
    public RestClient acquiringBankRestTemplate(
            AcquiringBankProps acquiringBankProps,
            RestClientProps restClientProps) {
        final var connectionManager = getConnectionManager(
                restClientProps.maxPoolSize(), restClientProps.maxConnectionsPerRoute());
        final var requestFactory = setupConnectionFactory(
                    connectionManager,
                    acquiringBankProps.connectionTimeout(),
                    acquiringBankProps.socketTimeout(),
                    restClientProps.timeout());
        return RestClient.builder()
            .requestFactory(requestFactory)
            .baseUrl(acquiringBankProps.host())
            .build();
    }

    private PoolingHttpClientConnectionManager getConnectionManager(
            int maxPoolSize,
            int maxConnectionsPerRoute) {
        final var connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(maxPoolSize);
        connectionManager.setDefaultMaxPerRoute(maxConnectionsPerRoute);
        return connectionManager;
    }

    private ClientHttpRequestFactory setupConnectionFactory(
        PoolingHttpClientConnectionManager connectionManager,
        int connectionTimeout,
        int socketTimeout,
        int connectionRequestTimeout) {

        connectionManager.setDefaultConnectionConfig(
            ConnectionConfig.custom()
                .setConnectTimeout(Timeout.ofMilliseconds(connectionTimeout))
                .setSocketTimeout(Timeout.ofMilliseconds(socketTimeout))
                .build());
        var requestConfig = RequestConfig.custom()
            .setConnectionRequestTimeout(Timeout.ofMilliseconds(connectionRequestTimeout))
            .build();
        var httpClient = HttpClientBuilder.create()
            .setConnectionManager(connectionManager)
            .setDefaultRequestConfig(requestConfig)
            .evictExpiredConnections()
            .build();
        return new HttpComponentsClientHttpRequestFactory(httpClient);
    }
}
