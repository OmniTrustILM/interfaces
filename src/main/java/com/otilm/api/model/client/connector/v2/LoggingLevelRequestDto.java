package com.otilm.api.model.client.connector.v2;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.otilm.api.model.client.signing.timequality.validation.PositiveDuration;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMax;

@Data
public class LoggingLevelRequestDto {

    @NotNull(message = "level is required")
    @Schema(description = "Level to apply", requiredMode = Schema.RequiredMode.REQUIRED)
    private LoggingLevel level;

    @PositiveDuration
    @DurationMax(days = 30, message = "Duration must be at most 30 days")
    @Schema(description = "How long the level applies, as an ISO-8601 duration of days, hours, minutes and seconds. "
            + "Greater than zero and at most 30 days. Without it the level applies until it is reset.", type = "string",
            format = "duration", example = "PT15M", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Duration expiresIn;

    /** Takes the text of the JSON value, because Jackson reads a bare number as seconds and an empty text as absent. */
    @JsonProperty("expiresIn")
    private void parseExpiresIn(String text) {
        expiresIn = text == null ? null : Duration.parse(text);
    }
}
