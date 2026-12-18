package com.otilm.api.interfaces.core.web;

import com.otilm.api.model.common.ErrorMessageDto;
import com.otilm.api.model.common.error.ProblemDto;
import com.otilm.api.model.common.signature.SignatureLevel;
import com.otilm.api.model.common.validation.SignatureFamilyFormat;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingAttributesDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.constraints.Pattern;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.ValueConstants;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pins the signing-profile routes the admin UI and Core build against to their annotation values. A changed path, verb,
 * parameter or response shape has to fail a build rather than surface as an empty form or a broken client.
 */
class SigningProfileControllerContractTest {

    private static final String TIMESTAMPING_PATH = "/signatureFormattingConnectors/{connectorUuid}/formattingAttributes";

    private static final String CONTENT_SIGNING_PATH = "/signatureFormattingConnectors/{connectorUuid}/contentSigningAttributes";

    private static Method method(String name) {
        return Arrays
                .stream(SigningProfileController.class.getDeclaredMethods())
                .filter(m -> m.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("SigningProfileController declares no method named " + name));
    }

    private static Parameter parameterOfType(Method method, Class<?> type) {
        return Arrays
                .stream(method.getParameters())
                .filter(p -> p.getType() == type)
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        method.getName() + " declares no " + type.getSimpleName() + " parameter"));
    }

    @Test
    void contentSigningDiscoveryIsItsOwnRouteBesideTheTimestampingOne() {
        // given
        Method contentSigning = method("listSignatureFormattingConnectorContentSigningAttributes");
        Method timestamping = method("listSignatureFormattingConnectorAttributes");

        // when
        GetMapping contentSigningMapping = contentSigning.getAnnotation(GetMapping.class);
        GetMapping timestampingMapping = timestamping.getAnnotation(GetMapping.class);

        // then
        assertNotNull(contentSigningMapping, "content signing discovery must be a GET");
        assertArrayEquals(new String[]{CONTENT_SIGNING_PATH}, contentSigningMapping.path());
        assertArrayEquals(new String[]{MediaType.APPLICATION_JSON_VALUE}, contentSigningMapping.produces());
        assertNotNull(timestampingMapping, "the timestamping route must stay a GET");
        assertArrayEquals(new String[]{TIMESTAMPING_PATH}, timestampingMapping.path(),
                "the timestamping route keeps its own path");
    }

    @Test
    void contentSigningDiscoveryReturnsSigningProfileAndSigningRequestAttributesApart() {
        // given
        Method contentSigning = method("listSignatureFormattingConnectorContentSigningAttributes");

        // when
        Class<?> returnType = contentSigning.getReturnType();

        // then
        assertEquals(SignatureFormattingAttributesDto.class, returnType);
    }

    /**
     * Both are unsaved form state at the only moments discovery is called, so the endpoint has no stored value to fall
     * back on and must not invent one.
     */
    @Test
    void familyAndLevelAreRequiredQueryParameters() {
        // given
        Method contentSigning = method("listSignatureFormattingConnectorContentSigningAttributes");

        // when
        RequestParam family = parameterOfType(contentSigning, String.class).getAnnotation(RequestParam.class);
        RequestParam level = parameterOfType(contentSigning, SignatureLevel.class).getAnnotation(RequestParam.class);

        // then
        assertNotNull(family, "family must be a request parameter");
        assertNotNull(level, "level must be a request parameter");
        assertTrue(family.required(), "family must be required");
        assertTrue(level.required(), "level must be required");
        assertEquals(ValueConstants.DEFAULT_NONE, family.defaultValue(),
                "a default would make family omittable, which is the invented value this endpoint must not have");
        assertEquals(ValueConstants.DEFAULT_NONE, level.defaultValue(),
                "a default would make level omittable, which is the invented value this endpoint must not have");
    }

    @Test
    void theLevelIsPublishedAsTheLevelQueryParameter() {
        // given
        Method contentSigning = method("listSignatureFormattingConnectorContentSigningAttributes");

        // when
        Parameter level = parameterOfType(contentSigning, SignatureLevel.class);

        // then
        assertEquals("level", level.getName());
    }

    @Test
    void familyIsCheckedAgainstTheFamilyCodeFormat() {
        // given
        Method contentSigning = method("listSignatureFormattingConnectorContentSigningAttributes");

        // when
        Pattern pattern = parameterOfType(contentSigning, String.class).getAnnotation(Pattern.class);

        // then
        assertNotNull(pattern, "family must carry the family code pattern");
        assertEquals(SignatureFamilyFormat.REGEX, pattern.regexp());
    }

    @Test
    void theConnectorIsAPathVariableAndTheProfileAnOptionalQueryParameter() {
        // given
        Method contentSigning = method("listSignatureFormattingConnectorContentSigningAttributes");

        // when
        List<Parameter> uuidParameters = Arrays
                .stream(contentSigning.getParameters())
                .filter(p -> p.getType() == UUID.class)
                .toList();

        // then
        assertEquals(2, uuidParameters.size(), "the connector and the authorizing profile are the two UUID inputs");
        assertNotNull(uuidParameters.get(0).getAnnotation(PathVariable.class), "the connector rides the path");
        RequestParam signingProfileUuid = uuidParameters.get(1).getAnnotation(RequestParam.class);
        assertNotNull(signingProfileUuid, "signingProfileUuid must be a request parameter");
        assertFalse(signingProfileUuid.required(),
                "signingProfileUuid is authorization-only, so a create-time form can omit it");
    }

    /**
     * Discovery reuses the save-time aggregation, so the rejections a form can provoke — a name declared twice with two
     * definitions, an unadvertised family, a level the connector does not declare, and a level this platform version
     * cannot execute — reach the caller as a 422.
     */
    @Test
    void contentSigningDiscoveryDocumentsTheSaveTimeRejection() {
        // given
        Method contentSigning = method("listSignatureFormattingConnectorContentSigningAttributes");

        // when
        Set<String> documentedStatuses = Arrays
                .stream(contentSigning.getAnnotation(ApiResponses.class).value())
                .map(ApiResponse::responseCode)
                .collect(Collectors.toSet());

        // then
        assertEquals(Set.of("200", "400", "404", "422", "502", "503"), documentedStatuses);
    }

    @Test
    void theOperationIdNamesTheContentSigningContract() {
        // given
        Method contentSigning = method("listSignatureFormattingConnectorContentSigningAttributes");

        // when
        Operation operation = contentSigning.getAnnotation(Operation.class);

        // then
        assertEquals("listSignatureFormattingConnectorContentSigningAttributes", operation.operationId(),
                "the generated client method name is contract");
        assertTrue(operation.description().contains("the descriptors of the given family"),
                "the description must state that family selects the descriptors, which callers cannot infer");
    }

    @Test
    void ilmNativeActivationPairIsPatchedAndAnswersNoContent() {
        // given
        Method activate = method("activateIlmNative");
        Method deactivate = method("deactivateIlmNative");

        // when
        String[] activatePath = activate.getAnnotation(PatchMapping.class).path();
        String[] deactivatePath = deactivate.getAnnotation(PatchMapping.class).path();

        // then
        assertArrayEquals(new String[]{"/{uuid}/protocols/ilmNative/activate"}, activatePath);
        assertArrayEquals(new String[]{"/{uuid}/protocols/ilmNative/deactivate"}, deactivatePath);
        assertEquals(HttpStatus.NO_CONTENT, activate.getAnnotation(ResponseStatus.class).value());
        assertEquals(HttpStatus.NO_CONTENT, deactivate.getAnnotation(ResponseStatus.class).value());
        assertEquals("ILM Native API activated", documented(activate, "204").description());
        assertEquals("ILM Native API deactivated", documented(deactivate, "204").description());
        for (Method operation : List.of(activate, deactivate)) {
            ApiResponse notFound = documented(operation, "404");
            assertEquals("Signing Profile not found", notFound.description());
            assertEquals(ErrorMessageDto.class, notFound.content()[0].schema().implementation());
        }
        String activation = activate.getAnnotation(Operation.class).description();
        for (String refusal : List
                .of("on a timestamping profile", "on a profile that uses delegated signing",
                        "on a raw-signing profile whose signing key signs, or has signed, for a content-signing or "
                                + "timestamping profile, including through another certificate on the same key")) {
            assertTrue(activation.contains(refusal), "activateIlmNative omits '" + refusal + "': " + activation);
        }
        ApiResponse unprocessable = documented(activate, "422");
        assertEquals("Unprocessable Content", unprocessable.description());
        assertEquals(String.class, unprocessable.content()[0].array().schema().implementation(),
                "Core renders a validation failure as an array of messages");
    }

    @Test
    void disableDocumentsItsValidationFailure() {
        // given
        Method disable = method("disableSigningProfile");

        // when
        ApiResponse unprocessable = documented(disable, "422");

        // then
        assertEquals("Unprocessable Content", unprocessable.description());
        assertEquals(String.class, unprocessable.content()[0].array().schema().implementation(),
                "Core renders a validation failure as an array of messages");
    }

    @Test
    void createAndUpdateAnswerARefusalWithAProblemDocument() {
        for (String operation : List.of("createSigningProfile", "updateSigningProfile")) {
            // given
            Method save = method(operation);

            // when
            Content content = documented(save, "422").content()[0];

            // then
            assertEquals(MediaType.APPLICATION_PROBLEM_JSON_VALUE, content.mediaType(), operation);
            assertEquals(ProblemDto.class, content.schema().implementation(), operation);
        }
    }

    @Test
    void contentSigningDiscoveryAnswersARefusalWithAnArrayOfMessages() {
        // given
        Method contentSigning = method("listSignatureFormattingConnectorContentSigningAttributes");

        // when
        ApiResponse unprocessable = documented(contentSigning, "422");

        // then
        assertEquals(String.class, unprocessable.content()[0].array().schema().implementation(),
                "discovery answers a refusal as an array of messages");
    }

    @Test
    void bulkDisableReportsEachProfileItCannotDisable() {
        // given
        Method bulkDisable = method("bulkDisableSigningProfiles");

        // when
        String description = bulkDisable.getAnnotation(Operation.class).description();

        // then
        assertTrue(description.contains("a failure for each Signing Profile that cannot be disabled"),
                "bulkDisableSigningProfiles omits its per-profile failures: " + description);
    }

    private static ApiResponse documented(Method operation, String status) {
        return Arrays
                .stream(operation.getAnnotation(ApiResponses.class).value())
                .filter(r -> r.responseCode().equals(status))
                .findFirst()
                .orElseThrow(() -> new AssertionError(operation.getName() + " documents no " + status + " response"));
    }
}
