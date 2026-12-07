package com.otilm.api.model.connector.signatures.formatting.v2;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
@Schema(name = "ValidateSigningProfileRequest",
        description = "Signing Profile values the connector judges as a whole before the profile is saved")
public class ValidateSigningProfileRequestDto extends SignatureFormattingRequestDto {

    private static final String NO_BLANK_ALLOWED_NAMES = "allowedSigningRequestAttributes must not contain blank names";

    @NotNull(message = "allowedSigningRequestAttributes may be an empty set, but must be present")
    @Schema(description = "Names of the signing request attribute groups and ungrouped signing request attributes "
            + "which a signing request may set, as the Signing Profile allows them. A required signing request "
            + "attribute always has a profile value, which an allowed request may override; an optional value the "
            + "profile leaves unset can come only from an allowed request. May be an empty set, but must be present.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Set<@NotBlank(message = NO_BLANK_ALLOWED_NAMES) String> allowedSigningRequestAttributes;
}
