package com.otilm.api.model.client.connector.v2;

import com.otilm.api.exception.ValidationException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoggingLevelTest {

    @Test
    void listsUpperCaseCodesInOrder() {
        // given — LoggingLevel declares its constants from TRACE to ERROR

        // when
        List<String> codes = Arrays.stream(LoggingLevel.values()).map(LoggingLevel::getCode).toList();

        // then
        assertEquals(List.of("TRACE", "DEBUG", "INFO", "WARN", "ERROR"), codes);
    }

    @ParameterizedTest
    @ValueSource(strings = {"debug", "OFF", ""})
    void refusesLevel_whenCodeIsUnknown(String code) {
        // given — codes are matched exactly

        // when
        Executable findByCode = () -> LoggingLevel.findByCode(code);

        // then
        assertThrows(ValidationException.class, findByCode);
    }
}
