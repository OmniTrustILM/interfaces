package com.otilm.api.model.core.cbom;

import java.util.List;

/** A recognized scope and coverage outcome from the selected CBOM revision. */
public record CbomScanCoverageDto(String kind, String scope, String outcome, List<String> reasons) {
}
