package com.otilm.api.model.core.scheduler;

import com.otilm.api.model.client.discovery.DiscoveryDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ScheduleDiscoveryDto {

    private String jobName;

    @Schema(description = "Quartz cron expression for the job schedule: six or seven fields, starting with seconds",
            example = "0 0 2 * * ?", pattern = "^\\s*\\S[\\s\\S]*$", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String cronExpression;

    private boolean oneTime;

    @Valid
    private DiscoveryDto request;

}
