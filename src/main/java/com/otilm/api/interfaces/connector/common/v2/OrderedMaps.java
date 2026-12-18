package com.otilm.api.interfaces.connector.common.v2;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.SequencedMap;

/**
 * Builds the maps of the metrics profile. The documentation generator then publishes their keys in the order they are
 * declared.
 */
final class OrderedMaps {

    private OrderedMaps() {
    }

    /**
     * Returns an unmodifiable map of the alternating keys and values, in the order given. Like {@code Map.of}, the
     * method rejects duplicate keys.
     */
    static SequencedMap<String, Object> of(Object... keysAndValues) {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            String key = (String) keysAndValues[i];
            if (map.containsKey(key)) {
                throw new IllegalArgumentException("duplicate key: " + key);
            }
            map.put(key, keysAndValues[i + 1]);
        }
        return Collections.unmodifiableSequencedMap(map);
    }
}
