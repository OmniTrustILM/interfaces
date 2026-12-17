package com.otilm.api.interfaces.connector.common.v2;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Named.named;

class MetricsControllerContractTest {

    private static final List<String> METRIC_KEYS = List.of("name", "type", "unit", "labels");

    private static final List<String> HISTOGRAM_METRIC_KEYS = List.of("name", "type", "unit", "labels", "buckets_ref");

    @Test
    void keepsDeclaredOrder_whenListingProfileKeys() {
        // given — the profile declares its version first
        Map<String, Object> profile = MetricsController.METRICS_CONFIG;

        // when
        List<Object> keys = keysOf(profile);

        // then
        assertEquals(List.of("version", "histograms", "required"), keys);
    }

    @Test
    void keepsDeclaredOrder_whenListingHistograms() {
        // given — the server histogram is declared before the client histogram
        Object histograms = MetricsController.METRICS_CONFIG.get("histograms");

        // when
        List<Object> keys = keysOf(histograms);

        // then
        assertEquals(List.of("http_server_latency_buckets_seconds", "http_client_latency_buckets_seconds"), keys);
    }

    @ParameterizedTest
    @MethodSource("requiredMetrics")
    void keepsDeclaredOrder_whenListingMetricKeys(Map<?, ?> metric) {
        // given
        List<String> expectedKeys = "histogram".equals(metric.get("type")) ? HISTOGRAM_METRIC_KEYS : METRIC_KEYS;

        // when
        List<Object> keys = keysOf(metric);

        // then
        assertEquals(expectedKeys, keys);
    }

    @ParameterizedTest
    @MethodSource("profileMaps")
    void throwsUnsupported_whenProfileMapIsCleared(Map<?, ?> map) {
        // given — every map of the profile is a shared constant

        // when
        Executable clear = map::clear;

        // then
        assertThrows(UnsupportedOperationException.class, clear);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static Stream<Named<Map<?, ?>>> requiredMetrics() {
        return metricMaps().stream().map(metric -> named(String.valueOf(metric.get("name")), metric));
    }

    private static Stream<Named<Map<?, ?>>> profileMaps() {
        List<Named<Map<?, ?>>> maps = new ArrayList<>();
        maps.add(named("profile", MetricsController.METRICS_CONFIG));
        maps.add(named("histograms", assertInstanceOf(Map.class, MetricsController.METRICS_CONFIG.get("histograms"))));
        requiredMetrics().forEach(maps::add);
        return maps.stream();
    }

    private static List<Map<?, ?>> metricMaps() {
        List<?> required = assertInstanceOf(List.class, MetricsController.METRICS_CONFIG.get("required"));
        return required.stream().<Map<?, ?>>map(metric -> assertInstanceOf(Map.class, metric)).toList();
    }

    private static List<Object> keysOf(Object map) {
        SequencedMap<?, ?> ordered = assertInstanceOf(SequencedMap.class, map);
        return List.copyOf(ordered.sequencedKeySet());
    }
}
