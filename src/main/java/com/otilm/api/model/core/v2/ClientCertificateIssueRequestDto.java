package com.otilm.api.model.core.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.core.certificate.CertificateType;
import com.otilm.api.model.core.enums.CertificateRequestFormat;
import com.otilm.api.model.core.logging.Sensitive;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.UUID;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * Request to issue a certificate for an external client from a CSR, including completing a pre-registered certificate,
 * which additionally carries the authorization secret.
 */
@Data
public class ClientCertificateIssueRequestDto {

    @Schema(description = "List of attributes to create CSR. Required if CSR is not provided")
    List<RequestAttribute> csrAttributes;

    @Schema(description = "List of attributes to sign the CSR")
    List<RequestAttribute> signatureAttributes;

    @Schema(description = "List of attributes to sign the alternative private key")
    List<RequestAttribute> altSignatureAttributes;

    // ------------------------------------------------------------------------------------------------------------------
    // Key Related Parameters
    // ------------------------------------------------------------------------------------------------------------------

    @Schema(description = "Certificate signing request encoded as Base64 string. When absent or empty, the request is "
            + "built from csrAttributes and signed with the key named by keyUuid and tokenProfileUuid",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String request;

    @Schema(description = "Format of the request, which says how to read it. pkcs10 and crmf apply to X.509, cvc applies to "
            + "CVC; a format that does not belong to the certificate type is refused. When absent, the default "
            + "format of the certificate type applies: pkcs10 for X.509, cvc for CVC",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private CertificateRequestFormat format;

    @Schema(description = "Type of the certificate to issue. When absent, the certificate is X.509",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private CertificateType certificateType;

    // ------------------------------------------------------------------------------------------------------------------
    // Key Related Parameters
    // ------------------------------------------------------------------------------------------------------------------

    @Schema(description = "Token Profile UUID. Required if CSR is not uploaded")
    private UUID tokenProfileUuid;

    @Schema(description = "Key UUID. Required if CSR is not uploaded")
    private UUID keyUuid;

    @Schema(description = "Token Profile UUID for the alternative key.")
    private UUID altTokenProfileUuid;

    @Schema(description = "Alternative Key UUID.")
    private UUID altKeyUuid;

    // ------------------------------------------------------------------------------------------------------------------
    // Attributes
    // ------------------------------------------------------------------------------------------------------------------

    @Schema(description = "List of RA Profile related Attributes to issue Certificate",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<RequestAttribute> attributes;

    @Schema(description = "List of Custom Attributes")
    private List<RequestAttribute> customAttributes;

    // Format (@Size/@Pattern) is enforced at registration, not here: on the verify path a malformed secret
    // must fail the challenge identically to a wrong one, so no format constraint is applied (no format oracle).
    @EqualsAndHashCode.Exclude
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Schema(description = "One-time authorization secret proving the caller may complete a pre-registered "
            + "certificate. Write-only; ignored for certificates without an active registration.",
            accessMode = Schema.AccessMode.WRITE_ONLY)
    @Sensitive
    private String authorizationSecret;

    // Deliberate allowlist — only non-sensitive fields. Never append request (the CSR) or authorizationSecret.
    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
                .append("attributes", attributes)
                .append("customAttributes", customAttributes)
                .toString();
    }

}
