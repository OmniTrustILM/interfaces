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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoggingApiClientMqTest {

    private LoggingApiClient client;
    private ConnectorDto connector;
    private LoggingStateDto state;
    private RecordingProxyClient proxyClient;

    @BeforeEach
    void setUp() {
        proxyClient = new RecordingProxyClient();
        connector = new ConnectorDto();
        state = new LoggingStateDto();
        proxyClient.respondWith(state);
        client = new LoggingApiClient(proxyClient);
    }

    @Test
    void getLoggingState_sendsAGetWithoutABody() throws ConnectorException {
        assertSame(state, client.getLoggingState(connector));
        assertSent("GET", null);
    }

    @Test
    void setLoggingLevel_sendsAPutWithTheRequest() throws ConnectorException {
        LoggingLevelRequestDto request = new LoggingLevelRequestDto();
        assertSame(state, client.setLoggingLevel(connector, request));
        assertSent("PUT", request);
    }

    @Test
    void resetLoggingLevel_sendsADeleteWithoutABody() throws ConnectorException {
        assertSame(state, client.resetLoggingLevel(connector));
        assertSent("DELETE", null);
    }

    @Test
    void anEmptyAnswerIsAFailureOfTheConnector() {
        proxyClient.respondWith(null);

        ConnectorException e = assertThrows(ConnectorException.class, () -> client.getLoggingState(connector));

        assertSame(connector, e.getConnector());
    }

    private void assertSent(String method, Object body) {
        assertEquals(new Invocation(connector, "/v2/logging", method, body, LoggingStateDto.class, false),
                proxyClient.invocation());
        assertEquals(Duration.ofSeconds(5), proxyClient.timeout());
    }
}
