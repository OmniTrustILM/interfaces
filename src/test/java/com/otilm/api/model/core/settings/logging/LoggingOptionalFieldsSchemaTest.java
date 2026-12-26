package com.otilm.api.model.core.settings.logging;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Schema;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class LoggingOptionalFieldsSchemaTest {

    @ParameterizedTest
    @CsvSource({
            "LoggingComponentDto, unsupportedReason",
            "LoggingComponentDto, desired",
            "LoggingInstanceDto, level",
            "LoggingInstanceDto, defaultLevel",
            "LoggingInstanceDto, expiresAt",
            "LoggingInstanceDto, error",
            "LoggingDesiredLevelDto, expiresAt"})
    void publishesFieldAsOptionalAndNotNullable_whenItCanBeOmitted(String type, String field)
            throws ClassNotFoundException {
        // given
        Class<?> dto = Class.forName(getClass().getPackageName() + "." + type);

        // when
        Schema<?> schema = ModelConverters.getInstance(true).readAllAsResolvedSchema(dto).schema;

        // then
        Schema<?> property = (Schema<?>) schema.getProperties().get(field);
        assertNotNull(property, field);
        assertNotEquals(Boolean.TRUE, property.getNullable());
        assertFalse(property.getTypes() != null && property.getTypes().contains("null"), property::toString);
        assertFalse(schema.getRequired() != null && schema.getRequired().contains(field));
    }
}
