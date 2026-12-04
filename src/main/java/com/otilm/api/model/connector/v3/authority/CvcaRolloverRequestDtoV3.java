package com.otilm.api.model.connector.v3.authority;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.otilm.api.model.common.attribute.common.MetadataAttribute;
import com.otilm.api.model.connector.v3.AuthorityV3ScopedRequestDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Body of the CVCA rollover activate and cancel operations: the CVCA whose staged rollover is meant. A stateless
 * connector may need the metadata its prepare response returned.
 */
@Getter
@Setter
@ToString(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "CvcaRolloverRequestDtoV3")
public class CvcaRolloverRequestDtoV3 extends AuthorityV3ScopedRequestDto {

    @Schema(description = "Base64 of the DER of the CVCA certificate whose staged rollover is meant, the one the "
            + "rollover was prepared for", format = "byte", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "cvcaCertificate is required")
    private String cvcaCertificate;

    @Schema(description = "The metadata of the prepare response, replayed so that a stateless connector can find the "
            + "staged rollover", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private List<MetadataAttribute> meta;
}
