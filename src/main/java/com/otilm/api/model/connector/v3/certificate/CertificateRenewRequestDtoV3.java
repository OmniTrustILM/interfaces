package com.otilm.api.model.connector.v3.certificate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.common.attribute.common.MetadataAttribute;
import com.otilm.api.model.connector.v3.AuthorityV3ScopedRequestDto;
import com.otilm.api.model.core.enums.CertificateRequestFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Body for v3 /renew. Cert identity is parsed from existingCertificate (X.509: serial + issuer DN; CVC: holder
 * reference + authority reference). Optional meta carries the connector's tracking handle from the original
 * issue/renew/register so stateless connectors (e.g. EJBCA) can resolve the upstream end-entity without an extra
 * lookup.
 */
@Getter
@Setter
@ToString(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CertificateRenewRequestDtoV3 extends AuthorityV3ScopedRequestDto {

    @Schema(description = "Certificate signing request, Base64-encoded. Optional when reuseKey=true.", format = "byte",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String request;

    @Schema(description = "Format of the request. A card verifiable certificate request always arrives with "
            + "format cvc, which Core sends explicitly; an absent format means pkcs10 only", defaultValue = "pkcs10",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private CertificateRequestFormat format;

    @Schema(description = "Base64 of cert to renew. For an X.509 certificate, the serial + issuer DN parsed from it "
            + "constitute the cert identity at the CA. A card verifiable certificate has neither: its identity is the "
            + "holder reference + authority reference, read from the DER certificate that this field holds.",
            format = "byte", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "existingCertificate is required for renew")
    private String existingCertificate;

    @Schema(description = "When true, request (CSR) is optional. Proof-of-possession is delegated to the upstream CA's renewal policy.",
            defaultValue = "false", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private boolean reuseKey;

    @Schema(description = "Renew-specific dynamic attributes (schema from /renew/attributes)",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @ToString.Exclude
    private List<RequestAttribute> attributes;

    @Schema(description = "Optional connector-defined metadata returned by the original issue/renew/register response. "
            + "Replayed here so a stateless connector can resolve the upstream end-entity without an extra lookup.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private List<MetadataAttribute> meta;

    @Schema(description = "Optional structured request content (typed RDNs, SANs, extensions). "
            + "Present ONLY when the connector advertises the CERTIFICATE_REQUEST_STRUCTURED feature flag. "
            + "When present it is the authoritative source of subject identity and extensions for this renewal; "
            + "otherwise identity is derived from existingCertificate as documented above.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @Valid
    private CertificateRequestContent requestContent;

    /**
     * Renew requires a CSR unless {@code reuseKey=true} (in which case proof-of-possession is delegated to the upstream
     * CA's renewal policy).
     */
    @AssertTrue(message = "request (CSR) is required for renew unless reuseKey=true")
    @JsonIgnore
    @Schema(hidden = true)
    public boolean isRequestProvidedOrKeyReused() {
        return reuseKey || (request != null && !request.isBlank());
    }
}
