package com.otilm.api.model.core.settings.logging;

import com.otilm.api.exception.ValidationException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoggingComponentEnumsTest {

    @Test
    void listsComponentTypeCodesInOrder() {
        // given — LoggingComponentType declares one constant per component type

        // when
        List<String> codes = Arrays.stream(LoggingComponentType.values()).map(LoggingComponentType::getCode).toList();

        // then
        assertEquals(List.of("core", "platform", "connector"), codes);
    }

    @Test
    void refusesComponentType_whenCodeIsUnknown() {
        // given — "other" is not a code of LoggingComponentType

        // when
        Executable findByCode = () -> LoggingComponentType.findByCode("other");

        // then
        assertThrows(ValidationException.class, findByCode);
    }

    @Test
    void listsUnsupportedReasonCodesInOrder() {
        // given — LoggingUnsupportedReason declares one constant per unsupported reason

        // when
        List<String> codes = Arrays
                .stream(LoggingUnsupportedReason.values())
                .map(LoggingUnsupportedReason::getCode)
                .toList();

        // then
        assertEquals(List.of("v1Connector", "interfaceNotListed", "waitingForApproval"), codes);
    }

    @Test
    void refusesUnsupportedReason_whenCodeIsUnknown() {
        // given — "other" is not a code of LoggingUnsupportedReason

        // when
        Executable findByCode = () -> LoggingUnsupportedReason.findByCode("other");

        // then
        assertThrows(ValidationException.class, findByCode);
    }

    @Test
    void listsInstanceErrorCodesInOrder() {
        // given — LoggingInstanceError declares one constant per instance error

        // when
        List<String> codes = Arrays.stream(LoggingInstanceError.values()).map(LoggingInstanceError::getCode).toList();

        // then
        assertEquals(List.of("unreachable", "notSupported", "rejected", "unauthorized", "failed"), codes);
    }

    @Test
    void refusesInstanceError_whenCodeIsUnknown() {
        // given — "other" is not a code of LoggingInstanceError

        // when
        Executable findByCode = () -> LoggingInstanceError.findByCode("other");

        // then
        assertThrows(ValidationException.class, findByCode);
    }
}
