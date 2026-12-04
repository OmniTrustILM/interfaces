package com.otilm.api.model.connector.v3.authority;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.otilm.api.model.connector.v3.AuthorityV3ScopedRequestDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Body of the CVCA rollover prepare operation: the CVCA whose key is to change and the holder reference of its next
 * key. The request never carries a private key.
 */
@Getter
@Setter
@ToString(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "CvcaRolloverPrepareRequestDtoV3")
public class CvcaRolloverPrepareRequestDtoV3 extends AuthorityV3ScopedRequestDto {

    @Schema(description = "Base64 of the DER of the current CVCA certificate, the one whose key is to change; its "
            + "holder reference identifies the CVCA at the connector", format = "byte",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "cvcaCertificate is required")
    private String cvcaCertificate;

    @Schema(description = "The holder reference of the new CVCA key. The sequence number must differ from the one of "
            + "the current CVCA certificate, since the holder reference identifies the key", example = "SEILMCVCA00002",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "nextHolderReference is required")
    private String nextHolderReference;
}
