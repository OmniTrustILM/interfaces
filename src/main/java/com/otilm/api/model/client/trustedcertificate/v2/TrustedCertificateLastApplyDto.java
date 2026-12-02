package com.otilm.api.model.client.trustedcertificate.v2;

import com.otilm.api.model.client.trustedcertificate.TrustedCertificateApplyState;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Schema(description = "The last deployment of the trusted certificates to the platform")
public class TrustedCertificateLastApplyDto {

    @Schema(description = "Deployment id the platform assigned; the reference to quote to support",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String deploymentId;

    // ALL_OF_REF keeps this description off the shared component; see ConnectorInterfaceDto.
    @Schema(description = "Whether the deployment is still running, succeeded or failed",
            requiredMode = Schema.RequiredMode.REQUIRED, schemaResolution = Schema.SchemaResolution.ALL_OF_REF)
    private TrustedCertificateApplyState state;

    @Schema(description = "When the deployment started", requiredMode = Schema.RequiredMode.REQUIRED)
    private OffsetDateTime startedAt;

    @Schema(description = "When the deployment finished, absent while it is in progress",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private OffsetDateTime finishedAt;

}
