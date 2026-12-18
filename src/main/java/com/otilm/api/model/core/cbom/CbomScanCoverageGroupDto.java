package com.otilm.api.model.core.cbom;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.List;

@Schema(description = "Coverage declarations belonging to one scan in this CBOM revision")
public record CbomScanCoverageGroupDto(
        @Schema(description = "Whether the declarations are from the containing CBOM itself",
                requiredMode = Schema.RequiredMode.REQUIRED) boolean direct,
        @Schema(description = "Serial number of this scan's CBOM", nullable = true) String serialNumber,
        @Schema(description = "Revision of this scan's CBOM", nullable = true) Integer version,
        @Schema(description = "Timestamp supplied by this scan's CBOM", nullable = true) OffsetDateTime timestamp,
        @Schema(description = "Source identifier supplied by this scan's CBOM", nullable = true) String sourceId,
        @Schema(description = "Recognized coverage declarations. Empty when none are available",
                requiredMode = Schema.RequiredMode.REQUIRED) List<Scope> scopes) {

    @Schema(name = "CbomScanCoverageGroupScope", description = "A coverage declaration scoped to its scan")
    public record Scope(
            @Schema(description = "Coverage source identifier local to this scan",
                    nullable = true) String localSourceId,
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) CbomScanCoverageDto coverage) {
    }
}
