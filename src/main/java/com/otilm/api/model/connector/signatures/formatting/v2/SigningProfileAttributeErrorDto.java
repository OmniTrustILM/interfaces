package com.otilm.api.model.connector.signatures.formatting.v2;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@Schema(name = "SigningProfileAttributeError",
        description = "Problem the connector found with one attribute of a Signing Profile")
public class SigningProfileAttributeErrorDto {

    @NotBlank(message = "attributeName is required")
    @Schema(description = "Name of the attribute, as the connector's listing declares it",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "font")
    private String attributeName;

    @NotBlank(message = "reason is required")
    @Schema(description = "Reason why the connector refuses the attribute, such as a value it cannot use or a value the "
            + "profile must set. The platform shows the reason to the caller, so the connector's reason must not "
            + "contain secrets, personal data, document content or an attribute's value.",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "The font file cannot be parsed")
    private String reason;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Group code or attribute name that lets a signing request supply the missing value once the "
            + "Signing Profile lists it in `allowedSigningRequestAttributes`",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "visible_signature_placement")
    private String fillableBy;

    public SigningProfileAttributeErrorDto(String attributeName, String reason) {
        this(attributeName, reason, null);
    }

    public SigningProfileAttributeErrorDto(String attributeName, String reason, String fillableBy) {
        this.attributeName = attributeName;
        this.reason = reason;
        this.fillableBy = fillableBy;
    }
}
