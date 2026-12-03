package com.otilm.api.model.client.trustedcertificate.v2;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Schema(name = "TrustedCertificateDtoV2")
@NoArgsConstructor
public class TrustedCertificateDto extends TrustedCertificateListDto {

    @Schema(description = "Raw certificate content serialized as Base64 String in JSON",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private byte[] certificateContent;

}
