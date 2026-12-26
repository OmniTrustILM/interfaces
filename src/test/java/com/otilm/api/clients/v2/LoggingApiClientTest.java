package com.otilm.api.clients.v2;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.clients.BaseApiClient;
import com.otilm.api.exception.ConnectorCommunicationException;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.exception.ConnectorProblemException;
import com.otilm.api.model.client.connector.v2.LoggingLevel;
import com.otilm.api.model.client.connector.v2.LoggingLevelRequestDto;
import com.otilm.api.model.client.connector.v2.LoggingStateDto;
import com.otilm.api.model.common.error.ErrorCode;
import com.otilm.api.model.core.connector.ConnectorDto;
import com.otilm.api.model.core.connector.ConnectorStatus;
import java.io.IOException;
import java.net.ServerSocket;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoggingApiClientTest {

    private static final String STATE = """
            {"level":"DEBUG","defaultLevel":"INFO","expiresAt":"2026-12-25T10:15:30Z","instance":"connector-7d9f-abcde"}""";

    // One server for the whole class: the connector WebClient pools connections per host and port for
    // 30 seconds, so a server per test would hand recycled ports back to still-pooled connections.
    private static WireMockServer mockServer;

    private LoggingApiClient client;
    private ApiClientConnectorInfo connector;

    @BeforeAll
    static void startMockServer() {
        mockServer = new WireMockServer(options().dynamicPort());
        mockServer.start();
        WireMock.configureFor("localhost", mockServer.port());
    }

    @AfterAll
    static void stopMockServer() {
        mockServer.stop();
    }

    @BeforeEach
    void setUp() {
        mockServer.resetAll();

        connector = connectorAt("http://localhost:" + mockServer.port());
        client = new LoggingApiClient(BaseApiClient.prepareWebClient(), null);
    }

    @Test
    void getLoggingState_readsTheState() throws ConnectorException {
        mockServer.stubFor(WireMock.get("/v2/logging").willReturn(WireMock.okJson(STATE)));

        LoggingStateDto state = client.getLoggingState(connector);

        assertEquals(LoggingLevel.DEBUG, state.getLevel());
        assertEquals(LoggingLevel.INFO, state.getDefaultLevel());
        assertEquals(Instant.parse("2026-12-25T10:15:30Z"), state.getExpiresAt());
        assertEquals("connector-7d9f-abcde", state.getInstance());
    }

    @Test
    void setLoggingLevel_putsTheLevelAndAnIsoDuration() throws ConnectorException {
        mockServer.stubFor(WireMock.put("/v2/logging").willReturn(WireMock.okJson(STATE)));

        assertEquals(LoggingLevel.DEBUG, client.setLoggingLevel(connector, request()).getLevel());

        mockServer
                .verify(1, WireMock
                        .putRequestedFor(WireMock.urlEqualTo("/v2/logging"))
                        .withRequestBody(WireMock.equalToJson("{\"level\":\"DEBUG\",\"expiresIn\":\"PT15M\"}")));
    }

    @Test
    void resetLoggingLevel_deletes() throws ConnectorException {
        mockServer.stubFor(WireMock.delete("/v2/logging").willReturn(WireMock.okJson(STATE)));

        assertEquals("connector-7d9f-abcde", client.resetLoggingLevel(connector).getInstance());
    }

    @Test
    void refusedLevelKeepsTheProblemOfTheConnector() {
        mockServer
                .stubFor(WireMock
                        .put("/v2/logging")
                        .willReturn(WireMock
                                .aResponse()
                                .withStatus(422)
                                .withHeader("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                                .withBody("{\"status\":422,\"title\":\"Validation failed\","
                                        + "\"errorCode\":\"VALIDATION_FAILED\"}")));

        ConnectorProblemException e = assertThrows(ConnectorProblemException.class,
                () -> client.setLoggingLevel(connector, request()));

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, e.getHttpStatus());
        assertEquals("Validation failed", e.getProblemDetail().getTitle());
        assertEquals(ErrorCode.VALIDATION_FAILED, e.getProblemDetail().getErrorCode());
    }

    @Test
    void silentConnectorFailsAfterFiveSeconds() {
        mockServer.stubFor(WireMock.get("/v2/logging").willReturn(WireMock.okJson(STATE).withFixedDelay(8_000)));

        ConnectorCommunicationException e = assertThrows(ConnectorCommunicationException.class,
                () -> client.getLoggingState(connector));

        TimeoutException timeout = assertInstanceOf(TimeoutException.class, e.getCause());
        assertTrue(timeout.getMessage().contains("within 5000ms"), timeout::getMessage);
    }

    @Test
    void unreachableConnectorIsLoggedBelowWarn() throws IOException {
        int closedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            closedPort = socket.getLocalPort();
        }
        ApiClientConnectorInfo down = connectorAt("http://localhost:" + closedPort);

        List<ILoggingEvent> events = recordClientLog(
                () -> assertThrows(ConnectorCommunicationException.class, () -> client.getLoggingState(down)));

        assertTrue(events.stream().noneMatch(e -> e.getLevel().isGreaterOrEqual(Level.WARN)));
        assertTrue(events
                .stream()
                .anyMatch(e -> e.getLevel() == Level.DEBUG && e
                        .getFormattedMessage()
                        .startsWith("Connector " + down.getName() + " communication failure")));
    }

    private static ApiClientConnectorInfo connectorAt(String url) {
        ConnectorDto connectorDto = new ConnectorDto();
        connectorDto.setName("logging connector");
        connectorDto.setUrl(url);
        connectorDto.setStatus(ConnectorStatus.CONNECTED);
        return connectorDto;
    }

    private static LoggingLevelRequestDto request() {
        LoggingLevelRequestDto request = new LoggingLevelRequestDto();
        request.setLevel(LoggingLevel.DEBUG);
        request.setExpiresIn(Duration.ofMinutes(15));
        return request;
    }

    private static List<ILoggingEvent> recordClientLog(Runnable call) {
        Logger clientLogger = (Logger) LoggerFactory.getLogger(BaseApiClient.class);
        ListAppender<ILoggingEvent> recorder = new ListAppender<>();
        recorder.start();
        clientLogger.addAppender(recorder);
        clientLogger.setLevel(Level.DEBUG);
        try {
            call.run();
        } finally {
            clientLogger.detachAppender(recorder);
            clientLogger.setLevel(null);
        }
        return recorder.list;
    }
}
