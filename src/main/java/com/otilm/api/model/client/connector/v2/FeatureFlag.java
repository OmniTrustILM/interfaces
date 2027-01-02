package com.otilm.api.model.client.connector.v2;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Schema(enumAsRef = true,
        description = "Capability or restriction advertised by a connector on one of its interfaces, beyond the version "
                + "contract. An enforced flag applies only when the connector lists the flag for that interface; Core "
                + "checks the flag before invoking a flag-dependent operation. "
                + "An informational flag only advertises: Core handles its behavior whether the connector lists it or "
                + "not.")
public enum FeatureFlag implements IPlatformEnum {

    STATELESS("stateless", "Stateless", "A stateless connector does not require persistence layer (e.g. database)",
            FeatureFlagBehavior.INFORMATIONAL, null),
    OPEN_METRICS("openMetrics", "OpenMetrics", "Metrics are exposed in OpenMetrics format",
            FeatureFlagBehavior.INFORMATIONAL, List.of(ConnectorInterface.METRICS)),
    ASYNCHRONOUS("asynchronous", "Asynchronous", "Supports asynchronous operations", FeatureFlagBehavior.ENFORCED,
            List.of(ConnectorInterface.CRYPTOGRAPHY)),
    KEY_IMPORT("keyImport", "Key Import",
            "Supports importing key material supplied as a protected PKCS#8 envelope into the technology. A request "
                    + "carrying the envelope and the passphrase that opens it is as sensitive as the key itself: the transport "
                    + "is trusted with it as it is with connector credentials, and the request must not outlive its operation, "
                    + "so over a message broker it expires with the operation timeout.",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.CRYPTOGRAPHY)),
    KEY_EXPORT("keyExport", "Key Export",
            "Supports exporting key material as a protected PKCS#8 envelope; only keys created or imported as "
                    + "exportable can be exported. A connector declaring this must publish the reserved keyExportable attribute "
                    + "in its create-key attribute schema: a v3 data attribute named keyExportable with boolean content, exactly "
                    + "one content item, required, defaulting to false. It carries the exportable intent at creation time, so "
                    + "key creation needs no field of its own, and it participates in keyCreationId replay equivalence like any "
                    + "other create-key attribute. The connector maps it to the technology's own extractability control, which "
                    + "is set once when the key is created and never raised afterwards. The export request carries the "
                    + "passphrase and the response the envelope it protects, so together they are as sensitive as the key "
                    + "itself: the transport is trusted with them as it is with connector credentials, and the request must not "
                    + "outlive its operation, so over a message broker it expires with the operation timeout.",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.CRYPTOGRAPHY)),
    UNLISTABLE_TOKEN("unlistableToken", "Unlistable Token",
            "Declares that no token of the connector can list the keys it holds, as with a technology whose API "
                    + "has no listing. The connector refuses key listing and resolution. The platform onboards none "
                    + "of the tokens' keys and refuses to remove a key from the inventory while it stays on the token, "
                    + "because a removed key could not be onboarded again. A connector without this flag must list and "
                    + "resolve the keys of every type it can list.",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.CRYPTOGRAPHY)),
    DATA_DIGEST_SIGNING("dataDigestSigning", "Data Digest Signing",
            "Signs items that are already digests without hashing them again: accepts signatureInputMode "
                    + "dataDigest on the sign request",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.CRYPTOGRAPHY)),
    SIGNER_BOUND_AT_CREATION("signerBoundAtCreation", "Signer Bound at Creation",
            "Supports binding a key pair to its signer when the key is created. The connector lists its signer "
                    + "attributes like any other connector, and the create-key attributes of a new key pair carry "
                    + "their values; on a rekey the platform states the replaced key's signer in the reserved "
                    + "boundSigner attribute instead, which the connector must publish in its create-key "
                    + "attribute schema. The connector must refuse a request carrying both and must return the "
                    + "canonical signer with every key pair it creates. Every key pair of such a connector is bound, "
                    + "and its listing and resolution must report a bound key pair as refused where they would report "
                    + "it as available. The flag excludes keyImport, whose keys arrive without a signer, and the platform "
                    + "refuses a connector declaring both. A key of any other connector binds at its first "
                    + "certificate request.",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.KEY_LIFECYCLE)),
    SECRET_VERSIONING("secretVersioning", "Secret Versioning",
            "Supports versioning of secrets, allowing to keep track of history of secrets.",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.SECRET)),
    SECRET_ROTATION("secretRotation", "Secret Rotation", "Supports triggering rotation of secrets",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.SECRET)),
    TIMESTAMPING("timestamping", "Timestamping",
            "Selects the dedicated timestamping workflow, which issues RFC 3161 time-stamp tokens. A signature "
                    + "formatting connector advertises exactly one of the timestamping and contentSigning flags.",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.SIGNATURE_FORMATTING)),
    CONTENT_SIGNING("contentSigning", "Content Signing",
            "Formats document, code and custom signatures in every family the connector declares. A signature formatting "
                    + "connector advertises exactly one of the timestamping and contentSigning flags.",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.SIGNATURE_FORMATTING)),
    CERTIFICATE_REGISTRATION("certificateRegistration", "Certificate Registration",
            "Supports pre-registering a certificate's identity (Subject DN, SAN, extensions) at the upstream CA before a CSR exists",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.AUTHORITY)),
    CERTIFICATE_STATUS_POLLING("certificateStatusPolling", "Certificate Status Polling",
            "Supports being polled for asynchronous operation completion; the platform polls the status endpoint rather than relying on out-of-band/manual completion",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.AUTHORITY)),
    CERTIFICATE_REQUEST_STRUCTURED("certificateRequestStructured", "Structured Certificate Request",
            "Accepts the structured requestContent model (typed RDNs, SANs, extensions) on register/issue/renew instead of only the flat subjectDn/subjectAltName/extensions fields",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.AUTHORITY)),
    CERTIFICATE_IDENTITY_OVERRIDE("certificateIdentityOverride", "Certificate Identity Override",
            "Applies an authoritative platform-supplied identity to a forwarded CSR per the CA technology (EJBCA End Entity override; CRMF raVerified), without the platform stripping or re-signing the CSR",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.AUTHORITY)),
    DISCOVERY_STOP_RESUME("discoveryStopResume", "Discovery Stop and Resume",
            "Supports pausing a running discovery with a resumable checkpoint and resuming it later",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.DISCOVERY)),
    CERTIFICATE_RENEWAL_INFO("certificateRenewalInfo", "Certificate Renewal Information",
            "Supports reporting the renewal window suggested by the certificate authority for an issued certificate",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.AUTHORITY)),
    DISCOVERY_INCREMENTAL("discoveryIncremental", "Incremental Discovery",
            "Honours discoverSince on initiate and discovers only items created or changed since then",
            FeatureFlagBehavior.ENFORCED, List.of(ConnectorInterface.DISCOVERY));

    public enum FeatureFlagBehavior {
        ENFORCED,
        INFORMATIONAL
    }

    private static final FeatureFlag[] VALUES;

    static {
        VALUES = values();
    }

    private final String code;
    private final String label;
    private final String description;
    private final FeatureFlagBehavior behavior;
    private final List<ConnectorInterface> applicableInterfaces;

    FeatureFlag(String code, String label, String description, FeatureFlagBehavior behavior,
            List<ConnectorInterface> applicableInterfaces) {
        this.code = code;
        this.label = label;
        this.description = description;
        this.behavior = behavior;
        this.applicableInterfaces = applicableInterfaces;
    }

    @Override
    @JsonValue
    public String getCode() {
        return this.code;
    }

    @Override
    public String getLabel() {
        return this.label;
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    public FeatureFlagBehavior getBehavior() {
        return behavior;
    }

    public List<ConnectorInterface> getApplicableInterfaces() {
        return applicableInterfaces;
    }

    @Override
    public String getReferenceDescription() {
        String interfaces = appliesToAnyInterface()
                ? "any interface"
                : applicableInterfacesPhrase(applicableInterfaces);
        String heading = "**%s** (%s; %s)".formatted(label, behavior.name().toLowerCase(Locale.ROOT), interfaces);
        return headingWithDescription(heading);
    }

    private boolean appliesToAnyInterface() {
        return applicableInterfaces == null;
    }

    static String applicableInterfacesPhrase(List<ConnectorInterface> interfaces) {
        String codes = interfaces
                .stream()
                .map(connectorInterface -> "`" + connectorInterface.getCode() + "`")
                .collect(Collectors.joining(", "));
        return codes + (interfaces.size() == 1 ? " interface" : " interfaces");
    }

    @JsonCreator
    public static FeatureFlag findByCode(String code) {
        return Arrays
                .stream(VALUES)
                .filter(k -> k.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new ValidationException(
                        ValidationError.create("Unknown common feature flag code {}", code)));
    }
}
