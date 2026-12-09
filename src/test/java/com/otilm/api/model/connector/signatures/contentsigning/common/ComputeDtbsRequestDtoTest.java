package com.otilm.api.model.connector.signatures.contentsigning.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.client.attribute.RequestAttributeV3;
import com.otilm.api.model.common.attribute.common.content.AttributeContentType;
import com.otilm.api.model.common.attribute.v3.content.StringAttributeContentV3;
import com.otilm.api.model.common.enums.cryptography.SignatureAlgorithm;
import com.otilm.api.model.common.signature.SignatureLevel;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class ComputeDtbsRequestDtoTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private static ComputeDtbsRequestDto requestFor(String family) {
        ComputeDtbsRequestDto request = new ComputeDtbsRequestDto();
        request.setFamily(family);
        request.setDocument(new InlineDocumentTransferDto(new byte[]{1, 2, 3}));
        request.setSignerCertificateChain(List.of(new byte[]{9}));
        request.setSigningTime(OffsetDateTime.parse("2026-08-11T10:15:30Z"));
        request.setSignatureAlgorithm(SignatureAlgorithm.SHA256_WITH_RSA);
        request.setTargetLevel(SignatureLevel.SIGNED);
        request.setFormattingAttributes(List.of());
        request.setSigningRequestAttributes(List.of());
        return request;
    }

    private static Stream<String> families() {
        return Stream.of("pades", "mrtd");
    }

    @Test
    void everyFamilyRoundTripsThroughTheOneRequest() throws Exception {
        for (String family : families().toList()) {
            ComputeDtbsRequestDto original = requestFor(family);

            ComputeDtbsRequestDto decoded = mapper
                    .readValue(mapper.writeValueAsString(original), ComputeDtbsRequestDto.class);

            assertEquals(family, decoded.getFamily());
            assertEquals(original.getSigningTime(), decoded.getSigningTime());
            assertEquals(original.getDocument(), decoded.getDocument());
        }
    }

    @Test
    void aMissingFamilyFailsValidation() {
        ComputeDtbsRequestDto request = requestFor(null);

        Set<ConstraintViolation<ComputeDtbsRequestDto>> violations = VALIDATOR.validate(request);

        assertEquals(1, violations.size());
        assertEquals("family", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void theSigningRequestAttributesRoundTrip() throws Exception {
        ComputeDtbsRequestDto request = requestFor("pades");
        request.setSigningRequestAttributes(List.of(reason("Contract approval")));

        ComputeDtbsRequestDto decoded = mapper
                .readValue(mapper.writeValueAsString(request), ComputeDtbsRequestDto.class);

        RequestAttributeV3 attribute = assertInstanceOf(RequestAttributeV3.class,
                decoded.getSigningRequestAttributes().getFirst());
        assertEquals("reason", attribute.getName());
        assertEquals("Contract approval", attribute.getContent().getFirst().getData());
    }

    @Test
    void aMissingSigningRequestAttributesListFailsValidation() {
        ComputeDtbsRequestDto request = requestFor("pades");
        request.setSigningRequestAttributes(null);

        Set<ConstraintViolation<ComputeDtbsRequestDto>> violations = VALIDATOR.validate(request);

        assertEquals(1, violations.size());
        ConstraintViolation<ComputeDtbsRequestDto> violation = violations.iterator().next();
        assertEquals("signingRequestAttributes", violation.getPropertyPath().toString());
        assertEquals("signingRequestAttributes may be an empty list, but must be present", violation.getMessage());
    }

    @Test
    void aNullSigningRequestAttributeIsRejected() {
        ComputeDtbsRequestDto request = requestFor("pades");
        List<RequestAttribute> withNull = new ArrayList<>();
        withNull.add(null);
        request.setSigningRequestAttributes(withNull);

        Set<ConstraintViolation<ComputeDtbsRequestDto>> violations = VALIDATOR.validate(request);

        assertEquals(1, violations.size());
        assertEquals("signingRequestAttributes must not contain null items", violations.iterator().next().getMessage());
    }

    /** A signing request's values can be personal, such as a signer's reason or contact. They stay out of logs. */
    @Test
    void toStringOmitsTheSigningRequestAttributes() {
        ComputeDtbsRequestDto request = requestFor("pades");
        request.setSigningRequestAttributes(List.of(reason("private-reason-value")));

        String rendered = request.toString();

        assertFalse(rendered.contains("signingRequestAttributes="), rendered);
        assertFalse(rendered.contains("private-reason-value"), rendered);
    }

    private static RequestAttributeV3 reason(String value) {
        return new RequestAttributeV3(UUID.fromString("22222222-2222-2222-2222-222222222222"), "reason",
                AttributeContentType.STRING, List.of(new StringAttributeContentV3(value)));
    }
}
