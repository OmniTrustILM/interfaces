package com.otilm.api.model.core.cbom;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.model.core.cryptoasset.CryptographicAssetDetailDto;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Schema;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CbomRevisionEvidenceContractTest {

    private static final String REVISION_EVIDENCE = "revisionEvidence";

    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void cbomDetailKeepsCoverageAndBothRevisionLinksOnTheWire() throws JsonProcessingException {
        String payload = """
                {
                  "scanCoverage": [{
                    "kind": "network",
                    "scope": "loopback",
                    "outcome": "failed",
                    "reasons": ["timeout"]
                  }],
                  "revisionEvidence": [{
                    "assetUuid": "be84e334-8c4a-4cf5-b0b9-42d5a65683de",
                    "assetName": "certificate",
                    "observedCbomUuid": "fb1d7809-f2c4-48ef-829e-f9f2390cb54a",
                    "observedVersion": 1,
                    "assessedCbomUuid": "a61bb4b2-622d-4c7f-8639-aa2efa1c667e",
                    "assessedVersion": 2,
                    "status": "unverified",
                    "evidence": {"location": "tcp://127.0.0.1:7443", "line": null, "offset": null, "symbol": null}
                  }],
                  "revisionEvidenceTruncated": true
                }
                """;
        JsonNode expected = mapper.readTree(payload);
        JsonNode wire = mapper.valueToTree(mapper.readValue(payload, CbomDetailDto.class));

        assertEquals(expected.path("scanCoverage"), wire.path("scanCoverage"));
        assertEquals(expected.path(REVISION_EVIDENCE), wire.path(REVISION_EVIDENCE));
        assertTrue(wire.path("revisionEvidenceTruncated").booleanValue());
        assertTrue(wire.path("scanCoverageGroups").isArray());
        assertTrue(wire.path("scanCoverageGroups").isEmpty());
        assertTrue(wire.path("scanCoverageOccurrenceLinks").isArray());
        assertTrue(wire.path("scanCoverageOccurrenceLinks").isEmpty());
        assertFalse(wire.path("scanCoverageOccurrenceLinksTruncated").booleanValue());
    }

    @Test
    void cbomDetailKeepsScopedCoverageAndOccurrenceLinksOnTheWire() throws JsonProcessingException {
        String payload = """
                {
                  "scanCoverageGroups": [{
                    "direct": false,
                    "serialNumber": "urn:uuid:11111111-2222-4333-8444-555555555555",
                    "version": 2,
                    "timestamp": "2026-12-16T10:00:00Z",
                    "sourceId": "incoming",
                    "scopes": [{
                      "localSourceId": "source-1",
                      "coverage": {
                        "kind": "filesystem", "scope": "filesystem_root", "outcome": "partial",
                        "reasons": ["read_error"]
                      }
                    }]
                  }],
                  "scanCoverageOccurrenceLinks": [{
                    "componentRef": "certificate", "occurrenceIndex": 1, "groupIndex": 0, "scopeIndex": 0
                  }],
                  "scanCoverageOccurrenceLinksTruncated": true
                }
                """;
        CbomDetailDto detail = mapper.readValue(payload, CbomDetailDto.class);
        var group = detail.getScanCoverageGroups().getFirst();
        var scope = group.scopes().getFirst();

        assertFalse(group.direct());
        assertEquals("urn:uuid:11111111-2222-4333-8444-555555555555", group.serialNumber());
        assertEquals(2, group.version());
        assertEquals(OffsetDateTime.parse("2026-12-16T10:00:00Z"), group.timestamp());
        assertEquals("incoming", group.sourceId());
        assertEquals("source-1", scope.localSourceId());
        assertEquals(List.of("read_error"), scope.coverage().reasons());
        JsonNode wire = mapper.valueToTree(detail);
        JsonNode expected = mapper.readTree(payload);
        assertEquals(expected.path("scanCoverageGroups").get(0).path("scopes"),
                wire.path("scanCoverageGroups").get(0).path("scopes"));
        assertEquals(expected.path("scanCoverageOccurrenceLinks"), wire.path("scanCoverageOccurrenceLinks"));
        assertTrue(wire.path("scanCoverageOccurrenceLinksTruncated").booleanValue());
    }

    @Test
    void assetDetailKeepsTheOriginalLinkWhenThereIsNoAssessment() throws JsonProcessingException {
        String payload = """
                {
                  "revisionEvidence": [{
                    "assetUuid": "be84e334-8c4a-4cf5-b0b9-42d5a65683de",
                    "assetName": "certificate",
                    "observedCbomUuid": "fb1d7809-f2c4-48ef-829e-f9f2390cb54a",
                    "observedVersion": 1,
                    "assessedCbomUuid": null,
                    "assessedVersion": null,
                    "status": "unverified",
                    "evidence": {"location": "tcp://127.0.0.1:7443", "line": null, "offset": null, "symbol": null}
                  }]
                }
                """;
        JsonNode wire = mapper.valueToTree(mapper.readValue(payload, CryptographicAssetDetailDto.class));

        assertEquals(mapper.readTree(payload).path(REVISION_EVIDENCE), wire.path(REVISION_EVIDENCE));
    }

    @Test
    void revisionStatusesUseDocumentedCodes() throws JsonProcessingException {
        assertEquals("\"historical\"", mapper.writeValueAsString(CbomRevisionEvidenceStatus.HISTORICAL));
        assertEquals("\"unverified\"", mapper.writeValueAsString(CbomRevisionEvidenceStatus.UNVERIFIED));
        assertEquals("\"confirmedRemoved\"", mapper.writeValueAsString(CbomRevisionEvidenceStatus.CONFIRMED_REMOVED));
        assertEquals(CbomRevisionEvidenceStatus.CONFIRMED_REMOVED,
                mapper.readValue("\"confirmedRemoved\"", CbomRevisionEvidenceStatus.class));
        assertThrows(JsonProcessingException.class,
                () -> mapper.readValue("\"unknown\"", CbomRevisionEvidenceStatus.class));
    }

    @Test
    void openApiReferencesTheDocumentedStatusCodes() {
        var schemas = ModelConverters.getInstance(true).readAll(CbomDetailDto.class);
        var status = schemas.get("CbomRevisionEvidenceStatus");
        Schema<?> row = schemas.get("CbomRevisionEvidenceDto");

        assertEquals(List.of("historical", "unverified", "confirmedRemoved"), status.getEnum());
        assertTrue(status.getExtensions().containsKey("x-enumDescriptions"));
        assertEquals("#/components/schemas/CbomRevisionEvidenceStatus", row.getProperties().get("status").get$ref());
        assertTrue(row.getRequired().containsAll(List.of("observedCbomUuid", "observedVersion", "status", "evidence")));
        assertFalse(row.getRequired().contains("assessedCbomUuid"));
        assertFalse(row.getRequired().contains("assessedVersion"));
    }

    @Test
    void openApiRequiresAlwaysPresentCoverageAndEvidenceFields() {
        var converter = ModelConverters.getInstance(true);
        var cbom = converter.readAll(CbomDetailDto.class);
        var asset = converter.readAll(CryptographicAssetDetailDto.class);
        var coverage = cbom.get("CbomScanCoverageDto");
        var detailFields = List.of(REVISION_EVIDENCE, "revisionEvidenceTruncated");

        var detail = cbom.get("CbomDetailDto");
        assertTrue(detail
                .getRequired()
                .containsAll(List
                        .of("scanCoverage", "scanCoverageGroups", "scanCoverageOccurrenceLinks",
                                "scanCoverageOccurrenceLinksTruncated")));
        assertTrue(cbom.get("CbomScanCoverageGroupDto").getRequired().containsAll(List.of("direct", "scopes")));
        Schema<?> scope = cbom.get("CbomScanCoverageGroupScope");
        assertEquals("#/components/schemas/CbomScanCoverageDto", scope.getProperties().get("coverage").get$ref());
        assertTrue(cbom
                .get("CbomScanCoverageOccurrenceLinkDto")
                .getRequired()
                .containsAll(List.of("componentRef", "occurrenceIndex", "groupIndex", "scopeIndex")));
        assertTrue(cbom.get("CbomDetailDto").getRequired().containsAll(detailFields));
        assertTrue(asset.get("CryptographicAssetDetailDto").getRequired().containsAll(detailFields));
        assertTrue(coverage.getRequired().containsAll(List.of("kind", "outcome", "reasons")));
        assertFalse(coverage.getRequired().contains("scope"));
    }
}
