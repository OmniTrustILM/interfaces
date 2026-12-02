package com.otilm.api.model.connector.signatures.formatting.v2;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.exception.ValidationException;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignatureFormattingOperationTest {

    private final ObjectMapper mapper = new ObjectMapper();

    /** The codes are route segments, so a changed one silently repoints a live endpoint. */
    @Test
    void wireCodesArePinned() {
        assertEquals("computeDtbs", SignatureFormattingOperation.COMPUTE_DTBS.getCode());
        assertEquals("embedSignatureValue", SignatureFormattingOperation.EMBED_SIGNATURE_VALUE.getCode());
        assertEquals("computeSignatureTimestampImprint",
                SignatureFormattingOperation.COMPUTE_SIGNATURE_TIMESTAMP_IMPRINT.getCode());
        assertEquals("embedSignatureTimestamp", SignatureFormattingOperation.EMBED_SIGNATURE_TIMESTAMP.getCode());
        assertEquals("computeArchiveTimestampImprint",
                SignatureFormattingOperation.COMPUTE_ARCHIVE_TIMESTAMP_IMPRINT.getCode());
        assertEquals("embedArchiveTimestamp", SignatureFormattingOperation.EMBED_ARCHIVE_TIMESTAMP.getCode());
        assertEquals("extendToLevel", SignatureFormattingOperation.EXTEND_TO_LEVEL.getCode());
    }

    @Test
    void theContractHasSevenOperations() {
        assertEquals(7, SignatureFormattingOperation.values().length);
    }

    @Test
    void findByCodeRoundTripsAllValues() {
        for (SignatureFormattingOperation operation : SignatureFormattingOperation.values()) {
            assertEquals(operation, SignatureFormattingOperation.findByCode(operation.getCode()), operation.name());
        }
    }

    @Test
    void unknownCodeIsRejected() {
        assertThrows(ValidationException.class, () -> SignatureFormattingOperation.findByCode("embedEverything"));
    }

    /** The path variable binds by code, so two operations sharing one would make a route ambiguous. */
    @Test
    void codesAreDistinct() {
        Set<String> codes = Arrays
                .stream(SignatureFormattingOperation.values())
                .map(SignatureFormattingOperation::getCode)
                .collect(Collectors.toSet());

        assertEquals(SignatureFormattingOperation.values().length, codes.size());
    }

    @Test
    void serializesAsItsWireCode() throws Exception {
        assertEquals("\"computeDtbs\"", mapper.writeValueAsString(SignatureFormattingOperation.COMPUTE_DTBS));
        assertEquals(SignatureFormattingOperation.COMPUTE_DTBS,
                mapper.readValue("\"computeDtbs\"", SignatureFormattingOperation.class));
    }

    @Test
    void everyOperationIsLabelledAndDescribed() {
        for (SignatureFormattingOperation operation : SignatureFormattingOperation.values()) {
            assertTrue(operation.getLabel() != null && !operation.getLabel().isBlank(),
                    operation.name() + " has no label");
            assertTrue(operation.getDescription() != null && !operation.getDescription().isBlank(),
                    operation.name() + " has no description");
        }
    }
}
