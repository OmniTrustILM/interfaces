package com.otilm.api.model.core.v2;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/** The certificates a prepared CVCA rollover added to the inventory, both related to the CVCA by a link relation. */
@Getter
@Setter
@ToString
@Schema(name = "ClientCvcaRolloverPrepareResponseDto")
public class ClientCvcaRolloverPrepareResponseDto {

    @Schema(description = "UUID of the certificate of the new CVCA key", requiredMode = Schema.RequiredMode.REQUIRED)
    private String newCvcaCertificateUuid;

    @Schema(description = "UUID of the link certificate that the current key signed for the new CVCA key",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String linkCertificateUuid;
}
