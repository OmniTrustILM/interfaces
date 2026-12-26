package com.otilm.api.model.client.signing.profile.workflow;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;

@Schema(enumAsRef = true)
public enum SigningWorkflowType implements IPlatformEnum {

    DOCUMENT_SIGNING(Codes.DOCUMENT_SIGNING, "Document Signing", "Signing of documents"),
    CODE_SIGNING(Codes.CODE_SIGNING, "Code Signing", "Signing of software"),
    CUSTOM_SIGNING(Codes.CUSTOM_SIGNING, "Custom Signing", "Signing of the data of one application domain"),
    RAW_SIGNING(Codes.RAW_SIGNING, "Raw Signing", "Signing of raw data"),
    TIMESTAMPING(Codes.TIMESTAMPING, "Timestamping", "Timestamping of data");

    private static final SigningWorkflowType[] VALUES;

    static {
        VALUES = values();
    }

    private final String code;
    private final String label;
    private final String description;

    SigningWorkflowType(String code, String label, String description) {
        this.code = code;
        this.label = label;
        this.description = description;
    }

    @JsonCreator
    public static SigningWorkflowType findByCode(String code) {
        return Arrays
                .stream(VALUES)
                .filter(k -> k.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new ValidationException(
                        ValidationError.create("Unknown signing workflow type {}", code)));
    }

    /** Whether a formatting connector's content-signing operations serve the workflow. */
    public boolean isContentSigning() {
        return switch (this) {
            case DOCUMENT_SIGNING, CODE_SIGNING, CUSTOM_SIGNING -> true;
            case RAW_SIGNING, TIMESTAMPING -> false;
        };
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

    public static class Codes {
        public static final String DOCUMENT_SIGNING = "document_signing";
        public static final String CODE_SIGNING = "code_signing";
        public static final String CUSTOM_SIGNING = "custom_signing";
        public static final String RAW_SIGNING = "raw_signing";
        public static final String TIMESTAMPING = "timestamping";

        private Codes() {
        }
    }
}
