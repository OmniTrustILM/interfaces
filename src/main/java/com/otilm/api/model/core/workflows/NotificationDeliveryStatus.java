package com.otilm.api.model.core.workflows;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;

@Schema(enumAsRef = true)
public enum NotificationDeliveryStatus implements IPlatformEnum {

    PENDING("pending", "Pending",
            "No outcome is recorded for the notification yet; it may still be waiting or its outcome could not be recorded"),
    DELIVERED("delivered", "Delivered",
            "The notification provider accepted the notification, or at least one recipient was notified internally; it does not confirm that an external recipient received it"),
    FAILED("failed", "Failed",
            "No channel confirmed the notification; a notification provider that did not answer may still have sent it"),
    SUPPRESSED("suppressed", "Suppressed",
            "The notification was withheld: by the frequency or repetition settings of its notification profile, or because the event is notified only once");

    private static final NotificationDeliveryStatus[] VALUES;

    static {
        VALUES = values();
    }

    private final String code;
    private final String label;
    private final String description;

    NotificationDeliveryStatus(String code, String label, String description) {
        this.code = code;
        this.label = label;
        this.description = description;
    }

    @Override
    @JsonValue
    public String getCode() {
        return this.code;
    }

    @Override
    public String getLabel() {
        return this.label;
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    @JsonCreator
    public static NotificationDeliveryStatus findByCode(String code) {
        return Arrays
                .stream(VALUES)
                .filter(k -> k.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new ValidationException(
                        ValidationError.create("Unknown notification delivery status code {}", code)));
    }
}
