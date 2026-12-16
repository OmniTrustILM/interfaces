package com.otilm.api.model.scheduler;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateScheduledJob {

    @Schema(description = "Quartz cron expression for the job schedule: six or seven fields, starting with seconds",
            example = "0 0 2 * * ?", pattern = "^\\s*\\S[\\s\\S]*$", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String cronExpression;
}
