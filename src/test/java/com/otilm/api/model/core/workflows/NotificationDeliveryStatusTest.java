package com.otilm.api.model.core.workflows;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationDeliveryStatusTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @ParameterizedTest
    @CsvSource({"PENDING,pending", "DELIVERED,delivered", "FAILED,failed", "SUPPRESSED,suppressed"})
    void writesTheStatusOfANotificationAsItsCode(NotificationDeliveryStatus status, String code) {
        TriggerHistoryNotificationDto notification = new TriggerHistoryNotificationDto();
        notification.setStatus(status);

        assertEquals(code, mapper.valueToTree(notification).get("status").asText());
    }

    @ParameterizedTest
    @CsvSource({"pending,PENDING", "delivered,DELIVERED", "failed,FAILED", "suppressed,SUPPRESSED"})
    void readsTheStatusOfANotificationFromItsCode(String code, NotificationDeliveryStatus status) throws Exception {
        TriggerHistoryNotificationDto notification = mapper
                .readValue("{\"status\":\"" + code + "\"}", TriggerHistoryNotificationDto.class);

        assertEquals(status, notification.getStatus());
    }
}
