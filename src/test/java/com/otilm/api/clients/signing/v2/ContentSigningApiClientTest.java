package com.otilm.api.clients.signing.v2;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.otilm.api.clients.BaseApiClient;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.model.common.enums.cryptography.DigestAlgorithm;
import com.otilm.api.model.common.enums.cryptography.SignatureAlgorithm;
import com.otilm.api.model.common.signature.SignatureLevel;
import com.otilm.api.model.connector.signatures.contentsigning.common.ComputeDtbsRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ComputeDtbsResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.EmbedSignatureValueRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.EmbedTimestampRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.InlineDocumentTransferDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.SignedDocumentRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.SignedDocumentResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.TimestampImprintResponseDto;
import com.otilm.api.model.core.connector.ConnectorDto;
import com.otilm.api.model.core.connector.ConnectorStatus;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Routes are literals here and constants in {@link ContentSigningPathsTest}. Keep it that way: the literals are the
 * independent pin on the constants.
 */
class ContentSigningApiClientTest {

    private static final String BASE = "/v2/signatureProvider/contentSigning";

    private static WireMockServer mockServer;

    private ContentSigningApiClient client;
    private ConnectorDto connector;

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
        client = new ContentSigningApiClient(BaseApiClient.prepareWebClient(), null);

        connector = new ConnectorDto();
        connector.setName("ades-connector-under-test");
        connector.setUrl("http://localhost:" + mockServer.port());
        connector.setStatus(ConnectorStatus.CONNECTED);
    }

    @Test
    void computeDtbs_postsAndReturnsTheDtbs() throws ConnectorException {
        stubPost(BASE + "/computeDtbs", """
                { "dtbs": "AQID", "formattingContext": "BAUG" }
                """);

        ComputeDtbsResponseDto result = client.computeDtbs(connector, padesRequest());

        assertArrayEquals(new byte[]{1, 2, 3}, result.getDtbs());
        assertArrayEquals(new byte[]{4, 5, 6}, result.getFormattingContext());
    }

    @Test
    void computeDtbs_carriesEachFamilyItIsGiven() throws ConnectorException {
        stubPost(BASE + "/computeDtbs", "{ \"dtbs\": \"AQID\", \"formattingContext\": \"BAUG\" }");

        ComputeDtbsRequestDto request = new ComputeDtbsRequestDto();
        request.setFamily("jades");
        request.setDocument(new InlineDocumentTransferDto(new byte[]{7, 7, 7}));
        request.setSignerCertificateChain(List.of(new byte[]{9}));
        request.setSigningTime(OffsetDateTime.parse("2026-08-11T10:15:30Z"));
        request.setSignatureAlgorithm(SignatureAlgorithm.SHA256_WITH_RSA);
        request.setFormattingAttributes(List.of());

        client.computeDtbs(connector, request);

        mockServer
                .verify(WireMock
                        .postRequestedFor(WireMock.urlEqualTo(BASE + "/computeDtbs"))
                        .withRequestBody(WireMock.matchingJsonPath("$.family", WireMock.equalTo("jades"))));
    }

    @Test
    void computeDtbs_putsTheTargetLevelOnTheWire() throws ConnectorException {
        stubPost(BASE + "/computeDtbs", "{ \"dtbs\": \"AQID\", \"formattingContext\": \"BAUG\" }");
        ComputeDtbsRequestDto request = padesRequest();
        request.setTargetLevel(SignatureLevel.TIMESTAMPED);

        client.computeDtbs(connector, request);

        mockServer
                .verify(WireMock
                        .postRequestedFor(WireMock.urlEqualTo(BASE + "/computeDtbs"))
                        .withRequestBody(WireMock.matchingJsonPath("$.targetLevel", WireMock.equalTo("timestamped"))));
    }

    @Test
    void embedSignatureValue_postsAndReturnsTheSignedDocument() throws ConnectorException {
        stubPost(BASE + "/embedSignatureValue", "{ \"signedDocument\": \"AQID\", \"mediaType\": \"application/pdf\" }");

        SignedDocumentResponseDto result = client.embedSignatureValue(connector, embedSignatureValueRequest());

        assertArrayEquals(new byte[]{1, 2, 3}, result.getSignedDocument());
        assertEquals("application/pdf", result.getMediaType());
    }

    /**
     * The connector cross-checks the embed's algorithm against the one baked into its formattingContext, so a value
     * dropped in transport would surface as drift rather than as a missing field.
     */
    @Test
    void computeDtbsAndEmbedSignatureValue_putTheSameSignatureAlgorithmOnTheWire() throws ConnectorException {
        stubPost(BASE + "/computeDtbs", "{ \"dtbs\": \"AQID\", \"formattingContext\": \"BAUG\" }");
        stubPost(BASE + "/embedSignatureValue", "{ \"signedDocument\": \"AQID\" }");

        client.computeDtbs(connector, padesRequest());
        client.embedSignatureValue(connector, embedSignatureValueRequest());

        for (String operation : List.of("/computeDtbs", "/embedSignatureValue")) {
            mockServer
                    .verify(WireMock
                            .postRequestedFor(WireMock.urlEqualTo(BASE + operation))
                            .withRequestBody(WireMock
                                    .matchingJsonPath("$.signatureAlgorithm",
                                            WireMock.equalTo("SHA256withRSAandMGF1"))));
        }
    }

    @Test
    void computeSignatureTimestampImprint_postsToItsOwnRoute() throws ConnectorException {
        stubPost(BASE + "/computeSignatureTimestampImprint",
                "{ \"imprint\": \"AQID\", \"digestAlgorithm\": \"SHA-256\" }");

        TimestampImprintResponseDto result = client
                .computeSignatureTimestampImprint(connector, new SignedDocumentRequestDto());

        assertArrayEquals(new byte[]{1, 2, 3}, result.getImprint());
        assertEquals(DigestAlgorithm.SHA_256, result.getDigestAlgorithm());
        mockServer.verify(WireMock.postRequestedFor(WireMock.urlEqualTo(BASE + "/computeSignatureTimestampImprint")));
    }

    @Test
    void embedSignatureTimestamp_postsToItsOwnRoute() throws ConnectorException {
        stubPost(BASE + "/embedSignatureTimestamp",
                "{ \"signedDocument\": \"AQID\", \"mediaType\": \"application/pdf\" }");

        SignedDocumentResponseDto result = client.embedSignatureTimestamp(connector, timestampRequest());

        assertArrayEquals(new byte[]{1, 2, 3}, result.getSignedDocument());
        assertEquals("application/pdf", result.getMediaType());
        mockServer.verify(WireMock.postRequestedFor(WireMock.urlEqualTo(BASE + "/embedSignatureTimestamp")));
    }

    /** A 2xx with no body is a connector fault, not an empty result, and must not reach the caller as null. */
    @Test
    void anEmptySuccessBodyIsRejected() {
        mockServer
                .stubFor(WireMock
                        .post(BASE + "/computeDtbs")
                        .willReturn(WireMock
                                .aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)));

        ComputeDtbsRequestDto request = padesRequest();
        assertThrows(IllegalStateException.class, () -> client.computeDtbs(connector, request));
    }

    private static ComputeDtbsRequestDto padesRequest() {
        ComputeDtbsRequestDto request = new ComputeDtbsRequestDto();
        request.setFamily("pades");
        request.setDocument(new InlineDocumentTransferDto(new byte[]{1, 2, 3}));
        request.setSignerCertificateChain(List.of(new byte[]{9}));
        request.setSigningTime(OffsetDateTime.parse("2026-08-11T10:15:30Z"));
        request.setSignatureAlgorithm(SignatureAlgorithm.SHA256_WITH_RSA_PSS);
        request.setFormattingAttributes(List.of());
        return request;
    }

    private static EmbedSignatureValueRequestDto embedSignatureValueRequest() {
        EmbedSignatureValueRequestDto request = new EmbedSignatureValueRequestDto();
        request.setSignatureValue(new byte[]{1});
        request.setSignatureAlgorithm(SignatureAlgorithm.SHA256_WITH_RSA_PSS);
        request.setFormattingContext(new byte[]{2});
        return request;
    }

    private static EmbedTimestampRequestDto timestampRequest() {
        EmbedTimestampRequestDto request = new EmbedTimestampRequestDto();
        request.setSignedDocument(new byte[]{9});
        request.setTimestampToken(new byte[]{8});
        return request;
    }

    private void stubPost(String path, String json) {
        mockServer
                .stubFor(WireMock
                        .post(path)
                        .willReturn(WireMock
                                .aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                                .withBody(json)));
    }
}
