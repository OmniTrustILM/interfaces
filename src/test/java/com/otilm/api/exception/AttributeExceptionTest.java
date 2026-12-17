package com.otilm.api.exception;

import com.otilm.api.model.common.attribute.common.AttributeType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class AttributeExceptionTest {

    @Test
    void reasonOmitsTheAttributeSuffixTheMessageCarries() {
        // when
        AttributeException exception = new AttributeException("Unicode version must be six digits",
                "9379ca2c-aa51-42c8-8afd-2a2d16c99c57", "unicodeVersion", AttributeType.DATA, null);

        // then
        Assertions.assertEquals("Unicode version must be six digits", exception.getReason());
        Assertions
                .assertEquals("Unicode version must be six digits|Attribute[UUID=9379ca2c-aa51-42c8-8afd-2a2d16c99c57,"
                        + " Name=unicodeVersion, Type=Data, ConnectorUUID=null]", exception.getMessage());
    }

    @Test
    void messageOfAnExceptionNamingNoAttributeIsItsReason() {
        // when
        AttributeException exception = new AttributeException("Attribute is required");

        // then
        Assertions.assertEquals("Attribute is required", exception.getReason());
        Assertions.assertEquals("Attribute is required", exception.getMessage());
    }
}
