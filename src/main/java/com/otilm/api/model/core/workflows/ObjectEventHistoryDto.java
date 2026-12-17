package com.otilm.api.model.core.workflows;

import com.otilm.api.model.common.NameAndUuidDto;
import com.otilm.api.model.core.other.ResourceEvent;
import com.otilm.api.model.core.other.ResourceObjectDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class ObjectEventHistoryDto {

    @Schema(description = "Resource event that was triggered.", requiredMode = Schema.RequiredMode.REQUIRED)
    private ResourceEvent event;

    @Schema(description = "Trigger that evaluated the event.", requiredMode = Schema.RequiredMode.REQUIRED)
    private NameAndUuidDto trigger;

    @Schema(description = "Origin that caused the event to be triggered.")
    private ResourceObjectDto origin;

    @Schema(description = "All conditions in the trigger have been matched.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean conditionsMatched;

    @Schema(description = "All actions in the trigger have been performed.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean actionsPerformed;

    @Schema(description = "Time at which the event was triggered.", requiredMode = Schema.RequiredMode.REQUIRED)
    private OffsetDateTime triggeredAt;

    @Schema(description = "Additional message.")
    private String message;

    /**
     * @deprecated use {@link #notificationsDelivered} and {@link #notificationsTotal}, which tell a partial delivery
     * from a failed one
     */
    @Deprecated(since = "2.21.0")
    @Schema(description = "If trigger was sending notifications, confirmation whether all of them have been sent successfully or not.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED, deprecated = true)
    private Boolean notificationsSent;

    @Schema(description = "Number of notifications of the trigger that were delivered. Missing when the trigger sent no notifications or their outcomes were not recorded.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Integer notificationsDelivered;

    @Schema(description = "Number of notifications the trigger attempted or is still to attempt, not counting suppressed ones. Missing when the trigger sent no notifications or their outcomes were not recorded.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Integer notificationsTotal;

    @Schema(description = "Outcome of each notification of the trigger, one per notification profile.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<TriggerHistoryNotificationDto> notifications = new ArrayList<>();

    @Schema(description = "List of records for each condition that has not been matched and each action that has not been performed.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<TriggerHistoryRecordDto> records = new ArrayList<>();
}
