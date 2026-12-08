package com.otilm.api.clients.signing.v2;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.otilm.api.clients.BaseApiClient;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.model.client.attribute.RequestAttributeV3;
import com.otilm.api.model.common.attribute.v3.content.StringAttributeContentV3;
import com.otilm.api.model.common.signature.DocumentTransferMode;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingAttributesDto;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileRequestDto;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileResponseDto;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.SignatureFormattingDeclarationDto;
import com.otilm.api.model.core.connector.ConnectorDto;
import com.otilm.api.model.core.connector.ConnectorStatus;
import com.otilm.api.testsupport.ValidatorFixture;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Routes are literals here and constants in {@link SignatureFormattingPathsTest}. Keep it that way: the literals are
 * the independent pin on the constants.
 */
class SignatureFormattingApiClientTest {

    private static final String BASE = "/v2/signatureProvider/formatting";

    @AutoClose
    private static final ValidatorFixture VALIDATORS = new ValidatorFixture();

    private static WireMockServer mockServer;

    private SignatureFormattingApiClient client;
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
        client = new SignatureFormattingApiClient(BaseApiClient.prepareWebClient(), null, VALIDATORS.validator());

        connector = new ConnectorDto();
        connector.setName("ades-connector-under-test");
        connector.setUrl("http://localhost:" + mockServer.port());
        connector.setStatus(ConnectorStatus.CONNECTED);
    }

    @Test
    void getFormattingDeclaration_readsTheDeclarationRoute() throws ConnectorException {
        stubGet(BASE + "/declaration", """
                { "families": [ { "code": "pades", "label": "PAdES",
                  "levels": [ { "level": "signed", "name": "PAdES-B-B" } ], "transferModes": [ "inline" ] } ] }
                """);

        SignatureFormattingDeclarationDto result = client.getFormattingDeclaration(connector);

        assertEquals("pades", result.getFamilies().get(0).getCode());
    }

    @Test
    void getFormattingDeclaration_reportsAnEmptyBodyAsAConnectorFault() {
        stubGet(BASE + "/declaration", "");

        ConnectorException fault = assertThrows(ConnectorException.class,
                () -> client.getFormattingDeclaration(connector));

        assertEquals("Connector returned an empty body for getFormattingDeclaration", fault.getMessage());
    }

    @Test
    void getFormattingDeclaration_reportsADeclarationBreakingItsRulesAsAConnectorFault() {
        stubGet(BASE + "/declaration", """
                { "families": [ { "code": "pades", "label": "PAdES",
                  "levels": [ { "level": "timestamped", "name": "PAdES-B-T" } ], "transferModes": [ "inline" ] } ] }
                """);

        ConnectorException fault = assertThrows(ConnectorException.class,
                () -> client.getFormattingDeclaration(connector));

        assertEquals("Connector returned an invalid formatting declaration: families[0].levels: must run up from "
                + "SIGNED without a gap, but TIMESTAMPED comes where SIGNED belongs", fault.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{ \"families\": [] }"})
    void getFormattingDeclaration_reportsADeclarationWithoutFamiliesAsAConnectorFault(String familiesless) {
        stubGet(BASE + "/declaration", familiesless);

        ConnectorException fault = assertThrows(ConnectorException.class,
                () -> client.getFormattingDeclaration(connector));

        assertEquals("Connector returned an invalid formatting declaration: families: must not be empty",
                fault.getMessage());
    }

    @Test
    void listFormattingAttributes_readsBothListsFromTheOperationsOwnRoute() throws ConnectorException {
        String json = """
                {
                  "signingProfileAttributes": [
                    { "uuid": "11111111-1111-1111-1111-111111111111", "name": "signaturePacking", "type": "data",
                      "contentType": "string", "version": 3 }
                  ],
                  "signingRequestAttributes": [
                    { "uuid": "22222222-2222-2222-2222-222222222222", "name": "reason", "type": "data",
                      "contentType": "string", "version": 3 }
                  ]
                }
                """;
        stubGet(BASE + "/computeDtbs/attributes?family=pades", json);

        SignatureFormattingAttributesDto result = client
                .listFormattingAttributes(connector, SignatureFormattingOperation.COMPUTE_DTBS, "pades");

        assertEquals("signaturePacking", result.getSigningProfileAttributes().getFirst().getName());
        assertEquals("reason", result.getSigningRequestAttributes().getFirst().getName());
    }

    @Test
    void listFormattingAttributes_bindsTheOperationWireCodeIntoThePath() throws ConnectorException {
        stubGet(BASE + "/embedSignatureTimestamp/attributes?family=pades", """
                { "signingProfileAttributes": [], "signingRequestAttributes": [] }
                """);

        SignatureFormattingAttributesDto result = client
                .listFormattingAttributes(connector, SignatureFormattingOperation.EMBED_SIGNATURE_TIMESTAMP, "pades");

        assertEquals(List.of(), result.getSigningProfileAttributes());
    }

    @Test
    void listFormattingAttributes_sendsTheFamilyAsAQueryParameter() throws ConnectorException {
        mockServer
                .stubFor(WireMock
                        .get(WireMock.urlPathEqualTo(BASE + "/computeDtbs/attributes"))
                        .withQueryParam("family", WireMock.equalTo("xades"))
                        .willReturn(WireMock
                                .aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                                .withBody("{ \"signingProfileAttributes\": [], \"signingRequestAttributes\": [] }")));

        SignatureFormattingAttributesDto result = client
                .listFormattingAttributes(connector, SignatureFormattingOperation.COMPUTE_DTBS, "xades");

        assertEquals(List.of(), result.getSigningRequestAttributes());
    }

    @Test
    void listFormattingAttributes_reportsAnEmptyBodyAsAConnectorFault() {
        stubGet(BASE + "/computeDtbs/attributes?family=pades", "");

        ConnectorException fault = assertThrows(ConnectorException.class,
                () -> client.listFormattingAttributes(connector, SignatureFormattingOperation.COMPUTE_DTBS, "pades"));

        assertEquals("Connector returned an empty body for listFormattingAttributes", fault.getMessage());
    }

    /** A Go connector serializes an unset list as null. The client reports that as a connector fault. */
    @Test
    void listFormattingAttributes_reportsANullListAsAConnectorFault() {
        stubGet(BASE + "/embedSignatureValue/attributes?family=pades", """
                { "signingProfileAttributes": [], "signingRequestAttributes": null }
                """);

        ConnectorException fault = assertThrows(ConnectorException.class, () -> client
                .listFormattingAttributes(connector, SignatureFormattingOperation.EMBED_SIGNATURE_VALUE, "pades"));

        assertEquals("Connector returned an invalid formatting attribute listing: "
                + "signingRequestAttributes: must not be null", fault.getMessage());
    }

    @Test
    void validateFormattingProfile_postsTheProfileToItsOwnRoute() throws ConnectorException {
        stubPost(BASE + "/validateProfile", """
                { "errors": [], "transferModes": [ "inline" ] }
                """);

        ValidateSigningProfileResponseDto result = client
                .validateFormattingProfile(connector, validateProfileRequest());

        assertEquals(Set.of(DocumentTransferMode.INLINE), result.getTransferModes());
        mockServer
                .verify(WireMock
                        .postRequestedFor(WireMock.urlEqualTo(BASE + "/validateProfile"))
                        .withRequestBody(WireMock.matchingJsonPath("$.family", WireMock.equalTo("pades")))
                        .withRequestBody(WireMock
                                .matchingJsonPath("$.allowedSigningRequestAttributes[0]",
                                        WireMock.equalTo("signatureContext"))));
    }

    /** A Go connector decodes only v3 attributes. A Java connector or WireMock accepts both versions. */
    @Test
    void validateFormattingProfile_sendsTheProfileValuesAsV3Attributes() throws ConnectorException {
        stubPost(BASE + "/validateProfile", "{ \"errors\": [], \"transferModes\": [ \"inline\" ] }");
        ValidateSigningProfileRequestDto request = validateProfileRequest();
        RequestAttributeV3 font = new RequestAttributeV3();
        font.setName("font");
        font.setContent(List.of(new StringAttributeContentV3("DejaVuSans")));
        request.setFormattingAttributes(List.of(font));

        client.validateFormattingProfile(connector, request);

        mockServer
                .verify(WireMock
                        .postRequestedFor(WireMock.urlEqualTo(BASE + "/validateProfile"))
                        .withRequestBody(
                                WireMock.matchingJsonPath("$.formattingAttributes[0].version", WireMock.equalTo("v3")))
                        .withRequestBody(
                                WireMock.matchingJsonPath("$.formattingAttributes[0].content[0].contentType")));
    }

    @Test
    void validateFormattingProfile_returnsTheProblemsTheConnectorFound() throws ConnectorException {
        stubPost(BASE + "/validateProfile", """
                { "errors": [ { "attributeName": "font", "reason": "The font file cannot be parsed" } ],
                  "transferModes": [] }
                """);

        ValidateSigningProfileResponseDto result = client
                .validateFormattingProfile(connector, validateProfileRequest());

        assertEquals("font", result.getErrors().getFirst().getAttributeName());
        assertEquals("The font file cannot be parsed", result.getErrors().getFirst().getReason());
    }

    @Test
    void validateFormattingProfile_reportsAnEmptyBodyAsAConnectorFault() {
        stubPost(BASE + "/validateProfile", "");

        ConnectorException fault = assertThrows(ConnectorException.class,
                () -> client.validateFormattingProfile(connector, validateProfileRequest()));

        assertEquals("Connector returned an empty body for validateFormattingProfile", fault.getMessage());
    }

    @Test
    void validateFormattingProfile_reportsAValidProfileWithoutTransferModesAsAConnectorFault() {
        stubPost(BASE + "/validateProfile", "{ \"errors\": [], \"transferModes\": [] }");

        ConnectorException fault = assertThrows(ConnectorException.class,
                () -> client.validateFormattingProfile(connector, validateProfileRequest()));

        assertEquals("Connector returned an invalid profile validation result: transferModeNamedForValidProfile: "
                + "transferModes must name at least one mode when errors is empty", fault.getMessage());
    }

    @Test
    void validateFormattingProfile_reportsAnOmittedErrorListAsAConnectorFault() {
        stubPost(BASE + "/validateProfile", "{ \"transferModes\": [ \"inline\" ] }");

        ConnectorException fault = assertThrows(ConnectorException.class,
                () -> client.validateFormattingProfile(connector, validateProfileRequest()));

        assertEquals("Connector returned an invalid profile validation result: errors: "
                + "errors may be an empty list, but must be present", fault.getMessage());
    }

    @Test
    void validateFormattingProfile_reportsAnOmittedTransferModeSetAsAConnectorFault() {
        stubPost(BASE + "/validateProfile", """
                { "errors": [ { "attributeName": "font", "reason": "The font file cannot be parsed" } ] }
                """);

        ConnectorException fault = assertThrows(ConnectorException.class,
                () -> client.validateFormattingProfile(connector, validateProfileRequest()));

        assertEquals("Connector returned an invalid profile validation result: transferModes: "
                + "transferModes may be an empty set, but must be present", fault.getMessage());
    }

    @Test
    void validateFormattingProfile_reportsAnErrorWithoutItsAttributeAsAConnectorFault() {
        stubPost(BASE + "/validateProfile", """
                { "errors": [ { "reason": "The font file cannot be parsed" } ], "transferModes": [] }
                """);

        ConnectorException fault = assertThrows(ConnectorException.class,
                () -> client.validateFormattingProfile(connector, validateProfileRequest()));

        assertEquals("Connector returned an invalid profile validation result: errors[0].attributeName: "
                + "attributeName is required", fault.getMessage());
    }

    private static ValidateSigningProfileRequestDto validateProfileRequest() {
        ValidateSigningProfileRequestDto request = new ValidateSigningProfileRequestDto();
        request.setFamily("pades");
        request.setFormattingAttributes(List.of());
        request.setAllowedSigningRequestAttributes(Set.of("signatureContext"));
        return request;
    }

    private void stubGet(String path, String json) {
        mockServer
                .stubFor(WireMock
                        .get(path)
                        .willReturn(WireMock
                                .aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                                .withBody(json)));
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
