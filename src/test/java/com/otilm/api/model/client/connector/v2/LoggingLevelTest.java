package com.otilm.api.model.client.connector.v2;

import com.otilm.api.exception.ValidationException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoggingLevelTest {

    @Test
    void codesAreTheUpperCaseNamesInOrder() {
        assertEquals(List.of("TRACE", "DEBUG", "INFO", "WARN", "ERROR"),
                Arrays.stream(LoggingLevel.values()).map(LoggingLevel::getCode).toList());
    }

    @ParameterizedTest
    @ValueSource(strings = {"debug", "OFF", ""})
    void findByCode_refusesAnUnknownLevel(String code) {
        assertThrows(ValidationException.class, () -> LoggingLevel.findByCode(code));
    }
}
