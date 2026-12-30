package com.otilm.api.model.core.certificate;

import com.otilm.api.model.core.logging.Sensitive;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "ASN.1 structure of a certificate and of its certificate request")
public class CertificateAsn1Dto {

    @Schema(description = "ASN.1 structure of the certificate. Absent while no certificate content is stored.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @Sensitive
    private Asn1NodeDto certificate;

    @Schema(description = "ASN.1 structure of the certificate request. Absent when no request is stored.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @Sensitive
    private Asn1NodeDto certificateRequest;
}
