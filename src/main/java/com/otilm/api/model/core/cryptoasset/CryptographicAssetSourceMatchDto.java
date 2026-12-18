package com.otilm.api.model.core.cryptoasset;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CryptographicAssetSourceMatchDto {

    @Schema(description = "UUID of the matching CBOM record", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID cbomUuid;

    @Schema(description = "Serial number (URN) of the matching CBOM", requiredMode = Schema.RequiredMode.REQUIRED)
    private String serialNumber;

    @Schema(description = "Exact revision of the matching CBOM", requiredMode = Schema.RequiredMode.REQUIRED)
    private int version;

    @Schema(description = "Application subject recorded by this revision",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String application;

    @Schema(description = "One supporting observation when an occurrence filter was used",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private CryptographicAssetObservationDto observation;
}
