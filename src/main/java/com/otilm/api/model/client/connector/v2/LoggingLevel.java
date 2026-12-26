package com.otilm.api.model.client.connector.v2;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;

@Schema(enumAsRef = true, description = "Amount of detail that a component writes to its log.")
public enum LoggingLevel implements IPlatformEnum {
    TRACE("TRACE", "Trace",
            "The component writes its most detailed messages, step by step, and everything that Debug writes."),
    DEBUG("DEBUG", "Debug",
            "The component writes diagnostic details used to troubleshoot problems, and everything that Info writes."),
    INFO("INFO", "Info", "The component writes messages about its normal operation, and everything that Warn writes."),
    WARN("WARN", "Warn", "The component writes warnings about possible problems, and everything that Error writes."),
    ERROR("ERROR", "Error", "The component writes only errors, such as an operation that failed.");

    private static final LoggingLevel[] VALUES;

    static {
        VALUES = values();
    }

    @Schema(description = "Logging level code", examples = {"INFO"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private final String code;
    private final String label;
    private final String description;

    LoggingLevel(String code, String label, String description) {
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
    public static LoggingLevel findByCode(String code) {
        return Arrays
                .stream(VALUES)
                .filter(k -> k.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new ValidationException(ValidationError.create("Unknown logging level {}", code)));
    }
}
