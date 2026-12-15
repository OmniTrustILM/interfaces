package com.otilm.api.model.core.cbom;

import com.otilm.api.model.core.cryptoasset.CryptographicAssetEvidenceDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "A previously reported occurrence and the revision that assessed it, if available")
public record CbomRevisionEvidenceDto(
        @Schema(description = "Inventory asset identifier at the time the evidence was retained",
                requiredMode = Schema.RequiredMode.REQUIRED) UUID assetUuid,
        @Schema(description = "Retained asset type as a lowercased code",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true) String assetName,
        @Schema(description = "Identifier of the CBOM revision that reported the occurrence",
                requiredMode = Schema.RequiredMode.REQUIRED) UUID observedCbomUuid,
        @Schema(description = "Version of the CBOM revision that reported the occurrence",
                requiredMode = Schema.RequiredMode.REQUIRED) int observedVersion,
        @Schema(description = "Identifier of the revision that assessed the observation, if available",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true) UUID assessedCbomUuid,
        @Schema(description = "Version of the revision that assessed the observation, if available",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true) Integer assessedVersion,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) CbomRevisionEvidenceStatus status,
        @Schema(description = "Occurrence evidence as reported by the original revision",
                requiredMode = Schema.RequiredMode.REQUIRED) CryptographicAssetEvidenceDto evidence) {
}
