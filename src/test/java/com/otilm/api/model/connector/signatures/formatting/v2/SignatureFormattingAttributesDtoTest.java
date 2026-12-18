package com.otilm.api.model.connector.signatures.formatting.v2;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import io.swagger.v3.oas.models.media.Schema;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static com.otilm.api.testsupport.OpenApiSchemaTestSupport.openApi31Schemas;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignatureFormattingAttributesDtoTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private static final String SPLIT_LISTING = """
            {
              "signingProfileAttributes": [
                { "uuid": "11111111-1111-1111-1111-111111111111", "name": "font", "type": "data",
                  "contentType": "file", "version": 3 }
              ],
              "signingRequestAttributes": [
                { "uuid": "22222222-2222-2222-2222-222222222222", "name": "reason", "type": "data",
                  "contentType": "string", "version": 3,
                  "properties": { "label": "Reason", "group": "signatureContext" } }
              ]
            }
            """;

    @Test
    void theListingPublishesSigningProfileAndSigningRequestAttributes() {
        Schema<?> listing = openApi31Schemas(SignatureFormattingAttributesDto.class)
                .get("SignatureFormattingAttributes");

        assertEquals(Set.of("signingProfileAttributes", "signingRequestAttributes"), listing.getProperties().keySet());
    }

    @Test
    void decodesBothListsWithTheSigningRequestAttributesGroup() throws Exception {
        SignatureFormattingAttributesDto listing = MAPPER
                .readValue(SPLIT_LISTING, SignatureFormattingAttributesDto.class);

        assertEquals("font", listing.getSigningProfileAttributes().getFirst().getName());
        BaseAttribute reason = listing.getSigningRequestAttributes().getFirst();
        assertEquals("reason", reason.getName());
        assertEquals("signatureContext", MAPPER.valueToTree(reason).path("properties").path("group").asText());
    }

    @Test
    void decodesAnAbsentListAsEmpty() throws Exception {
        SignatureFormattingAttributesDto listing = MAPPER
                .readValue("{\"signingProfileAttributes\":[]}", SignatureFormattingAttributesDto.class);

        assertEquals(List.of(), listing.getSigningRequestAttributes());
    }

    @Test
    void refusesANullList() {
        SignatureFormattingAttributesDto listing = new SignatureFormattingAttributesDto(new ArrayList<>(), null);

        Set<ConstraintViolation<SignatureFormattingAttributesDto>> violations = VALIDATOR.validate(listing);

        assertEquals("signingRequestAttributes", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void refusesANullDefinition() {
        List<BaseAttribute> withNull = new ArrayList<>();
        withNull.add(null);
        SignatureFormattingAttributesDto listing = new SignatureFormattingAttributesDto(withNull, new ArrayList<>());

        Set<ConstraintViolation<SignatureFormattingAttributesDto>> violations = VALIDATOR.validate(listing);

        assertTrue(violations
                .stream()
                .anyMatch(v -> v.getPropertyPath().toString().startsWith("signingProfileAttributes[0]")));
    }
}
