package com.otilm.api.model.common.error;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Problem document the platform returns for a refused request, served as "
        + "`application/problem+json`. Later versions may add members, so a client must ignore members it does "
        + "not know.")
public class ProblemDto implements Serializable {

    @NotBlank(message = "detail is required")
    @Schema(description = "Summary of the refusal, written by the platform",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "The signing request attributes were refused.")
    private String detail;

    @Schema(description = "Identifier of the request item the refusal belongs to; absent when the refusal concerns "
            + "the request as a whole", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "contract-17.pdf")
    private String itemIdentifier;

    @NotEmpty(message = "causes must list at least one cause")
    @ArraySchema(minItems = 1, schema = @Schema(implementation = ProblemCauseDto.class),
            arraySchema = @Schema(description = "Problems behind the refusal, at least one",
                    requiredMode = Schema.RequiredMode.REQUIRED))
    private List<@NotNull(
            message = "causes must not contain null causes") @Valid ProblemCauseDto> causes = new ArrayList<>();
}
