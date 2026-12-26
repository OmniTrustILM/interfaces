package com.otilm.api.model.core.settings.logging;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.otilm.api.model.client.connector.v2.LoggingLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Data;

@Data
public class LoggingInstanceDto {

    @Schema(description = "Name that the instance reported, or its address when it never answered",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String instance;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Level in force on the instance. Absent when the instance has not reported it.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private LoggingLevel level;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Level configured at startup of the instance. Absent when the instance has not reported it.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private LoggingLevel defaultLevel;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "UTC time at which the instance returns to its default level. "
            + "Absent when no return to the default level is scheduled.", type = "string", format = "date-time",
            example = "2026-12-25T10:15:30Z", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Instant expiresAt;

    @Schema(description = "UTC time at which Core last observed the instance", type = "string", format = "date-time",
            example = "2026-12-25T10:15:30Z", requiredMode = Schema.RequiredMode.REQUIRED)
    private Instant observedAt;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Why the instance has not applied the desired level. Absent when it has applied it.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private LoggingInstanceError error;
}
