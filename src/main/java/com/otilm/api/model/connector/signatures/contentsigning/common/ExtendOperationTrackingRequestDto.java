package com.otilm.api.model.connector.signatures.contentsigning.common;

import com.otilm.api.model.common.attribute.common.MetadataAttribute;
import com.otilm.api.model.common.attribute.validation.ValidMetadataAttribute;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Schema(name = "ExtendOperationTrackingRequest",
        description = "Tracking handle for polling or cancelling an asynchronous extension")
public class ExtendOperationTrackingRequestDto {

    @NotEmpty(message = "operationMeta is required and must not be empty")
    @Schema(description = "Opaque connector-defined tracking handle from the original extendToLevel 202 Accepted "
            + "response; it alone identifies the extension and must remain valid for the extension's entire tracking "
            + "lifetime.", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<@NotNull(
            message = "operationMeta must not contain null items") @ValidMetadataAttribute MetadataAttribute> operationMeta;
}
