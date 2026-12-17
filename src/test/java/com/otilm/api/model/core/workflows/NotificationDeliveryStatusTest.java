package com.otilm.api.model.core.workflows;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationDeliveryStatusTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @ParameterizedTest
    @CsvSource({"PENDING,pending", "DELIVERED,delivered", "FAILED,failed", "SUPPRESSED,suppressed"})
    void writesCode_whenNotificationWithStatusIsSerialized(NotificationDeliveryStatus status, String code) {
        // given
        TriggerHistoryNotificationDto notification = new TriggerHistoryNotificationDto();
        notification.setStatus(status);

        // when
        String written = mapper.valueToTree(notification).get("status").asText();

        // then
        assertEquals(code, written);
    }

    @ParameterizedTest
    @CsvSource({"pending,PENDING", "delivered,DELIVERED", "failed,FAILED", "suppressed,SUPPRESSED"})
    void readsStatus_whenNotificationWithCodeIsDeserialized(String code, NotificationDeliveryStatus status)
            throws Exception {
        // given
        String json = "{\"status\":\"" + code + "\"}";

        // when
        TriggerHistoryNotificationDto notification = mapper.readValue(json, TriggerHistoryNotificationDto.class);

        // then
        assertEquals(status, notification.getStatus());
    }
}
