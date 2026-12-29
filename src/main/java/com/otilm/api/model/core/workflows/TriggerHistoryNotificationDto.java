package com.otilm.api.model.core.workflows;

import com.otilm.api.model.common.NameAndUuidDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class TriggerHistoryNotificationDto {

    @Schema(description = "Notification profile the notification was sent by. Missing when the profile no longer exists.")
    private NameAndUuidDto notificationProfile;

    @Schema(description = "Execution that sent the notification. Missing when the execution no longer exists.")
    private NameAndUuidDto execution;

    @Schema(description = "Outcome of sending the notification.", requiredMode = Schema.RequiredMode.REQUIRED)
    private NotificationDeliveryStatus status;

    @Schema(description = "Reason a notification failed, or what went wrong while a delivered one was being sent. Missing when nothing went wrong, and for a pending or suppressed notification.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String message;
}
