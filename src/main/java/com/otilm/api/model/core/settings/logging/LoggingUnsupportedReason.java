package com.otilm.api.model.core.settings.logging;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;

@Schema(enumAsRef = true, description = "Reason why the log level of a component cannot be set.")
public enum LoggingUnsupportedReason implements IPlatformEnum {
    V1_CONNECTOR("v1Connector", "Version 1 connector",
            "The connector is of version 1, which cannot offer the logging interface."),
    INTERFACE_NOT_LISTED("interfaceNotListed", "Logging interface not listed",
            "The connector does not list the logging interface among its interfaces."),
    WAITING_FOR_APPROVAL("waitingForApproval", "Waiting for approval", "The connector is still waiting for approval.");

    private static final LoggingUnsupportedReason[] VALUES;

    static {
        VALUES = values();
    }

    @Schema(description = "Logging unsupported reason code", examples = {"v1Connector"},
            requiredMode = Schema.RequiredMode.REQUIRED)
    private final String code;
    private final String label;
    private final String description;

    LoggingUnsupportedReason(String code, String label, String description) {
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
    public static LoggingUnsupportedReason findByCode(String code) {
        return Arrays
                .stream(VALUES)
                .filter(k -> k.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new ValidationException(
                        ValidationError.create("Unknown logging unsupported reason {}", code)));
    }
}
