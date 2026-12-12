package com.otilm.api.model.client.trustedcertificate.v2;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Schema(description = "Health of platform trust in ILM. With the provisioning source it describes the comparison "
        + "between the trusted certificates and the platform; with the deployment source, the sync of the deployment "
        + "configuration into the trusted certificates, which runs at each start.")
public class TrustedCertificateSyncDto {

    @Schema(description = "Whether ILM has completed its first load of platform trust since the upgrade: the first "
            + "import from the platform, or the first sync of the deployment configuration",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean initialImportDone;

    @Schema(description = "When the platform was last compared, or the deployment configuration last synced, "
            + "successfully", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private OffsetDateTime lastSuccessfulCheckAt;

    @Schema(description = "Why the last comparison or sync failed, absent when it succeeded",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String lastError;

    // ALL_OF_REF keeps this description off the shared component; see ConnectorInterfaceDto.
    @Schema(description = "The last deployment to the platform. Absent when ILM does not manage platform trust, as "
            + "with the deployment source, before the first deployment, and when the platform does not report "
            + "deployment status.", requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            schemaResolution = Schema.SchemaResolution.ALL_OF_REF)
    private TrustedCertificateLastApplyDto lastApply;

}
