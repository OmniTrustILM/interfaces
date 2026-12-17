package com.otilm.api.model.core.workflows;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class TriggerHistoryObjectTriggerSummaryDto {
    @Schema(description = "UUID of the object that the trigger has been evaluated on.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID triggerUuid;

    @Schema(description = "Reference UUID of the object that the trigger has been evaluated on.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String triggerName;

    @Schema(description = "Time at which has the trigger been triggered", requiredMode = Schema.RequiredMode.REQUIRED)
    private OffsetDateTime triggeredAt;

    @Schema(description = "Additional message. ")
    private String message;

    /**
     * @deprecated use {@link #notificationsDelivered} and {@link #notificationsTotal}, which tell a partial delivery
     * from a failed one
     */
    @Deprecated(since = "2.21.0")
    @Schema(description = "Whether the conditions of the trigger matched and none of its notification executions recorded a failure. It does not confirm delivery: it can be true while notifications are still pending. Deprecated: use notificationsDelivered and notificationsTotal, which tell a partial delivery from a failed one.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED, deprecated = true)
    private Boolean notificationsSent;

    @Schema(description = "Number of notifications of the trigger that were delivered. Present whenever notifications lists an outcome, and missing when it is empty: the trigger sent no notifications, or it ran before outcomes were recorded. Filled in event history only: the trigger history summary of an association object carries no notification outcomes.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Integer notificationsDelivered;

    @Schema(description = "Number of notifications the trigger attempted or is still to attempt: pending ones are counted, suppressed ones are not. It is 0 when every notification was suppressed. Present whenever notifications lists an outcome, and missing when it is empty: the trigger sent no notifications, or it ran before outcomes were recorded. Filled in event history only: the trigger history summary of an association object carries no notification outcomes.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Integer notificationsTotal;

    @Schema(description = "Outcome of each notification of the trigger, one per notification profile of each execution. A notification profile used by several executions appears once for each of them. Filled in event history only: the trigger history summary of an association object leaves it empty.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<TriggerHistoryNotificationDto> notifications = new ArrayList<>();

    @Schema(description = "List of records for each action that has not been performed and each condition that has not been evaluated.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<TriggerHistoryRecordDto> records = new ArrayList<>();
}
