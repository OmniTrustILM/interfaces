package com.otilm.api.clients.mq.v2;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.clients.mq.ProxyClient;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.interfaces.client.v2.LoggingSyncApiClient;
import com.otilm.api.model.client.connector.v2.LoggingLevelRequestDto;
import com.otilm.api.model.client.connector.v2.LoggingStateDto;
import java.time.Duration;

/**
 * MQ-based implementation of the Logging v2 API client.
 */
@SuppressWarnings("java:S1075") // contract path, not a configurable URI
public class LoggingApiClient implements LoggingSyncApiClient {

    private static final String LOGGING_PATH = "/v2/logging";

    // Set on every call, so that a silent component does not hold up the caller for the default time of the proxy.
    private static final Duration RESPONSE_TIMEOUT = Duration.ofSeconds(5);

    private final ProxyClient proxyClient;

    public LoggingApiClient(ProxyClient proxyClient) {
        this.proxyClient = proxyClient;
    }

    @Override
    public LoggingStateDto getLoggingState(ApiClientConnectorInfo connector) throws ConnectorException {
        return send(connector, "GET", null);
    }

    @Override
    public LoggingStateDto setLoggingLevel(ApiClientConnectorInfo connector, LoggingLevelRequestDto request)
            throws ConnectorException {
        return send(connector, "PUT", request);
    }

    @Override
    public LoggingStateDto resetLoggingLevel(ApiClientConnectorInfo connector) throws ConnectorException {
        return send(connector, "DELETE", null);
    }

    private LoggingStateDto send(ApiClientConnectorInfo connector, String method, Object body)
            throws ConnectorException {
        LoggingStateDto state = proxyClient
                .sendRequest(connector, LOGGING_PATH, method, body, LoggingStateDto.class, RESPONSE_TIMEOUT);
        if (state == null) {
            throw new ConnectorException("Connector returned an empty body for " + method + " " + LOGGING_PATH,
                    connector);
        }
        return state;
    }
}
