package com.otilm.api.model.core.cbom;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "An occurrence linked to one coverage scope in the exact CBOM revision")
public record CbomScanCoverageOccurrenceLinkDto(
        @Schema(description = "Unique bom-ref of the component in the CBOM component tree",
                requiredMode = Schema.RequiredMode.REQUIRED) String componentRef,
        @Schema(description = "Zero-based index in the component's evidence.occurrences array", minimum = "0",
                requiredMode = Schema.RequiredMode.REQUIRED) int occurrenceIndex,
        @Schema(description = "Zero-based index in scanCoverageGroups", minimum = "0",
                requiredMode = Schema.RequiredMode.REQUIRED) int groupIndex,
        @Schema(description = "Zero-based index in the referenced group's scopes", minimum = "0",
                requiredMode = Schema.RequiredMode.REQUIRED) int scopeIndex) {
}
