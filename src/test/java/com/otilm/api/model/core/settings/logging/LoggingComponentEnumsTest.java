package com.otilm.api.model.core.settings.logging;

import com.otilm.api.exception.ValidationException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoggingComponentEnumsTest {

    @Test
    void componentTypeHasItsCodes() {
        assertEquals(List.of("core", "platform", "connector"),
                Arrays.stream(LoggingComponentType.values()).map(LoggingComponentType::getCode).toList());
        assertThrows(ValidationException.class, () -> LoggingComponentType.findByCode("other"));
    }

    @Test
    void unsupportedReasonHasItsCodes() {
        assertEquals(List.of("v1Connector", "interfaceNotListed", "waitingForApproval"),
                Arrays.stream(LoggingUnsupportedReason.values()).map(LoggingUnsupportedReason::getCode).toList());
        assertThrows(ValidationException.class, () -> LoggingUnsupportedReason.findByCode("other"));
    }

    @Test
    void instanceErrorHasItsCodes() {
        assertEquals(List.of("unreachable", "notSupported", "rejected", "unauthorized", "failed"),
                Arrays.stream(LoggingInstanceError.values()).map(LoggingInstanceError::getCode).toList());
        assertThrows(ValidationException.class, () -> LoggingInstanceError.findByCode("other"));
    }
}
