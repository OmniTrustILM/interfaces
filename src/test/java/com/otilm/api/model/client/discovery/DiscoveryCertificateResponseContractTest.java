package com.otilm.api.model.client.discovery;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.model.core.discovery.DiscoveryCertificateDto;
import io.swagger.v3.oas.models.media.Schema;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static com.otilm.api.testsupport.OpenApiSchemaTestSupport.openApi31Schemas;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscoveryCertificateResponseContractTest {

    @Test
    void listingRequiresTheSharedCertificateTypeOnEachResult() {
        Map<String, Schema> schemas = openApi31Schemas(DiscoveryCertificateResponseDto.class);
        Schema<?> result = schemas.get("DiscoveryCertificateDto");
        assertTrue(result.getRequired().contains("certificateType"));
        Schema<?> type = result.getProperties().get("certificateType");
        assertNotNull(type);
        assertEquals("#/components/schemas/CertificateType", type.get$ref());
    }

    @Test
    void legacyConstructorEmitsTheX509WireCode() {
        DiscoveryCertificateDto result = new DiscoveryCertificateDto("id", null, "subject", "1", "issuer", null, null,
                "fingerprint", "certificate", true, false, null);

        assertEquals("X.509", new ObjectMapper().valueToTree(result).path("certificateType").asText());
    }
}
