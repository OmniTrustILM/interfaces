package com.otilm.api.model.client.trustedcertificate.v2;

import com.otilm.api.model.client.trustedcertificate.TrustedCertificatePurpose;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.Set;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Schema(description = "Certificate of the deployment's platform trust bundle")
public class PlatformBundleCertificateDto {

    @Schema(description = "Certificate subject DN", requiredMode = Schema.RequiredMode.REQUIRED)
    private String subject;

    @Schema(description = "Certificate issuer DN", requiredMode = Schema.RequiredMode.REQUIRED)
    private String issuer;

    @Schema(description = "Certificate serial number", requiredMode = Schema.RequiredMode.REQUIRED)
    private String serialNumber;

    @Schema(description = "Certificate SHA-256 fingerprint", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fingerprint;

    @Schema(description = "Certificate validity start date", requiredMode = Schema.RequiredMode.REQUIRED)
    private OffsetDateTime notBefore;

    @Schema(description = "Certificate expiration date", requiredMode = Schema.RequiredMode.REQUIRED)
    private OffsetDateTime notAfter;

    @Schema(description = "The certificate has not expired and expires within the platform validation expiring "
            + "threshold, 30 days when not set", requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean expiring;

    @Schema(description = "UUID of the inventory certificate with the same fingerprint; absent when the certificate is "
            + "not in the inventory", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String certificateUuid;

    @Schema(description = "Purposes the certificate is trusted for: always platform, and validation when its inventory "
            + "certificate is trusted for validation", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Set<TrustedCertificatePurpose> purposes;

}
