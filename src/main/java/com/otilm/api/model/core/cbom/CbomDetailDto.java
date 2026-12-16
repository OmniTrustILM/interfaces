package com.otilm.api.model.core.cbom;

import com.otilm.api.model.client.attribute.ResponseAttribute;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CbomDetailDto extends CbomDto {

    @Schema(description = "Raw JSON content of CBOM document", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String, Object> content;

    @Schema(description = "Recognized producer declarations for this revision",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<CbomScanCoverageDto> scanCoverage = new ArrayList<>();

    @Schema(description = "Separate coverage groups for the containing CBOM and its incoming scans",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<CbomScanCoverageGroupDto> scanCoverageGroups = new ArrayList<>();

    @Schema(description = "Occurrences with an unambiguous match to a coverage scope in this revision",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<CbomScanCoverageOccurrenceLinkDto> scanCoverageOccurrenceLinks = new ArrayList<>();

    @Schema(description = "Whether additional unambiguous occurrence links exceeded the response limit",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean scanCoverageOccurrenceLinksTruncated;

    @Schema(description = "Prior observations and their status for this revision",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<CbomRevisionEvidenceDto> revisionEvidence = new ArrayList<>();

    @Schema(description = "Whether more accessible revision evidence exists",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean revisionEvidenceTruncated;

    @Schema(description = "Custom attribute content assigned to this CBOM", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ResponseAttribute> customAttributes = new ArrayList<>();
}
