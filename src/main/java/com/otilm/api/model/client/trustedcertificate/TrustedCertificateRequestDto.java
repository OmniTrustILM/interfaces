package com.otilm.api.model.client.trustedcertificate;

import com.otilm.api.model.core.logging.Sensitive;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
public class TrustedCertificateRequestDto {

    // An upload can carry a private key by mistake.
    @ToString.Exclude
    @Sensitive
    @Schema(description = "Raw certificate content serialized as Base64 String in JSON",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private byte[] certificateContent;

}
