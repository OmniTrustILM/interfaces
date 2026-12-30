package com.otilm.api.interfaces.client.v2;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.model.client.connector.v2.LoggingLevelRequestDto;
import com.otilm.api.model.client.connector.v2.LoggingStateDto;

/**
 * Sync interface for the Logging v2 API client (a common NG provider interface, alongside {@link InfoSyncApiClient}).
 */
public interface LoggingSyncApiClient {

    LoggingStateDto getLoggingState(ApiClientConnectorInfo connector) throws ConnectorException;

    LoggingStateDto setLoggingLevel(ApiClientConnectorInfo connector, LoggingLevelRequestDto request)
            throws ConnectorException;

    LoggingStateDto resetLoggingLevel(ApiClientConnectorInfo connector) throws ConnectorException;
}
