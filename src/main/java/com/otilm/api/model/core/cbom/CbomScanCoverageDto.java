package com.otilm.api.model.core.cbom;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "A recognized coverage declaration from the selected CBOM revision. Missing or incomplete "
        + "coverage cannot confirm removal")
public record CbomScanCoverageDto(
        @Schema(description = "Producer coverage category, or location for an exact occurrence target",
                allowableValues = {
                        "network",
                        "filesystem",
                        "location"},
                requiredMode = Schema.RequiredMode.REQUIRED) String kind,
        @Schema(description = "A recognized category scope such as loopback or filesystem_root, or the exact TCP "
                + "endpoint or filesystem path for kind location. Null when the producer scope is unrecognized",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true) String scope,
        @Schema(description = "Coverage outcome. Only complete exact coverage without conflicting incomplete "
                + "coverage can confirm removal if the occurrence is omitted",
                allowableValues = {"complete", "partial", "failed", "excluded", "unknown"},
                requiredMode = Schema.RequiredMode.REQUIRED) String outcome,
        @Schema(description = "Recognized producer reason codes, such as cancelled, timeout or read_error. May be empty",
                requiredMode = Schema.RequiredMode.REQUIRED) List<String> reasons) {
}
