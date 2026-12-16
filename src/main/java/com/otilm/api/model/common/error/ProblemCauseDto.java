package com.otilm.api.model.common.error;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "One problem behind a refusal, such as a refused attribute or a field that fails validation. "
        + "Later versions may add members, so a client must ignore members it does not know.")
public class ProblemCauseDto implements Serializable {

    @Schema(description = "Name of the attribute the problem concerns, or the path of the field that fails "
            + "validation; absent when the problem concerns the request as a whole or when the platform knows only the "
            + "attribute's label", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "visibleSignature")
    private String name;

    @NotBlank(message = "reason is required")
    @Schema(description = "Reason for the problem, for the caller to read. A connector's reason must not contain "
            + "secrets, personal data, document content or an attribute's value.",
            requiredMode = Schema.RequiredMode.REQUIRED,
            example = "No placement mode is set: a field, coordinates or an anchor.")
    private String reason;

    @Schema(description = "Short code of the rule the value breaks", requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            example = "required")
    private String rule;

    @Schema(description = "Group code or attribute name that lets a signing request supply the missing value once the "
            + "Signing Profile lists it in `allowedSigningRequestAttributes`",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "visible_signature_placement")
    private String fillableBy;

    public ProblemCauseDto(String name, String reason) {
        this.name = name;
        this.reason = reason;
    }
}
