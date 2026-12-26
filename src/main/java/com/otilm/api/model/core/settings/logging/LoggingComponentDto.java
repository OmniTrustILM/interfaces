package com.otilm.api.model.core.settings.logging;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class LoggingComponentDto {

    @Schema(description = "Identifier of the component: `core`, the identifier of another platform "
            + "service, or the UUID of a connector", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Schema(description = "Name of the component", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Kind of the component", requiredMode = Schema.RequiredMode.REQUIRED)
    private LoggingComponentType type;

    @Schema(description = "`true` when the log level of the component can be set",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean supported;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Why the log level of the component cannot be set. Absent when the component is supported.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private LoggingUnsupportedReason unsupportedReason;

    @Schema(description = "`true` when the platform reaches the component through one address and cannot "
            + "address its instances one by one", requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean sharedAddress;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Level that an administrator set for the component. Absent when none is set.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private LoggingDesiredLevelDto desired;

    @Schema(description = "Running instances of the component", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<LoggingInstanceDto> instances = new ArrayList<>();
}
