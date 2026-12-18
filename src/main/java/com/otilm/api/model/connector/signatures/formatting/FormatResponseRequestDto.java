package com.otilm.api.model.connector.signatures.formatting;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonSubTypes.Type;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.client.signing.profile.workflow.SigningWorkflowType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "type",
        visible = true)
@JsonSubTypes({
        @Type(value = TimestampingFormatResponseRequestDto.class, name = SigningWorkflowType.Codes.TIMESTAMPING)})
@Schema(implementation = FormatResponseInterface.class)
public abstract class FormatResponseRequestDto implements FormatResponseInterface {

    @NotNull
    @Schema(description = "Signing workflow type discriminator", requiredMode = Schema.RequiredMode.REQUIRED)
    private final SigningWorkflowType type;

    @NotNull
    @Schema(description = "Data-to-be-signed bytes returned by formatDtbs (already contains serialNumber, signingTime, etc.)",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private byte[] dtbs;

    @NotNull
    @Schema(description = "Raw signature bytes from the Cryptography Provider",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private byte[] signature;

    @NotEmpty
    @Schema(description = "Certificate chain where the first element is the signer certificate",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<byte[]> certificateChain;

    @NotNull
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Formatting-specific parameters, same attributes as passed to formatDtbs",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<RequestAttribute> formatAttributes;

    protected FormatResponseRequestDto(SigningWorkflowType type) {
        this.type = type;
    }
}
