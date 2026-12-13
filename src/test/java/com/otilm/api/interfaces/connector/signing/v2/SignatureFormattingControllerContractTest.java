package com.otilm.api.interfaces.connector.signing.v2;

import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingAttributesDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pins the wire surface of {@link SignatureFormattingController} against hard-coded expectations, so a typo in a route
 * or a silently changed verb fails the build rather than shipping to every formatting connector.
 */
class SignatureFormattingControllerContractTest {

    private static final String BASE_PATH = "/v2/signatureProvider/formatting";

    private static final Map<String, String> EXPECTED_POST_PATHS = Map
            .of("validateFormattingProfile", "/validateProfile");

    private static final Map<String, String> EXPECTED_GET_PATHS = Map
            .of("listFormattingAttributes", "/{operation}/attributes", "getFormattingDeclaration", "/declaration");

    @Test
    void basePathIsPinned() {
        RequestMapping mapping = SignatureFormattingController.class.getAnnotation(RequestMapping.class);
        assertNotNull(mapping, "missing @RequestMapping on SignatureFormattingController");
        assertArrayEquals(new String[]{BASE_PATH}, mapping.value());
    }

    @Test
    void everyOperationIsMappedToItsExpectedPath() {
        for (Map.Entry<String, String> expected : EXPECTED_POST_PATHS.entrySet()) {
            PostMapping mapping = method(expected.getKey()).getAnnotation(PostMapping.class);
            assertNotNull(mapping, "missing @PostMapping on " + expected.getKey());
            assertArrayEquals(new String[]{expected.getValue()}, mapping.path(), expected.getKey());
        }

        for (Map.Entry<String, String> expected : EXPECTED_GET_PATHS.entrySet()) {
            GetMapping mapping = method(expected.getKey()).getAnnotation(GetMapping.class);
            assertNotNull(mapping, "missing @GetMapping on " + expected.getKey());
            assertArrayEquals(new String[]{expected.getValue()}, mapping.path(), expected.getKey());
        }
    }

    @Test
    void everyOperationSpeaksJson() {
        for (String name : EXPECTED_POST_PATHS.keySet()) {
            PostMapping mapping = method(name).getAnnotation(PostMapping.class);
            assertArrayEquals(new String[]{MediaType.APPLICATION_JSON_VALUE}, mapping.consumes(), name + " consumes");
            assertArrayEquals(new String[]{MediaType.APPLICATION_JSON_VALUE}, mapping.produces(), name + " produces");
        }

        for (String name : EXPECTED_GET_PATHS.keySet()) {
            GetMapping mapping = method(name).getAnnotation(GetMapping.class);
            assertArrayEquals(new String[]{MediaType.APPLICATION_JSON_VALUE}, mapping.produces(), name + " produces");
        }
    }

    /** Every route returns its result directly, so every documented success is a plain 200 with a body. */
    @Test
    void everyOperationAnswersSynchronously() {
        for (Method m : SignatureFormattingController.class.getDeclaredMethods()) {
            List<String> documented = Arrays
                    .stream(m.getAnnotation(ApiResponses.class).value())
                    .map(ApiResponse::responseCode)
                    .filter(code -> code.startsWith("2"))
                    .toList();
            assertEquals(List.of("200"), documented, m.getName() + " documents an unexpected success code");
        }
    }

    /** The split decides which values a signing request may set. A bare array would lose it. */
    @Test
    void theListingReturnsSigningProfileAndSigningRequestAttributesApart() {
        assertEquals(SignatureFormattingAttributesDto.class, method("listFormattingAttributes").getReturnType());
    }

    /** The platform refuses a listing that breaks these rules. A connector author finds them only here. */
    @Test
    void theListingStatesTheRulesThePlatformChecks() {
        String description = operationDescription("listFormattingAttributes");

        assertTrue(description.contains("may name its permission group in the optional `properties.group`"),
                "the listing does not say how a signing request attribute names its group");
        assertTrue(
                description
                        .contains("Every signing request attribute must be a data attribute whose name appears only in "
                                + "`signingRequestAttributes` across the operations a Signing Profile reaches"),
                "the listing does not confine a signing request attribute to data attributes and to "
                        + "signingRequestAttributes");
        assertTrue(description.contains("no group may share a signing request attribute's name"),
                "the listing does not keep group names apart from signing request attribute names");
    }

    /** A connector reports an unusable profile as errors in its 200 answer. */
    @Test
    void validateProfileRefusesOnlyARequestItCannotProcess() {
        assertTrue(unprocessableEntry("validateFormattingProfile", "PARAMETER_UNSUPPORTED").contains("family"));
        assertTrue(unprocessableEntry("validateFormattingProfile", "VALIDATION_FAILED")
                .contains("allowedSigningRequestAttributes"));
        assertFalse(unprocessableDescription("validateFormattingProfile").contains("ATTRIBUTES_REJECTED"),
                "validateFormattingProfile refuses a profile's values instead of reporting them as errors");
        assertTrue(operationDescription("validateFormattingProfile").contains("errors in a 200"));
    }

    /** The platform stores the modes with the profile and enforces them on every signing request. */
    @Test
    void validateProfileBoundsItsTransferModesByTheDeclaration() {
        assertTrue(operationDescription("validateFormattingProfile")
                .contains("every transfer mode it names MUST be among the transfer modes the family declares"));
    }

    /** The body reads a malformed family code as a string, so bean validation refuses it as a field rule. */
    @Test
    void validateProfileRefusesAMalformedFamilyAsAFieldRule() {
        assertFalse(responseDescription("validateFormattingProfile", "400").contains("family"),
                "validateFormattingProfile documents a malformed family as an unreadable body");
        assertTrue(unprocessableDescription("validateFormattingProfile").contains("malformed family"),
                "validateFormattingProfile does not document a malformed family as a field rule");
    }

    @Test
    void theContractDeclaresExactlyTheExpectedOperations() {
        assertEquals(EXPECTED_POST_PATHS.size() + EXPECTED_GET_PATHS.size(),
                SignatureFormattingController.class.getDeclaredMethods().length,
                "SignatureFormattingController declares operations this test does not pin");
    }

    @Test
    void everyDeclaredMethodIsPinnedByName() {
        for (Method m : SignatureFormattingController.class.getDeclaredMethods()) {
            assertTrue(EXPECTED_POST_PATHS.containsKey(m.getName()) || EXPECTED_GET_PATHS.containsKey(m.getName()),
                    "unpinned method " + m.getName());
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

    private static Method method(String name) {
        return Arrays
                .stream(SignatureFormattingController.class.getDeclaredMethods())
                .filter(m -> m.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no method named " + name));
    }
}
