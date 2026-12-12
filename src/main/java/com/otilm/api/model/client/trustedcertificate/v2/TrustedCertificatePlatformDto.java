package com.otilm.api.model.client.trustedcertificate.v2;

import com.otilm.api.model.client.trustedcertificate.TrustedCertificatePlatformSource;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Schema(description = "Where platform trust comes from and whether ILM manages it")
public class TrustedCertificatePlatformDto {

    @Schema(description = "Whether ILM manages platform trust in this deployment",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean managed;

    // ALL_OF_REF keeps this description off the shared component; see ConnectorInterfaceDto.
    @Schema(description = "Where platform trust comes from. With the deployment source, the platform purpose of every "
            + "trusted certificate comes from the deployment configuration and is read-only in ILM.",
            requiredMode = Schema.RequiredMode.REQUIRED, schemaResolution = Schema.SchemaResolution.ALL_OF_REF)
    private TrustedCertificatePlatformSource source;

    // ALL_OF_REF keeps this description off the shared component; see ConnectorInterfaceDto.
    @Schema(description = "Health of platform trust in ILM: with the provisioning source, the comparison with the "
            + "platform; with the deployment source, the sync of the deployment configuration into the trusted "
            + "certificates at the last start. Absent when no source is configured.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED, schemaResolution = Schema.SchemaResolution.ALL_OF_REF)
    private TrustedCertificateSyncDto sync;

}
