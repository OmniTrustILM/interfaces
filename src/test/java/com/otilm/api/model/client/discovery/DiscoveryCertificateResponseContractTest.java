package com.otilm.api.model.client.discovery;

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
}
