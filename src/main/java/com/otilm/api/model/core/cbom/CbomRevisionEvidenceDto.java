package com.otilm.api.model.core.cbom;

import com.otilm.api.model.core.cryptoasset.CryptographicAssetEvidenceDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

/** A previously reported occurrence and the revision that assessed it. */
public record CbomRevisionEvidenceDto(
        @Schema(description = "Inventory asset identifier at the time the evidence was retained") UUID assetUuid,
        String assetName, UUID observedCbomUuid, int observedVersion,
        @Schema(description = "Revision that assessed the observation, if available") UUID assessedCbomUuid,
        @Schema(description = "Version that assessed the observation, if available") Integer assessedVersion,
        CbomRevisionEvidenceStatus status, CryptographicAssetEvidenceDto evidence) {
}
