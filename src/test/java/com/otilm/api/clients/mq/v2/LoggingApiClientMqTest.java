package com.otilm.api.clients.mq.v2;

import com.otilm.api.exception.ConnectorException;
import com.otilm.api.model.client.connector.v2.LoggingLevelRequestDto;
import com.otilm.api.model.client.connector.v2.LoggingStateDto;
import com.otilm.api.model.core.connector.ConnectorDto;
import com.otilm.api.testsupport.RecordingProxyClient;
import com.otilm.api.testsupport.RecordingProxyClient.Invocation;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoggingApiClientMqTest {

    private LoggingApiClient client;
    private ConnectorDto connector;
    private LoggingStateDto state;
    private RecordingProxyClient proxyClient;

    @BeforeEach
    void createClientWithRecordingProxy() {
        proxyClient = new RecordingProxyClient();
        connector = new ConnectorDto();
        state = new LoggingStateDto();
        proxyClient.respondWith(state);
        client = new LoggingApiClient(proxyClient);
    }

    @Test
    void sendsGetWithoutABody_whenStateIsRead() throws ConnectorException {
        // given — the proxy answers with a logging state

        // when
        LoggingStateDto answer = client.getLoggingState(connector);

        // then
        assertSame(state, answer);
        assertSent("GET", null);
    }

    @Test
    void sendsPutWithTheRequest_whenLevelIsSet() throws ConnectorException {
        // given
        LoggingLevelRequestDto request = new LoggingLevelRequestDto();

        // when
        LoggingStateDto answer = client.setLoggingLevel(connector, request);

        // then
        assertSame(state, answer);
        assertSent("PUT", request);
    }

    @Test
    void sendsDeleteWithoutABody_whenLevelIsReset() throws ConnectorException {
        // given — the proxy answers with a logging state

        // when
        LoggingStateDto answer = client.resetLoggingLevel(connector);

        // then
        assertSame(state, answer);
        assertSent("DELETE", null);
    }

    @Test
    void throwsConnectorException_whenConnectorAnswersWithoutABody() {
        // given
        proxyClient.respondWith(null);

        // when
        Executable getLoggingState = () -> client.getLoggingState(connector);

        // then
        ConnectorException e = assertThrows(ConnectorException.class, getLoggingState);
        assertSame(connector, e.getConnector());
    }

    private void assertSent(String method, Object body) {
        assertEquals(new Invocation(connector, "/v2/logging", method, body, LoggingStateDto.class, false),
                proxyClient.invocation());
        assertEquals(Duration.ofSeconds(5), proxyClient.timeout());
    }
}
