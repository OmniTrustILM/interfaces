package com.otilm.api.model.core.cryptoasset;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CryptographicAssetObservationDto {

    @Schema(description = "Sanitized occurrence location from the exact CBOM revision",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String location;

    @Schema(description = "The CBOM component reference, when provided",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String componentRef;

    @Schema(description = "Zero-based index of this observation in the component's evidence occurrences",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private int occurrenceIndex;

    @Schema(description = "Host that produced the observation", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String producerHost;

    @Schema(description = "Observed service attributed to this occurrence",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String service;

    @Schema(description = "Explicit network port observed at this occurrence",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Integer port;
}
