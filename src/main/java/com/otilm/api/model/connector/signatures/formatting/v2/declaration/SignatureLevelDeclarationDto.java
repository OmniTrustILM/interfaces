package com.otilm.api.model.connector.signatures.formatting.v2.declaration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.otilm.api.model.common.signature.SignatureLevel;
import com.otilm.api.model.common.validation.NullableNotBlank;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "SignatureLevelDeclaration", description = "Level a family reaches, with any name the family gives it")
public class SignatureLevelDeclarationDto {

    @NotNull
    // ALL_OF_REF keeps this description off the shared component; see ConnectorInterfaceDto.
    @Schema(description = "Level reached", requiredMode = Schema.RequiredMode.REQUIRED,
            schemaResolution = Schema.SchemaResolution.ALL_OF_REF)
    private SignatureLevel level;

    @NullableNotBlank(message = "must not be blank when present")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Name the family gives the level, such as `PAdES-B-T`; a connector may leave it out, "
            + "and Core always fills it in its own API", requiredMode = Schema.RequiredMode.NOT_REQUIRED, minLength = 1,
            example = "PAdES-B-T")
    private String name;
}
