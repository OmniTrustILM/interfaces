package com.otilm.api.model.core.certificate;

import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum CvcTerminalType implements IPlatformEnum {

    INSPECTION_SYSTEM("0.4.0.127.0.7.3.1.2.1", "Inspection system",
            "Terminal that reads the biometric data groups of a travel document."),
    AUTHENTICATION_TERMINAL("0.4.0.127.0.7.3.1.2.2", "Authentication terminal",
            "Terminal that authenticates the holder of an identity document and reads its data groups."),
    SIGNATURE_TERMINAL("0.4.0.127.0.7.3.1.2.3", "Signature terminal",
            "Terminal that requests an electronic signature from an identity document.");

    private final String code;
    private final String label;
    private final String description;

    CvcTerminalType(String code, String label, String description) {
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
}
