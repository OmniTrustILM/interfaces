package com.otilm.api.model.connector.signatures.formatting.v2.declaration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.otilm.api.model.client.signing.profile.workflow.SigningWorkflowType;
import com.otilm.api.model.common.enums.cryptography.DigestAlgorithm;
import com.otilm.api.model.common.enums.cryptography.SignatureAlgorithm;
import com.otilm.api.model.common.signature.DocumentTransferMode;
import com.otilm.api.model.common.validation.SignatureFamilyFormat;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.validation.ContentSigningWorkflowType;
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
import lombok.With;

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

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ContentSigningWorkflowType
    @With
    @Schema(description = "Signing workflow type the family belongs to; must be `document_signing`, `code_signing` or "
            + "`custom_signing`. When it is absent, the platform treats the families `pades`, `xades`, `cades` and "
            + "`jades` as `document_signing` and every other family as `custom_signing`; a code-signing family must "
            + "therefore state it.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private SigningWorkflowType workflowType;

    @NotEmpty
    @Valid
    @LevelLadder
    @With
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
    @Schema(description = "Digest algorithms the family uses for timestamp imprints. The family must list exactly "
            + "the digests it may use, as a timestamp source must accept each of them. Absent when the family "
            + "leaves them unspecified.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Set<@NotNull DigestAlgorithm> timestampImprintDigestAlgorithms;
}
