package com.otilm.api.model.client.signing.nativesigning;

import io.swagger.v3.oas.models.media.Schema;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static com.otilm.api.testsupport.OpenApiSchemaTestSupport.openApi31Schemas;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SignDocumentSchemaGenerationTest {

    private static final Map<String, Schema> REQUEST_SCHEMAS = openApi31Schemas(SignDocumentRequestDto.class);

    @Test
    void theRequestPublishesItsSigningRequestAttributes() {
        Schema<?> request = REQUEST_SCHEMAS.get("SignDocumentRequest");

        assertNotNull(request, "SignDocumentRequest is not generated");
        assertEquals(Set.of("transferMode", "digestAlgorithm", "items", "signingRequestAttributes"),
                request.getProperties().keySet());
    }
}
