package com.otilm.api.model.connector.signatures.formatting.v2.declaration;

import com.otilm.api.testsupport.OpenApiSchemaTestSupport;
import io.swagger.v3.oas.models.media.Schema;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The level declaration as generated clients see it. */
class SignatureLevelDeclarationDtoSchemaTest {

    @Test
    void publishesOnlyTheLevelAsRequired() {
        // when
        Schema<?> level = OpenApiSchemaTestSupport.openApi31Schema(SignatureLevelDeclarationDto.class);

        // then
        assertEquals(List.of("level"), level.getRequired());
    }
}
