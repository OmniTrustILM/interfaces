package com.otilm.api.model.connector.signatures.formatting.v2.declaration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.validation.UniqueFamilyCodes;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "SignatureFormattingDeclaration",
        description = "Declaration of families served by a signature formatting connector; an object, so it can gain "
                + "connector-wide facts without a break")
public class SignatureFormattingDeclarationDto {

    @NotEmpty
    @Valid
    @UniqueFamilyCodes
    @Schema(description = "Families the connector serves, each with a unique code",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<@NotNull SignatureFamilyDeclarationDto> families = new ArrayList<>();

    /** Written out rather than generated, so a connector-wide field added later keeps callers compiling. */
    public SignatureFormattingDeclarationDto(List<SignatureFamilyDeclarationDto> families) {
        this.families = families;
    }
}
