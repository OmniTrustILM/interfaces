package com.otilm.api.model.connector.signatures.formatting.v2.declaration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.otilm.api.model.common.enums.cryptography.DigestAlgorithm;
import com.otilm.api.model.common.enums.cryptography.SignatureAlgorithm;
import com.otilm.api.model.common.signature.DocumentTransferMode;
import com.otilm.api.model.common.validation.SignatureFamilyFormat;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.validation.LevelLadder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "SignatureFamilyDeclaration", description = "Signature family a formatting connector serves")
public class SignatureFamilyDeclarationDto {

    @NotNull
    @Pattern(regexp = SignatureFamilyFormat.REGEX, message = SignatureFamilyFormat.MESSAGE)
    @Schema(description = "Code of the family", requiredMode = Schema.RequiredMode.REQUIRED, example = "pades")
    private String code;

    @NotBlank
    @Schema(description = "Name of the family shown to an operator", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "PAdES")
    private String label;

    @Schema(description = "Standard and document format the family follows",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            example = "PDF Advanced Electronic Signatures, ETSI EN 319 142")
    private String description;

    @NotEmpty
    @Valid
    @LevelLadder
    @Schema(description = "Levels the family reaches, from SIGNED upwards without a gap; the last one is the "
            + "family's ceiling", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<@NotNull SignatureLevelDeclarationDto> levels;

    @NotEmpty
    @Schema(description = "Transfer modes the family signs a document from",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Set<@NotNull DocumentTransferMode> transferModes;

    @Size(min = 1, message = "must not be empty when present")
    @Schema(description = "Signature algorithms the family supports, at least one; absent when the family accepts "
            + "every algorithm the platform can sign with", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Set<@NotNull SignatureAlgorithm> signatureAlgorithms;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Size(min = 1, message = "must not be empty when present")
    @Schema(description = "Supported signature algorithms for timestamp tokens which the family embeds. Absent "
            + "when the family leaves them unspecified.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Set<@NotNull SignatureAlgorithm> timestampSignatureAlgorithms;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Size(min = 1, message = "must not be empty when present")
    @Schema(description = "Supported digest algorithms for timestamp tokens which the family uses to compute "
            + "imprints over. It must include every digest under which the family may compute a signature or "
            + "archive timestamp imprint. Absent when the family leaves them unspecified.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Set<@NotNull DigestAlgorithm> timestampImprintDigestAlgorithms;
}
