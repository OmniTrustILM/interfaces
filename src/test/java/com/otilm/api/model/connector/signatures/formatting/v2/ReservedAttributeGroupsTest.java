package com.otilm.api.model.connector.signatures.formatting.v2;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservedAttributeGroupsTest {

    @ParameterizedTest
    @ValueSource(strings = {"__", "__signingRequestAttributes", "__x"})
    void aGroupStartingWithThePrefixIsReserved(String group) {
        // when
        boolean reserved = ReservedAttributeGroups.isReserved(group);

        // then
        assertTrue(reserved);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "_", "_x", "visibleSignature", "stamp__position"})
    void anyOtherGroupBelongsToTheConnector(String group) {
        // when
        boolean reserved = ReservedAttributeGroups.isReserved(group);

        // then
        assertFalse(reserved);
    }
}
