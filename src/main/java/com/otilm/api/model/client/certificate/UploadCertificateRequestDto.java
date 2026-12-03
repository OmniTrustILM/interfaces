package com.otilm.api.model.client.certificate;

import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.core.logging.Sensitive;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import lombok.ToString;

/**
 * Class representing new certificate upload request
 */
@Data
public class UploadCertificateRequestDto {

    // An upload can carry a private key by mistake.
    @ToString.Exclude
    @Sensitive
    @Schema(description = "Base64 Content of the Certificate", requiredMode = Schema.RequiredMode.REQUIRED)
    private String certificate;

    @Schema(description = "Custom Attributes for the Certificate", requiredMode = Schema.RequiredMode.REQUIRED)
    @ToString.Exclude
    private List<RequestAttribute> customAttributes;
}
