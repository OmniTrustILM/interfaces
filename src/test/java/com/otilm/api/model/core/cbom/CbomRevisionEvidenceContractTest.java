package com.otilm.api.model.core.cbom;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.model.core.cryptoasset.CryptographicAssetDetailDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
                    "assetName": "test certificate",
                    "observedCbomUuid": "fb1d7809-f2c4-48ef-829e-f9f2390cb54a",
                    "observedVersion": 1,
                    "assessedCbomUuid": "a61bb4b2-622d-4c7f-8639-aa2efa1c667e",
                    "assessedVersion": 2,
                    "status": "UNVERIFIED",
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
    }

    @Test
    void assetDetailKeepsTheOriginalLinkWhenThereIsNoAssessment() throws JsonProcessingException {
        String payload = """
                {
                  "revisionEvidence": [{
                    "assetUuid": "be84e334-8c4a-4cf5-b0b9-42d5a65683de",
                    "assetName": "test certificate",
                    "observedCbomUuid": "fb1d7809-f2c4-48ef-829e-f9f2390cb54a",
                    "observedVersion": 1,
                    "assessedCbomUuid": null,
                    "assessedVersion": null,
                    "status": "UNVERIFIED",
                    "evidence": {"location": "tcp://127.0.0.1:7443", "line": null, "offset": null, "symbol": null}
                  }]
                }
                """;
        JsonNode wire = mapper.valueToTree(mapper.readValue(payload, CryptographicAssetDetailDto.class));

        assertEquals(mapper.readTree(payload).path(REVISION_EVIDENCE), wire.path(REVISION_EVIDENCE));
    }
}
