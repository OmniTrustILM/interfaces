package com.otilm.api.clients.mq.signing.v2;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.clients.mq.ProxyClient;
import com.otilm.api.clients.signing.v2.ContentSigningPaths;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.model.connector.signatures.contentsigning.common.ComputeDtbsRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ComputeDtbsResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.EmbedSignatureValueRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.EmbedTimestampRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.SignedDocumentRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.SignedDocumentResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.TimestampImprintResponseDto;
import com.otilm.api.model.core.connector.ConnectorDto;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Delegation tests: each method must reach {@link ProxyClient} with the right connector, path, method, body and
 * response type. The proxy is a hand-written fake because no mocking framework is on this project's test classpath.
 */
class ContentSigningApiClientMqTest {

    private RecordingProxyClient proxyClient;
    private ConnectorDto connector;
    private ContentSigningApiClient client;

    @BeforeEach
    void setUp() {
        proxyClient = new RecordingProxyClient();
        connector = new ConnectorDto();
        connector.setUrl("http://localhost");
        client = new ContentSigningApiClient(proxyClient);
    }

    @Test
    void computeDtbs_delegatesPost() throws ConnectorException {
        ComputeDtbsRequestDto request = new ComputeDtbsRequestDto();
        ComputeDtbsResponseDto expected = new ComputeDtbsResponseDto();
        proxyClient.syncResponse = expected;

        ComputeDtbsResponseDto result = client.computeDtbs(connector, request);

        Assertions.assertSame(expected, result);
        proxyClient
                .assertCalled(connector, ContentSigningPaths.BASE + "/computeDtbs", "POST", request,
                        ComputeDtbsResponseDto.class);
    }

    @Test
    void embedSignatureValue_delegatesPost() throws ConnectorException {
        EmbedSignatureValueRequestDto request = new EmbedSignatureValueRequestDto();
        SignedDocumentResponseDto expected = new SignedDocumentResponseDto();
        proxyClient.syncResponse = expected;

        SignedDocumentResponseDto result = client.embedSignatureValue(connector, request);

        Assertions.assertSame(expected, result);
        proxyClient
                .assertCalled(connector, ContentSigningPaths.BASE + "/embedSignatureValue", "POST", request,
                        SignedDocumentResponseDto.class);
    }

    @Test
    void computeSignatureTimestampImprint_delegatesPost() throws ConnectorException {
        SignedDocumentRequestDto request = new SignedDocumentRequestDto();
        TimestampImprintResponseDto expected = new TimestampImprintResponseDto();
        proxyClient.syncResponse = expected;

        TimestampImprintResponseDto result = client.computeSignatureTimestampImprint(connector, request);

        Assertions.assertSame(expected, result);
        proxyClient
                .assertCalled(connector, ContentSigningPaths.BASE + "/computeSignatureTimestampImprint", "POST",
                        request, TimestampImprintResponseDto.class);
    }

    @Test
    void embedSignatureTimestamp_delegatesPost() throws ConnectorException {
        EmbedTimestampRequestDto request = new EmbedTimestampRequestDto();
        proxyClient.syncResponse = new SignedDocumentResponseDto();

        client.embedSignatureTimestamp(connector, request);

        proxyClient
                .assertCalled(connector, ContentSigningPaths.BASE + "/embedSignatureTimestamp", "POST", request,
                        SignedDocumentResponseDto.class);
    }

    /** An absent body is a non-conformant response, not an empty result, and must not reach the caller as null. */
    @Test
    void anAbsentBodyIsRejectedNamingTheOperation() {
        proxyClient.syncResponse = null;

        ConnectorException failure = Assertions
                .assertThrows(ConnectorException.class,
                        () -> client.computeDtbs(connector, new ComputeDtbsRequestDto()));

        Assertions.assertTrue(failure.getMessage().contains("computeDtbs"), failure.getMessage());
    }

    @Test
    void theProxyIsRequired() {
        Assertions.assertThrows(NullPointerException.class, () -> new ContentSigningApiClient(null));
    }

    /** Named {@code seenConnector}: reusing the test's own field name would make {@code assertCalled} tautological. */
    private static final class RecordingProxyClient extends UnsupportedProxyClient {
        private ApiClientConnectorInfo seenConnector;
        private String path;
        private String method;
        private Object body;
        private Class<?> responseType;

        private Object syncResponse;
        private HttpStatus syncStatus = HttpStatus.OK;

        @Override
        @SuppressWarnings("unchecked")
        public <T> T sendRequest(ApiClientConnectorInfo connector, String path, String method, Object body,
                Class<T> responseType) {
            this.seenConnector = connector;
            this.path = path;
            this.method = method;
            this.body = body;
            this.responseType = responseType;
            return (T) syncResponse;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> ResponseEntity<T> sendRequestForEntity(ApiClientConnectorInfo connector, String path, String method,
                Object body, Class<T> responseType) {
            this.seenConnector = connector;
            this.path = path;
            this.method = method;
            this.body = body;
            this.responseType = responseType;
            return ResponseEntity.status(syncStatus).body((T) syncResponse);
        }

        private void assertCalled(ApiClientConnectorInfo expectedConnector, String expectedPath, String expectedMethod,
                Object expectedBody, Class<?> expectedResponseType) {
            Assertions
                    .assertSame(expectedConnector, seenConnector, "the caller's connector must be forwarded unchanged");
            Assertions.assertEquals(expectedPath, path);
            Assertions.assertEquals(expectedMethod, method);
            Assertions.assertSame(expectedBody, body);
            Assertions.assertEquals(expectedResponseType, responseType);
        }
    }

    /**
     * Every {@link ProxyClient} member this client must not touch; a {@code Duration} overload means a bespoke timeout.
     */
    private abstract static class UnsupportedProxyClient implements ProxyClient {

        private static final String BESPOKE_TIMEOUT = "the content-signing MQ client takes the proxy's default timeout";

        // sendRequest(…) without a Duration is left abstract: it is the one overload this client may
        // call, so the concrete fake supplies it.

        @Override
        public <T> T sendRequest(ApiClientConnectorInfo connector, String path, String method, Object body,
                Class<T> responseType, Duration timeout) {
            throw new AssertionError(BESPOKE_TIMEOUT + " - a Duration overload was called for " + path);
        }

        @Override
        public <T> ResponseEntity<T> sendRequestForEntity(ApiClientConnectorInfo connector, String path, String method,
                Object body, Class<T> responseType, Duration timeout) {
            throw new AssertionError(BESPOKE_TIMEOUT + " - a Duration overload was called for " + path);
        }

        @Override
        public <T> T sendRequest(ApiClientConnectorInfo connector, String path, String method,
                Map<String, String> pathVariables, Object body, Class<T> responseType) {
            throw new AssertionError("routes are built by ContentSigningPaths, not by proxy path variables");
        }

        @Override
        public <T> CompletableFuture<T> sendRequestAsync(ApiClientConnectorInfo connector, String path, String method,
                Object body, Class<T> responseType) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> CompletableFuture<T> sendRequestAsync(ApiClientConnectorInfo connector, String path, String method,
                Object body, Class<T> responseType, Duration timeout) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> CompletableFuture<T> sendRequestAsync(ApiClientConnectorInfo connector, String path, String method,
                Map<String, String> pathVariables, Object body, Class<T> responseType, Duration timeout) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void sendFireAndForget(ApiClientConnectorInfo connector, String path, String method, Object body) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void sendFireAndForget(ApiClientConnectorInfo connector, String path, String method, Object body,
                String messageType) {
            throw new UnsupportedOperationException();
        }
    }
}
