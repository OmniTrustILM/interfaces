package com.otilm.api.model.client.trustedcertificate.v2;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Schema(description = "Health of the comparison between the trusted certificates and the platform")
public class TrustedCertificateSyncDto {

    @Schema(description = "Whether ILM has completed its first load of the platform trust",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean initialImportDone;

    @Schema(description = "When the platform was last compared successfully",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private OffsetDateTime lastSuccessfulCheckAt;

    @Schema(description = "Why the last comparison failed, absent when it succeeded",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String lastError;

    // ALL_OF_REF keeps this description off the shared component; see ConnectorInterfaceDto.
    @Schema(description = "The last deployment of the trusted certificates to the platform. Its deployment id is the "
            + "reference to quote to support. Absent when ILM does not manage platform trust, before the first "
            + "deployment, and when the platform does not report deployment status. The platform's own error text "
            + "is never included.", requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            schemaResolution = Schema.SchemaResolution.ALL_OF_REF)
    private TrustedCertificateLastApplyDto lastApply;

}
