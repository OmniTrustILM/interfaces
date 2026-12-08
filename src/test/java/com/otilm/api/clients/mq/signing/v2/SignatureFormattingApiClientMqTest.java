package com.otilm.api.clients.mq.signing.v2;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.clients.mq.ProxyClient;
import com.otilm.api.clients.signing.v2.SignatureFormattingPaths;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import com.otilm.api.model.common.attribute.v3.InfoAttributeV3;
import com.otilm.api.model.common.signature.DocumentTransferMode;
import com.otilm.api.model.common.signature.SignatureLevel;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingAttributesDto;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import com.otilm.api.model.connector.signatures.formatting.v2.SigningProfileAttributeErrorDto;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileRequestDto;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileResponseDto;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.SignatureFamilyDeclarationDto;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.SignatureFormattingDeclarationDto;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.SignatureLevelDeclarationDto;
import com.otilm.api.model.core.connector.ConnectorDto;
import com.otilm.api.testsupport.ValidatorFixture;
import jakarta.validation.Validator;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

/**
 * Delegation tests: each method must reach {@link ProxyClient} with the right connector, path, method, body and
 * response type. The proxy is a hand-written fake because no mocking framework is on this project's test classpath.
 */
class SignatureFormattingApiClientMqTest {

    @AutoClose
    private static final ValidatorFixture VALIDATORS = new ValidatorFixture();
    private static final Validator VALIDATOR = VALIDATORS.validator();

    private RecordingProxyClient proxyClient;
    private ConnectorDto connector;
    private SignatureFormattingApiClient client;

    @BeforeEach
    void setUp() {
        proxyClient = new RecordingProxyClient();
        connector = new ConnectorDto();
        connector.setUrl("http://localhost");
        client = new SignatureFormattingApiClient(proxyClient, VALIDATOR);
    }

    @Test
    void getFormattingDeclaration_delegatesGetToTheDeclarationRoute() throws ConnectorException {
        SignatureFormattingDeclarationDto declaration = declarationUpTo(SignatureLevel.SIGNED);
        proxyClient.syncResponse = declaration;

        SignatureFormattingDeclarationDto result = client.getFormattingDeclaration(connector);

        Assertions.assertSame(declaration, result);
        proxyClient
                .assertCalled(connector, SignatureFormattingPaths.BASE + "/declaration", "GET", null,
                        SignatureFormattingDeclarationDto.class);
    }

    @Test
    void anAbsentDeclarationIsRejected() {
        proxyClient.syncResponse = null;

        Assertions.assertThrows(ConnectorException.class, () -> client.getFormattingDeclaration(connector));
    }

    @Test
    void aDeclarationBreakingItsRulesIsRejected() {
        SignatureFormattingDeclarationDto fromTimestamped = declarationUpTo(SignatureLevel.TIMESTAMPED);
        fromTimestamped.getFamilies().getFirst().getLevels().removeFirst();
        proxyClient.syncResponse = fromTimestamped;

        ConnectorException fault = Assertions
                .assertThrows(ConnectorException.class, () -> client.getFormattingDeclaration(connector));

        Assertions
                .assertEquals(
                        "Connector returned an invalid formatting declaration: families[0].levels: must run "
                                + "up from SIGNED without a gap, but TIMESTAMPED comes where SIGNED belongs",
                        fault.getMessage());
    }

    @Test
    void listFormattingAttributes_delegatesGetToTheOperationsAttributeRoute() throws ConnectorException {
        List<BaseAttribute> signingProfileAttributes = List.of(new InfoAttributeV3());
        SignatureFormattingAttributesDto listing = new SignatureFormattingAttributesDto(signingProfileAttributes,
                List.of());
        proxyClient.syncResponse = listing;

        SignatureFormattingAttributesDto result = client
                .listFormattingAttributes(connector, SignatureFormattingOperation.EMBED_SIGNATURE_TIMESTAMP, "pades");

        Assertions.assertSame(listing, result);
        proxyClient
                .assertCalled(connector,
                        SignatureFormattingPaths.BASE + "/embedSignatureTimestamp/attributes?family=pades", "GET", null,
                        SignatureFormattingAttributesDto.class);
    }

    @Test
    void validateFormattingProfile_delegatesPostToTheProfileRoute() throws ConnectorException {
        ValidateSigningProfileRequestDto request = new ValidateSigningProfileRequestDto();
        ValidateSigningProfileResponseDto expected = new ValidateSigningProfileResponseDto(List.of(),
                Set.of(DocumentTransferMode.INLINE));
        proxyClient.syncResponse = expected;

        ValidateSigningProfileResponseDto result = client.validateFormattingProfile(connector, request);

        Assertions.assertSame(expected, result);
        proxyClient
                .assertCalled(connector, SignatureFormattingPaths.BASE + "/validateProfile", "POST", request,
                        ValidateSigningProfileResponseDto.class);
    }

    @Test
    void validateFormattingProfile_returnsTheProblemsTheConnectorFound() throws ConnectorException {
        proxyClient.syncResponse = new ValidateSigningProfileResponseDto(
                List.of(new SigningProfileAttributeErrorDto("font", "The font file cannot be parsed")), Set.of());

        ValidateSigningProfileResponseDto result = client
                .validateFormattingProfile(connector, new ValidateSigningProfileRequestDto());

        Assertions.assertEquals("font", result.getErrors().getFirst().getAttributeName());
    }

    @Test
    void anAbsentProfileValidationResultIsRejected() {
        proxyClient.syncResponse = null;

        Assertions
                .assertThrows(ConnectorException.class,
                        () -> client.validateFormattingProfile(connector, new ValidateSigningProfileRequestDto()));
    }

    @Test
    void aValidProfileWithoutTransferModesIsRejected() {
        proxyClient.syncResponse = new ValidateSigningProfileResponseDto(List.of(), Set.of());

        ConnectorException fault = Assertions
                .assertThrows(ConnectorException.class,
                        () -> client.validateFormattingProfile(connector, new ValidateSigningProfileRequestDto()));

        Assertions
                .assertEquals("Connector returned an invalid profile validation result: "
                        + "transferModeNamedForValidProfile: transferModes must name at least one mode when errors "
                        + "is empty", fault.getMessage());
    }

    @Test
    void aListingBreakingItsRulesIsRejected() {
        proxyClient.syncResponse = new SignatureFormattingAttributesDto(new ArrayList<>(), null);

        ConnectorException fault = Assertions
                .assertThrows(ConnectorException.class, () -> client
                        .listFormattingAttributes(connector, SignatureFormattingOperation.COMPUTE_DTBS, "pades"));

        Assertions
                .assertEquals("Connector returned an invalid formatting attribute listing: "
                        + "signingRequestAttributes: must not be null", fault.getMessage());
    }

    @Test
    void anAbsentAttributeBodyIsRejected() {
        proxyClient.syncResponse = null;

        Assertions
                .assertThrows(ConnectorException.class, () -> client
                        .listFormattingAttributes(connector, SignatureFormattingOperation.COMPUTE_DTBS, "pades"));
    }

    @Test
    void theProxyIsRequired() {
        Assertions.assertThrows(NullPointerException.class, () -> new SignatureFormattingApiClient(null, VALIDATOR));
    }

    private static SignatureFormattingDeclarationDto declarationUpTo(SignatureLevel highest) {
        SignatureFamilyDeclarationDto pades = new SignatureFamilyDeclarationDto();
        pades.setCode("pades");
        pades.setLabel("PAdES");
        pades
                .setLevels(Arrays
                        .stream(SignatureLevel.values())
                        .filter(level -> level.compareTo(highest) <= 0)
                        .map(level -> new SignatureLevelDeclarationDto(level, "PAdES " + level.name()))
                        .collect(Collectors.toCollection(ArrayList::new)));
        pades.setTransferModes(Set.of(DocumentTransferMode.INLINE));
        return new SignatureFormattingDeclarationDto(new ArrayList<>(List.of(pades)));
    }

    /** Named {@code seenConnector}: reusing the test's own field name would make {@code assertCalled} tautological. */
    private static final class RecordingProxyClient extends UnsupportedProxyClient {
        private ApiClientConnectorInfo seenConnector;
        private String path;
        private String method;
        private Object body;
        private Class<?> responseType;

        private Object syncResponse;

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

        private static final String BESPOKE_TIMEOUT = "the signature formatting MQ client takes the proxy's default timeout";

        // sendRequest(…) without a Duration is left abstract: it is the one overload this client may
        // call, so the concrete fake supplies it.

        @Override
        public <T> T sendRequest(ApiClientConnectorInfo connector, String path, String method, Object body,
                Class<T> responseType, Duration timeout) {
            throw new AssertionError(BESPOKE_TIMEOUT + " - a Duration overload was called for " + path);
        }

        @Override
        public <T> ResponseEntity<T> sendRequestForEntity(ApiClientConnectorInfo connector, String path, String method,
                Object body, Class<T> responseType) {
            throw new AssertionError("this client reads only the body, never the response entity, for " + path);
        }

        @Override
        public <T> ResponseEntity<T> sendRequestForEntity(ApiClientConnectorInfo connector, String path, String method,
                Object body, Class<T> responseType, Duration timeout) {
            throw new AssertionError(BESPOKE_TIMEOUT + " - a Duration overload was called for " + path);
        }

        @Override
        public <T> T sendRequest(ApiClientConnectorInfo connector, String path, String method,
                Map<String, String> pathVariables, Object body, Class<T> responseType) {
            throw new AssertionError("routes are built by SignatureFormattingPaths, not by proxy path variables");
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
