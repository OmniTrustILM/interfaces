package com.otilm.api.exception;

import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MessageHandlingExceptionTest {

    @Test
    void toString_leavesOutMessageData_whenMessageDataIsSet() {
        // given
        Map<String, String> messageData = Map.of("encryptedContent", "secret-payload");

        // when
        MessageHandlingException exception = new MessageHandlingException("core.actions", messageData,
                "Unable to process action");

        // then
        Assertions
                .assertEquals("com.otilm.api.exception.MessageHandlingException: Unable to process action",
                        exception.toString());
    }
}
