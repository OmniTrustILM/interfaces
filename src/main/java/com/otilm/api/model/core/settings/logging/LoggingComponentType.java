package com.otilm.api.model.core.settings.logging;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;

@Schema(enumAsRef = true, description = "Kind of component whose log level can be set.")
public enum LoggingComponentType implements IPlatformEnum {
    CORE("core", "Core", "The component is Core itself."),
    PLATFORM("platform", "Platform service", "The component is another service of the platform."),
    CONNECTOR("connector", "Connector", "The component is a connector.");

    private static final LoggingComponentType[] VALUES;

    static {
        VALUES = values();
    }

    @Schema(description = "Logging component type code", examples = {"core"},
            requiredMode = Schema.RequiredMode.REQUIRED)
    private final String code;
    private final String label;
    private final String description;

    LoggingComponentType(String code, String label, String description) {
        this.code = code;
        this.label = label;
        this.description = description;
    }

    @Override
    @JsonValue
    public String getCode() {
        return this.code;
    }

    @Override
    public String getLabel() {
        return this.label;
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    @JsonCreator
    public static LoggingComponentType findByCode(String code) {
        return Arrays
                .stream(VALUES)
                .filter(k -> k.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new ValidationException(
                        ValidationError.create("Unknown logging component type {}", code)));
    }
}
