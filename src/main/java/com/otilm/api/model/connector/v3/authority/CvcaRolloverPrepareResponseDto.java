package com.otilm.api.model.connector.v3.authority;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.otilm.api.model.common.attribute.common.MetadataAttribute;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * What a prepared CVCA rollover stages: the certificate of the new CVCA key and the link certificate that the old key
 * signed for it. The old key keeps signing until the rollover is activated. The response never carries a private key.
 */
@Getter
@Setter
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "CvcaRolloverPrepareResponseDtoV3")
public class CvcaRolloverPrepareResponseDto {

    @Schema(description = "Base64 of the DER of the new CVCA certificate, which carries the new holder reference and "
            + "is signed with the new key", format = "byte", requiredMode = Schema.RequiredMode.REQUIRED)
    private String newCvcaCertificate;

    @Schema(description = "Base64 of the DER of the link certificate: the holder reference and the public key of the "
            + "new CVCA, the authority reference of the current CVCA, signed with the current key", format = "byte",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String linkCertificate;

    @Schema(description = "Connector-defined metadata, replayed on activate and cancel so that a stateless connector "
            + "can find the staged rollover", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private List<MetadataAttribute> meta;
}
