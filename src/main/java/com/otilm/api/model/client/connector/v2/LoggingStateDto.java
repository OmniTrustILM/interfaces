package com.otilm.api.model.client.connector.v2;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Data;

@Data
public class LoggingStateDto {

    @Schema(description = "Level in force now", requiredMode = Schema.RequiredMode.REQUIRED)
    private LoggingLevel level;

    @Schema(description = "Level configured at startup. It does not change while the component runs.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private LoggingLevel defaultLevel;

    @Schema(description = "UTC time at which the component returns to its default level by itself. "
            + "`null` when no return is scheduled.", type = "string", format = "date-time",
            example = "2026-12-25T10:15:30Z", nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Instant expiresAt;

    @Schema(description = "Name of the running instance that answered. It is unique among the instances of the "
            + "component and is the host name.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String instance;
}
