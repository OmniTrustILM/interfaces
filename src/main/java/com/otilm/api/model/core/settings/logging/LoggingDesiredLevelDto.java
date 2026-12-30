package com.otilm.api.model.core.settings.logging;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.otilm.api.model.client.connector.v2.LoggingLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Data;

@Data
public class LoggingDesiredLevelDto {

    @Schema(description = "Level that an administrator set", requiredMode = Schema.RequiredMode.REQUIRED)
    private LoggingLevel level;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "UTC time at which the return to the default level is scheduled. "
            + "Absent when no return is scheduled.", type = "string", format = "date-time",
            example = "2026-12-25T10:15:30Z", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Instant expiresAt;
}
