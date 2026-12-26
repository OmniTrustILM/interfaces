package com.otilm.api.model.client.signing.profile.workflow;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * Raw signing workflow configuration embedded in a {@code SigningProfileDto}.
 *
 * <p>
 * Raw signing requires no Signature Formatting Provider and carries the certificate-purpose constraints.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "RawSigningWorkflowDto", description = "Raw signing workflow configuration."
        + " The digest algorithm is not configured here: the signature algorithm of the signing scheme fixes it.")
@ToString(callSuper = true)
public class RawSigningWorkflowDto extends WorkflowDto {

    @Schema(description = "Demand the nonRepudiation key-usage bit specifically, for commitment-grade profiles. "
            + "Applies to ILM-managed signing only; delegated profile gets always false.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED, defaultValue = "false")
    private boolean requireNonRepudiation;

    @Schema(description = "Extended key usage OIDs the signing certificate must all carry, in dot notation "
            + "(1.3.6.1.5.5.7.3.36 is RFC 9336 id-kp-documentSigning). An empty set accepts any extended key "
            + "usage. Applies to ILM-managed signing only.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Set<String> requiredExtendedKeyUsageOids = new LinkedHashSet<>();

    public RawSigningWorkflowDto() {
        super(SigningWorkflowType.RAW_SIGNING);
    }

    @Override
    @Schema(description = "Signing workflow type", _const = SigningWorkflowType.Codes.RAW_SIGNING,
            requiredMode = Schema.RequiredMode.REQUIRED)
    public SigningWorkflowType getType() {
        return super.getType();
    }
}
