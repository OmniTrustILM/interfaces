package com.otilm.api.clients.v2;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.clients.BaseApiClient;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.interfaces.client.v2.LoggingSyncApiClient;
import com.otilm.api.model.client.connector.v2.LoggingLevelRequestDto;
import com.otilm.api.model.client.connector.v2.LoggingStateDto;
import java.time.Duration;
import javax.net.ssl.TrustManager;
import org.slf4j.event.Level;
import org.springframework.http.HttpMethod;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * WebClient (HTTP) implementation of the Logging v2 API client. A failed call is logged at debug level, because the
 * caller repeats these calls on a schedule and reports failures itself.
 */
@SuppressWarnings("java:S1075") // contract path, not a configurable URI
public class LoggingApiClient extends BaseApiClient implements LoggingSyncApiClient {

    private static final String LOGGING_CONTEXT = "/v2/logging";

    // Shorter than the response timeout of the shared WebClient, so that a silent component does not hold up the
    // caller.
    private static final Duration RESPONSE_TIMEOUT = Duration.ofSeconds(5);

    public LoggingApiClient(WebClient webClient, TrustManager[] defaultTrustManagers) {
        super(webClient, defaultTrustManagers);
    }

    @Override
    public LoggingStateDto getLoggingState(ApiClientConnectorInfo connector) throws ConnectorException {
        WebClient.RequestBodyUriSpec webRequest = prepareRequest(HttpMethod.GET, connector, true);
        return processRequest(r -> requireBody(r
                .uri(connector.getUrl() + LOGGING_CONTEXT)
                .retrieve()
                .toEntity(LoggingStateDto.class)
                .timeout(RESPONSE_TIMEOUT), "Logging v2 get state"), webRequest, connector, Level.DEBUG);
    }

    @Override
    public LoggingStateDto setLoggingLevel(ApiClientConnectorInfo connector, LoggingLevelRequestDto request)
            throws ConnectorException {
        WebClient.RequestBodyUriSpec webRequest = prepareRequest(HttpMethod.PUT, connector, true);
        return processRequest(r -> requireBody(r
                .uri(connector.getUrl() + LOGGING_CONTEXT)
                .body(Mono.just(request), LoggingLevelRequestDto.class)
                .retrieve()
                .toEntity(LoggingStateDto.class)
                .timeout(RESPONSE_TIMEOUT), "Logging v2 set level"), webRequest, connector, Level.DEBUG);
    }

    @Override
    public LoggingStateDto resetLoggingLevel(ApiClientConnectorInfo connector) throws ConnectorException {
        WebClient.RequestBodyUriSpec webRequest = prepareRequest(HttpMethod.DELETE, connector, true);
        return processRequest(r -> requireBody(r
                .uri(connector.getUrl() + LOGGING_CONTEXT)
                .retrieve()
                .toEntity(LoggingStateDto.class)
                .timeout(RESPONSE_TIMEOUT), "Logging v2 reset level"), webRequest, connector, Level.DEBUG);
    }
}
