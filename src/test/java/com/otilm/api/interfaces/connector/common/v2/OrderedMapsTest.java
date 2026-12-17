package com.otilm.api.interfaces.connector.common.v2;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderedMapsTest {

    @Test
    void throwsIllegalArgument_whenKeyRepeats() {
        // given
        String repeatedKey = "name";

        // when
        Executable build = () -> OrderedMaps.of(repeatedKey, "first", repeatedKey, "second");

        // then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, build);
        assertEquals("duplicate key: " + repeatedKey, thrown.getMessage());
    }

    @Test
    void throwsIllegalArgument_whenRepeatedKeyWasFirstMappedToNull() {
        // given
        String repeatedKey = "name";

        // when
        Executable build = () -> OrderedMaps.of(repeatedKey, null, repeatedKey, "second");

        // then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, build);
        assertEquals("duplicate key: " + repeatedKey, thrown.getMessage());
    }
}
