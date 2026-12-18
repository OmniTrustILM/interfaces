package com.otilm.api.model.connector.signatures.formatting.v2;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.model.common.signature.DocumentTransferMode;
import com.otilm.api.testsupport.ValidatorFixture;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidateSigningProfileDtoTest {

    @AutoClose
    private static final ValidatorFixture VALIDATORS = new ValidatorFixture();
    private static final Validator VALIDATOR = VALIDATORS.validator();

    private static final SigningProfileAttributeErrorDto FONT_ERROR = new SigningProfileAttributeErrorDto("font",
            "The font file cannot be parsed");

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void aValidProfileMustNameATransferMode() {
        ValidateSigningProfileResponseDto response = new ValidateSigningProfileResponseDto(List.of(), Set.of());

        assertEquals(Set.of("transferModeNamedForValidProfile"), paths(VALIDATOR.validate(response)));
    }

    @Test
    void aValidProfileNamingItsTransferModesIsAccepted() {
        ValidateSigningProfileResponseDto response = new ValidateSigningProfileResponseDto(List.of(),
                Set.of(DocumentTransferMode.INLINE));

        assertTrue(VALIDATOR.validate(response).isEmpty());
    }

    @Test
    void aProfileWithErrorsMayNameNoTransferMode() {
        ValidateSigningProfileResponseDto response = new ValidateSigningProfileResponseDto(List.of(FONT_ERROR),
                Set.of());

        assertTrue(VALIDATOR.validate(response).isEmpty());
    }

    /**
     * A Go connector serializes an unset list as null. The client must refuse that null rather than read it as empty.
     */
    @Test
    void aResponseRequiresBothLists() {
        ValidateSigningProfileResponseDto response = new ValidateSigningProfileResponseDto(null, null);

        assertEquals(Set.of("errors", "transferModes"), paths(VALIDATOR.validate(response)));
    }

    @Test
    void aResponseRefusesANullError() {
        ValidateSigningProfileResponseDto response = new ValidateSigningProfileResponseDto(
                Collections.singletonList(null), Set.of(DocumentTransferMode.INLINE));

        assertEquals(Set.of("errors must not contain null items"), messages(VALIDATOR.validate(response)));
    }

    @Test
    void aResponseRefusesANullTransferMode() {
        ValidateSigningProfileResponseDto response = new ValidateSigningProfileResponseDto(List.of(FONT_ERROR),
                Collections.singleton(null));

        assertEquals(Set.of("transferModes must not contain null items"), messages(VALIDATOR.validate(response)));
    }

    @Test
    void anErrorMustNameItsAttributeAndReason() {
        ValidateSigningProfileResponseDto response = new ValidateSigningProfileResponseDto(
                List.of(new SigningProfileAttributeErrorDto(" ", null)), Set.of());

        assertEquals(Set.of("errors[0].attributeName", "errors[0].reason"), paths(VALIDATOR.validate(response)));
    }

    @Test
    void theResponseCarriesTransferModesAsWireCodes() throws Exception {
        ValidateSigningProfileResponseDto response = new ValidateSigningProfileResponseDto(List.of(FONT_ERROR),
                Set.of(DocumentTransferMode.DIGEST_ONLY));

        assertEquals("{\"errors\":[{\"attributeName\":\"font\",\"reason\":\"The font file cannot be parsed\"}],"
                + "\"transferModes\":[\"digestOnly\"]}", mapper.writeValueAsString(response));
    }

    @Test
    void anErrorCarriesWhereASigningRequestMaySupplyTheValue() throws Exception {
        SigningProfileAttributeErrorDto error = new SigningProfileAttributeErrorDto("visibleSignature",
                "No placement mode is set", "visible_signature_placement");

        assertEquals("{\"attributeName\":\"visibleSignature\",\"reason\":\"No placement mode is set\","
                + "\"fillableBy\":\"visible_signature_placement\"}", mapper.writeValueAsString(error));
    }

    @Test
    void theResponseReadsFromTheWire() throws Exception {
        ValidateSigningProfileResponseDto response = mapper.readValue("""
                { "errors": [ { "attributeName": "font", "reason": "The font file cannot be parsed" } ],
                  "transferModes": [ "inline" ] }
                """, ValidateSigningProfileResponseDto.class);

        assertEquals("font", response.getErrors().getFirst().getAttributeName());
        assertEquals("The font file cannot be parsed", response.getErrors().getFirst().getReason());
        assertEquals(Set.of(DocumentTransferMode.INLINE), response.getTransferModes());
    }

    @Test
    void aRequestNamingWhatARequestMaySetIsValid() {
        assertTrue(VALIDATOR.validate(validRequest()).isEmpty());
    }

    @Test
    void aRequestRequiresItsAllowedSigningRequestAttributes() {
        ValidateSigningProfileRequestDto request = validRequest();
        request.setAllowedSigningRequestAttributes(null);

        assertEquals(Set.of("allowedSigningRequestAttributes"), paths(VALIDATOR.validate(request)));
    }

    @Test
    void aRequestRefusesABlankAllowedName() {
        ValidateSigningProfileRequestDto request = validRequest();
        request.setAllowedSigningRequestAttributes(Set.of(" "));

        Set<String> paths = paths(VALIDATOR.validate(request));

        assertEquals(1, paths.size());
        assertTrue(paths.iterator().next().startsWith("allowedSigningRequestAttributes"), paths.toString());
    }

    @Test
    void aRequestCarriesItsAllowedNamesOverTheWire() {
        JsonNode json = mapper.valueToTree(validRequest());

        assertEquals("pades", json.path("family").asText());
        assertEquals("signatureContext", json.path("allowedSigningRequestAttributes").get(0).asText());
    }

    private static ValidateSigningProfileRequestDto validRequest() {
        ValidateSigningProfileRequestDto request = new ValidateSigningProfileRequestDto();
        request.setFamily("pades");
        request.setFormattingAttributes(List.of());
        request.setAllowedSigningRequestAttributes(Set.of("signatureContext"));
        return request;
    }

    private static <T> Set<String> messages(Set<ConstraintViolation<T>> violations) {
        return violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.toSet());
    }

    private static <T> Set<String> paths(Set<ConstraintViolation<T>> violations) {
        return violations.stream().map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet());
    }
}
