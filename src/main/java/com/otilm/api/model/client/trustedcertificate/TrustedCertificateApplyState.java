package com.otilm.api.model.client.trustedcertificate;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;

@Schema(enumAsRef = true)
public enum TrustedCertificateApplyState implements IPlatformEnum {

    IN_PROGRESS("inProgress", "In Progress", "The platform deployment is queued or running"),
    SUCCEEDED("succeeded", "Succeeded", "The platform deployed the trusted certificates"),
    FAILED("failed", "Failed", "The platform deployment failed");

    private static final TrustedCertificateApplyState[] VALUES;

    static {
        VALUES = values();
    }

    @Schema(description = "Trusted certificate apply state", examples = {"succeeded"},
            requiredMode = Schema.RequiredMode.REQUIRED)
    private final String code;
    private final String label;
    private final String description;

    TrustedCertificateApplyState(String code, String label, String description) {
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
    public static TrustedCertificateApplyState findByCode(String code) {
        return Arrays
                .stream(VALUES)
                .filter(k -> k.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new ValidationException(
                        ValidationError.create("Unknown trusted certificate apply state {}", code)));
    }
}
