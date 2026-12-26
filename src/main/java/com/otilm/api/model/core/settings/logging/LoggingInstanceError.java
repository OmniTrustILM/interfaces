package com.otilm.api.model.core.settings.logging;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;

@Schema(enumAsRef = true, description = "Reason why a running instance has not applied the desired log level.")
public enum LoggingInstanceError implements IPlatformEnum {
    UNREACHABLE("unreachable", "Unreachable", "The instance could not be reached."),
    NOT_SUPPORTED("notSupported", "Not supported", "The instance does not offer the logging endpoint."),
    REJECTED("rejected", "Rejected", "The instance refused the level."),
    UNAUTHORIZED("unauthorized", "Unauthorized", "The instance refused the credentials of the platform."),
    FAILED("failed", "Failed", "The level was not applied because of another failure.");

    private static final LoggingInstanceError[] VALUES;

    static {
        VALUES = values();
    }

    @Schema(description = "Logging instance error code", examples = {"unreachable"},
            requiredMode = Schema.RequiredMode.REQUIRED)
    private final String code;
    private final String label;
    private final String description;

    LoggingInstanceError(String code, String label, String description) {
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
    public static LoggingInstanceError findByCode(String code) {
        return Arrays
                .stream(VALUES)
                .filter(k -> k.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new ValidationException(
                        ValidationError.create("Unknown logging instance error {}", code)));
    }
}
