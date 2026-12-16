package com.otilm.api.model.core.cbom;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true, description = "How a newer CBOM revision accounts for an earlier positive observation")
public enum CbomRevisionEvidenceStatus implements IPlatformEnum {

    HISTORICAL("historical", "Historical", "A later revision reported the same observation"),
    UNVERIFIED("unverified", "Unverified",
            "The original observation still stands and available coverage does not confirm removal. If the "
                    + "confirming revision is deleted, the status returns to unverified"),
    CONFIRMED_REMOVED("confirmedRemoved", "Confirmed removal",
            "A later revision omitted the observation and supplied complete exact coverage of its location "
                    + "without conflicting incomplete coverage");

    private static final CbomRevisionEvidenceStatus[] VALUES = values();

    private final String code;
    private final String label;
    private final String description;

    @Override
    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static CbomRevisionEvidenceStatus findByCode(String code) {
        return Arrays
                .stream(VALUES)
                .filter(status -> status.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new ValidationException(
                        ValidationError.create("Unknown CBOM revision evidence status {}", code)));
    }
}
