package com.otilm.api.config.serializer;

import com.otilm.api.model.client.connector.v2.FeatureFlag;
import com.otilm.api.testsupport.WarningRecorder;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AdvertisedCodesTest {

    @Test
    void findsAKnownCodeAndNothingElse() {
        AdvertisedCodes codes = AdvertisedCodes.of(FeatureFlag.class);

        assertSame(FeatureFlag.STATELESS, codes.find("stateless"));
        assertNull(codes.find("STATELESS"));
        assertNull(codes.find("someFutureFlag"));
    }

    @Test
    void refusesATypeThatIsNotAPlatformEnum() {
        assertThrows(IllegalArgumentException.class, () -> AdvertisedCodes.of(String.class));
    }

    @Test
    void refusesAnEntryTypeWithoutAMarkedField() {
        assertThrows(IllegalArgumentException.class, () -> AdvertisedCodes.codeFieldOf(String.class));
    }

    @Test
    void warnsOnceNamingEverySkippedCode() {
        assertEquals(List.of("Skipped FeatureFlag codes this version does not know: [a, b]"),
                warningsFor(List.of("a", "b")));
    }

    @Test
    void staysSilentWhenNothingWasSkipped() {
        assertEquals(List.of(), warningsFor(List.of()));
    }

    @Test
    void keepsAConnectorsTextFromForgingLogLines() {
        assertEquals(List.of("Skipped FeatureFlag codes this version does not know: [x?y, " + "z".repeat(61) + "...]"),
                warningsFor(List.of("x\ny", "z".repeat(100))));
        assertEquals(List.of("Skipped FeatureFlag codes this version does not know: [a?b?c?d]"),
                warningsFor(List.of("a\u0085b\u2028c\u2029d")));
    }

    @Test
    void namesAtMostTwentyCodesAndCountsTheRest() {
        String twenty = String.join(", ", Collections.nCopies(20, "a"));

        assertEquals(List.of("Skipped FeatureFlag codes this version does not know: [" + twenty + "]"),
                warningsFor(Collections.nCopies(20, "a")));
        assertEquals(List.of("Skipped FeatureFlag codes this version does not know: [" + twenty + ", 3 more]"),
                warningsFor(Collections.nCopies(23, "a")));
    }

    private static List<String> warningsFor(List<String> skipped) {
        try (WarningRecorder recorder = new WarningRecorder(AdvertisedCodes.class)) {
            AdvertisedCodes.of(FeatureFlag.class).warnSkipped(skipped);
            return recorder.messages();
        }
    }
}
