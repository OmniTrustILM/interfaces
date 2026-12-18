package com.otilm.api.model.client.trustedcertificate.v2;

import com.otilm.api.model.client.trustedcertificate.TrustedCertificatePlatformState;
import com.otilm.api.model.client.trustedcertificate.TrustedCertificatePurpose;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.Set;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TrustedCertificateListDto {

    @Schema(description = "UUID of the Trusted Certificate", requiredMode = Schema.RequiredMode.REQUIRED)
    private String uuid;

    @Schema(description = "UUID of the inventory certificate that is trusted",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String certificateUuid;

    @Schema(description = "Certificate issuer DN", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String issuer;

    @Schema(description = "Subject alternative names", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String san;

    @Schema(description = "Certificate serial number", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String serialNumber;

    @Schema(description = "Certificate subject DN", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String subject;

    @Schema(description = "SHA-256 fingerprint of the certificate", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String thumbprint;

    @Schema(description = "Certificate validity start date", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private OffsetDateTime notBefore;

    @Schema(description = "Certificate expiration date", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private OffsetDateTime notAfter;

    @Schema(description = "Purposes the certificate is trusted for; empty only while a platform removal is pending",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Set<TrustedCertificatePurpose> purposes;

    // ALL_OF_REF keeps this description off the shared component; see ConnectorInterfaceDto.
    @Schema(description = "Present when ILM manages platform trust and the certificate has the platform purpose or "
            + "a pending platform removal", requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            schemaResolution = Schema.SchemaResolution.ALL_OF_REF)
    private TrustedCertificatePlatformState platformState;

    @Schema(description = "Reason for a failed, removalFailed, missing or unknown platform state",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String platformStateMessage;

    @Schema(description = "When the platform state was last checked", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private OffsetDateTime platformStateCheckedAt;

    @Schema(description = "The certificate has not expired and expires within the expiring threshold that applies "
            + "to it: its RA profile's when the profile has validation settings, otherwise the platform validation "
            + "threshold, 30 days when not set", requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean expiring;

    @Schema(description = "The inventory certificate is archived. It keeps its trust, and Add and Update refuse new "
            + "purposes for it until it is unarchived", requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean archived;

}
