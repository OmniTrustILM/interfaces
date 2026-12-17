package com.otilm.api.interfaces.connector.signing.v2;

import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pins the wire surface of {@link ContentSigningController} against hard-coded expectations, so a typo in a route or a
 * silently changed verb fails the build rather than shipping to four connector implementations.
 */
class ContentSigningControllerContractTest {

    private static final String BASE_PATH = "/v2/signatureProvider/contentSigning";

    /** The ladder operations, each of which owns an attribute companion and an enum code. */
    private static final Map<String, String> EXPECTED_OPERATION_PATHS = Map
            .ofEntries(Map.entry("computeDtbs", "/computeDtbs"),
                    Map.entry("embedSignatureValue", "/embedSignatureValue"),
                    Map.entry("computeSignatureTimestampImprint", "/computeSignatureTimestampImprint"),
                    Map.entry("embedSignatureTimestamp", "/embedSignatureTimestamp"));

    /** The operation description is where a connector author learns who chooses the algorithm, so it is pinned. */
    @Test
    void theOperationsSayWhoChoosesTheSignatureAlgorithm() {
        String computeDtbs = operationDescription("computeDtbs");
        assertTrue(computeDtbs.contains("The platform also supplies signatureAlgorithm"),
                "computeDtbs does not say that the platform supplies the algorithm");
        assertTrue(computeDtbs.contains("MUST NOT substitute one of its own"),
                "computeDtbs does not forbid the connector substituting an algorithm of its own");

        String embed = operationDescription("embedSignatureValue");
        assertTrue(embed.contains("the same value the platform gave computeDtbs"),
                "embedSignatureValue does not say the algorithm is the value computeDtbs was given");
        assertTrue(embed.contains("MUST refuse a request whose algorithm disagrees"),
                "embedSignatureValue does not require refusing compute-to-embed drift");
    }

    /** Drift is its own error code, so an operator can alert on it apart from a caller's bad field. */
    @Test
    void embedSignatureValueDocumentsContextMismatchAmongItsUnprocessableCodes() {
        String description = unprocessableDescription("embedSignatureValue");

        assertTrue(description.contains("`CONTEXT_MISMATCH`"),
                "embedSignatureValue does not document CONTEXT_MISMATCH as a 422 code");
        assertTrue(description.contains("formattingContext"),
                "the CONTEXT_MISMATCH entry does not say what the request contradicts");
    }

    /** A connector author learns from this list which code answers a stamp the document cannot take. */
    @Test
    void computeDtbsDocumentsTheStampRefusalsAmongItsUnprocessableCodes() {
        String description = unprocessableDescription("computeDtbs");

        assertTrue(description.contains("`SIGNATURE_PLACEMENT_REJECTED`"),
                "computeDtbs does not document SIGNATURE_PLACEMENT_REJECTED as a 422 code");
        assertTrue(description.contains("`DOCUMENT_SIGNING_FORBIDDEN`"),
                "computeDtbs does not document DOCUMENT_SIGNING_FORBIDDEN as a 422 code");
    }

    /** A certification request on a signed document is the document's refusal, not a parameter's. */
    @Test
    void computeDtbsForbidsCertifyingAnAlreadySignedDocument() {
        String description = unprocessableDescription("computeDtbs");
        String forbidden = description.substring(description.indexOf("`DOCUMENT_SIGNING_FORBIDDEN`"));

        assertTrue(forbidden.substring(0, forbidden.indexOf("\n")).contains("certif"),
                "the DOCUMENT_SIGNING_FORBIDDEN entry does not cover certifying an already signed document");
    }

    /** A connector author learns from this list which code refuses attribute values that fail to merge. */
    @Test
    void computeDtbsDocumentsTheAttributeRefusalAmongItsUnprocessableCodes() {
        assertTrue(unprocessableDescription("computeDtbs").contains("`ATTRIBUTES_REJECTED`"),
                "computeDtbs does not document ATTRIBUTES_REJECTED as a 422 code");
    }

    /** A request-side fault and a merge fault share one code, so a connector author learns both from this entry. */
    @Test
    void computeDtbsRefusesAnUndeclaredSigningRequestAttributeAsAnAttributeRefusal() {
        assertTrue(unprocessableEntry("computeDtbs", "ATTRIBUTES_REJECTED").contains("undeclared"),
                "the ATTRIBUTES_REJECTED entry does not cover a signing request attribute the listing does not "
                        + "declare");
    }

    /** The ATTRIBUTES_REJECTED entry is where a connector author learns to list every refused attribute. */
    @Test
    void everyAttributeRefusalListsItsAttributesAsCauses() {
        for (String operation : List.of("computeDtbs", "computeSignatureTimestampImprint", "embedSignatureTimestamp")) {
            assertTrue(
                    unprocessableEntry(operation, "ATTRIBUTES_REJECTED")
                            .contains("the connector must list each refused attribute in `causes`"),
                    operation + ": the ATTRIBUTES_REJECTED entry does not oblige the connector to list `causes`");
        }
    }

    /** A stamp the connector cannot draw names no single attribute to fix. */
    @Test
    void computeDtbsRefusesAVisibleSignatureItCannotDrawAsUnsupported() {
        assertTrue(unprocessableEntry("computeDtbs", "PARAMETER_UNSUPPORTED").contains("visible signature"),
                "the PARAMETER_UNSUPPORTED entry does not cover a visible signature the connector cannot draw");
    }

    /** Document permissions bind a timestamp revision as they bind a signature. */
    @Test
    void theSignatureTimestampPairDocumentsTheDocumentsRefusal() {
        for (String methodName : List.of("computeSignatureTimestampImprint", "embedSignatureTimestamp")) {
            assertTrue(unprocessableDescription(methodName).contains("`DOCUMENT_SIGNING_FORBIDDEN`"),
                    methodName + " does not document DOCUMENT_SIGNING_FORBIDDEN as a 422 code");
        }
    }

    /** The compute call refuses before a token is spent, and the embed call refuses a token that does not fit. */
    @Test
    void theSignatureTimestampPairRefusesASignatureThatCannotHoldItsTimestamp() {
        for (String methodName : List.of("computeSignatureTimestampImprint", "embedSignatureTimestamp")) {
            assertTrue(unprocessableEntry(methodName, "SIGNATURE_TIMESTAMP_PLACEMENT_REJECTED").contains("placement"),
                    methodName + " does not document SIGNATURE_TIMESTAMP_PLACEMENT_REJECTED as a 422 code");
        }
    }

    /** A token over a foreign imprint means the document drifted after its compute step. */
    @Test
    void theTimestampEmbedRefusesATokenOverAnotherImprintAsDrift() {
        assertTrue(unprocessableEntry("embedSignatureTimestamp", "CONTEXT_MISMATCH").contains("imprint"),
                "embedSignatureTimestamp does not refuse a token issued over another imprint as CONTEXT_MISMATCH");
    }

    /** The body reads a malformed family code as a string, so bean validation refuses it as a field rule. */
    @Test
    void everyOperationRefusesAMalformedFamilyAsAFieldRule() {
        for (String methodName : EXPECTED_OPERATION_PATHS.keySet()) {
            assertFalse(responseDescription(methodName, "400").contains("family"),
                    methodName + " documents a malformed family as an unreadable body");
            assertTrue(unprocessableDescription(methodName).contains("malformed family"),
                    methodName + " does not document a malformed family as a field rule");
        }
    }

    private static String unprocessableEntry(String methodName, String errorCode) {
        String description = unprocessableDescription(methodName);
        int start = description.indexOf("`" + errorCode + "`");
        assertTrue(start >= 0, methodName + " does not document " + errorCode + " as a 422 code");
        int end = description.indexOf("\n", start);
        return end < 0 ? description.substring(start) : description.substring(start, end);
    }

    private static String unprocessableDescription(String methodName) {
        return responseDescription(methodName, "422");
    }

    private static String responseDescription(String methodName, String responseCode) {
        return Arrays
                .stream(method(methodName).getAnnotation(ApiResponses.class).value())
                .filter(response -> responseCode.equals(response.responseCode()))
                .map(ApiResponse::description)
                .findFirst()
                .orElseThrow(() -> new AssertionError(methodName + " documents no " + responseCode + " at all"));
    }

    private static String operationDescription(String methodName) {
        Operation operation = method(methodName).getAnnotation(Operation.class);
        assertNotNull(operation, methodName + " carries no @Operation");
        return operation.description();
    }

    @Test
    void basePathIsPinned() {
        RequestMapping mapping = ContentSigningController.class.getAnnotation(RequestMapping.class);
        assertNotNull(mapping, "missing @RequestMapping on ContentSigningController");
        assertArrayEquals(new String[]{BASE_PATH}, mapping.value());
    }

    @Test
    void everyOperationIsMappedToItsExpectedPath() {
        for (Map.Entry<String, String> expected : EXPECTED_OPERATION_PATHS.entrySet()) {
            PostMapping mapping = method(expected.getKey()).getAnnotation(PostMapping.class);
            assertNotNull(mapping, "missing @PostMapping on " + expected.getKey());
            assertArrayEquals(new String[]{expected.getValue()}, mapping.path(), expected.getKey());
        }
    }

    @Test
    void everyOperationSpeaksJson() {
        for (String name : EXPECTED_OPERATION_PATHS.keySet()) {
            PostMapping mapping = method(name).getAnnotation(PostMapping.class);
            assertArrayEquals(new String[]{MediaType.APPLICATION_JSON_VALUE}, mapping.consumes(), name + " consumes");
            assertArrayEquals(new String[]{MediaType.APPLICATION_JSON_VALUE}, mapping.produces(), name + " produces");
        }
    }

    /** Every operation returns its result directly, so every documented success is a plain 200 with a body. */
    @Test
    void everyOperationAnswersSynchronously() {
        for (Method m : ContentSigningController.class.getDeclaredMethods()) {
            List<String> documented = Arrays
                    .stream(m.getAnnotation(ApiResponses.class).value())
                    .map(ApiResponse::responseCode)
                    .filter(code -> code.startsWith("2"))
                    .toList();
            assertTrue(!documented.isEmpty(), "no 2xx documented on " + m.getName());
            assertEquals(List.of("200"), documented, m.getName() + " documents an unexpected success code");

            ResponseStatus status = m.getAnnotation(ResponseStatus.class);
            if (status != null) {
                assertEquals(HttpStatus.OK, status.value(),
                        m.getName() + " declares a @ResponseStatus that contradicts its documented success code");
            }
        }
    }

    @Test
    void theContractDeclaresExactlyTheExpectedOperations() {
        assertEquals(EXPECTED_OPERATION_PATHS.size(), ContentSigningController.class.getDeclaredMethods().length,
                "ContentSigningController declares operations this test does not pin");
    }

    /** A POST route that drifted from its code would leave the attribute route configuring a different operation. */
    @Test
    void everyOperationPostsToItsOwnEnumCode() {
        Set<String> mapped = Set.copyOf(EXPECTED_OPERATION_PATHS.values());
        Set<String> fromEnum = Arrays
                .stream(SignatureFormattingOperation.values())
                .map(op -> "/" + op.getCode())
                .collect(Collectors.toSet());

        assertEquals(fromEnum, mapped, "SignatureFormattingOperation codes and the controller's POST routes disagree");
    }

    /** One body shape serves every family code. */
    @Test
    void everyOperationTakesAConcreteRequest() {
        for (String name : EXPECTED_OPERATION_PATHS.keySet()) {
            Class<?> body = method(name).getParameterTypes()[0];
            assertFalse(Modifier.isAbstract(body.getModifiers()),
                    name + " takes " + body.getSimpleName() + ", which is abstract");
        }
    }

    private static Method method(String name) {
        return Arrays
                .stream(ContentSigningController.class.getDeclaredMethods())
                .filter(m -> m.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no method named " + name));
    }

    @Test
    void everyDeclaredMethodIsPinnedByName() {
        for (Method m : ContentSigningController.class.getDeclaredMethods()) {
            assertTrue(EXPECTED_OPERATION_PATHS.containsKey(m.getName()), "unpinned method " + m.getName());
        }
    }
}
