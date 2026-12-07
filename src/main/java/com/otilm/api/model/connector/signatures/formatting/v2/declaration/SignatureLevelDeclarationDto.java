package com.otilm.api.model.connector.signatures.formatting.v2.declaration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.otilm.api.model.common.signature.SignatureLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
@Schema(name = "SignatureLevelDeclaration", description = "Level a family reaches, with the name the family gives it")
public class SignatureLevelDeclarationDto {

    @NotNull
    // ALL_OF_REF keeps this description off the shared component; see ConnectorInterfaceDto.
    @Schema(description = "Level reached", requiredMode = Schema.RequiredMode.REQUIRED,
            schemaResolution = Schema.SchemaResolution.ALL_OF_REF)
    private SignatureLevel level;

    @NotBlank
    @Schema(description = "Name the family gives the level", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "PAdES-B-T")
    private String name;
}
