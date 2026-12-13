package com.otilm.api.model.common.enums.cryptography;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import lombok.Getter;
import org.bouncycastle.asn1.ASN1Encodable;
import org.bouncycastle.asn1.ASN1Integer;
import org.bouncycastle.asn1.ASN1ObjectIdentifier;
import org.bouncycastle.asn1.DERNull;
import org.bouncycastle.asn1.nist.NISTObjectIdentifiers;
import org.bouncycastle.asn1.pkcs.PKCSObjectIdentifiers;
import org.bouncycastle.asn1.pkcs.RSASSAPSSparams;
import org.bouncycastle.asn1.x509.AlgorithmIdentifier;
import org.bouncycastle.asn1.x9.X9ObjectIdentifiers;

/**
 * Published with {@code enumAsRef}, so every operation that names an algorithm reaches this one component. Its
 * description therefore says what an algorithm means on its own terms, and leaves per-operation obligations to the
 * operation that imposes them.
 */
@Schema(enumAsRef = true,
        description = "Signature algorithm, named by its code. It says nothing about a digest an operation takes as a "
                + "parameter of its own. Only the RSA, RSA-PSS and ECDSA codes spell their digest out: such an algorithm "
                + "hashes its input with that digest and signs the result, so naming the algorithm names that digest. "
                + "RSA-PSS codes use MGF1 with the same hash as the code, a salt as long as that hash's output, and "
                + "trailer field 1. The other algorithms take their input whole and hash it inside as their standard "
                + "defines. For them the platform records the digest it pairs the algorithm with and applies to the "
                + "document itself, one layer above the signature algorithm (in CMS, the message-digest algorithm, as "
                + "RFC 8419, RFC 9882 and RFC 9814 specify). Ed25519 "
                + "commits to SHA-512, FALCON-1024 commits to SHA-512, ML-DSA-44 commits to SHA-512, ML-DSA-65 "
                + "commits to SHA-512, ML-DSA-87 commits to SHA-512, SLH-DSA-SHA2-128S commits to SHA-256, "
                + "SLH-DSA-SHA2-128F commits to SHA-256, SLH-DSA-SHA2-192S commits to SHA-512, SLH-DSA-SHA2-192F "
                + "commits to SHA-512, SLH-DSA-SHA2-256S commits to SHA-512, SLH-DSA-SHA2-256F commits to SHA-512, "
                + "and Ed448 commits to SHAKE256, which is not a DigestAlgorithm value.")
public enum SignatureAlgorithm implements IPlatformEnum {
    SHA256_WITH_RSA("SHA256withRSA", "RSASSA-PKCS_v1.5 using SHA256", "RSA signature with SHA-256 digest",
            new AlgorithmIdentifier(PKCSObjectIdentifiers.sha256WithRSAEncryption, DERNull.INSTANCE),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha256), false),
    SHA384_WITH_RSA("SHA384withRSA", "RSASSA-PKCS_v1.5 using SHA384", "RSA signature with SHA-384 digest",
            new AlgorithmIdentifier(PKCSObjectIdentifiers.sha384WithRSAEncryption, DERNull.INSTANCE),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha384), false),
    SHA512_WITH_RSA("SHA512withRSA", "RSASSA-PKCS_v1.5 using SHA512", "RSA signature with SHA-512 digest",
            new AlgorithmIdentifier(PKCSObjectIdentifiers.sha512WithRSAEncryption, DERNull.INSTANCE),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha512), false),
    SHA256_WITH_RSA_PSS("SHA256withRSAandMGF1", "RSASSA-PSS using SHA256", "RSA-PSS signature with SHA-256 digest",
            createPssAlgorithmIdentifier(NISTObjectIdentifiers.id_sha256, 32),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha256), false),
    SHA384_WITH_RSA_PSS("SHA384withRSAandMGF1", "RSASSA-PSS using SHA384", "RSA-PSS signature with SHA-384 digest",
            createPssAlgorithmIdentifier(NISTObjectIdentifiers.id_sha384, 48),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha384), false),
    SHA512_WITH_RSA_PSS("SHA512withRSAandMGF1", "RSASSA-PSS using SHA512", "RSA-PSS signature with SHA-512 digest",
            createPssAlgorithmIdentifier(NISTObjectIdentifiers.id_sha512, 64),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha512), false),
    SHA256_WITH_ECDSA("SHA256withECDSA", "ECDSA using SHA256", "ECDSA signature with SHA-256 digest",
            new AlgorithmIdentifier(X9ObjectIdentifiers.ecdsa_with_SHA256),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha256), false),
    SHA384_WITH_ECDSA("SHA384withECDSA", "ECDSA using SHA384", "ECDSA signature with SHA-384 digest",
            new AlgorithmIdentifier(X9ObjectIdentifiers.ecdsa_with_SHA384),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha384), false),
    SHA512_WITH_ECDSA("SHA512withECDSA", "ECDSA using SHA512", "ECDSA signature with SHA-512 digest",
            new AlgorithmIdentifier(X9ObjectIdentifiers.ecdsa_with_SHA512),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha512), false),
    ED25519("Ed25519", "Pure EdDSA with Edwards25519", "Edwards-curve DSA with Curve25519",
            new AlgorithmIdentifier(new ASN1ObjectIdentifier("1.3.101.112")),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha512), true),
    ED448("Ed448", "Pure EdDSA with Edwards448", "Edwards-curve DSA with Curve448",
            new AlgorithmIdentifier(new ASN1ObjectIdentifier("1.3.101.113")),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_shake256_len, new ASN1Integer(512)), true),
    FALCON_1024("FALCON-1024", "FALCON-1024", "Post-quantum FALCON-1024 lattice-based signature scheme",
            new AlgorithmIdentifier(new ASN1ObjectIdentifier("1.3.9999.3.14")),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha512), true),
    ML_DSA_44("ML-DSA-44", "ML-DSA-44 (Dilithium)",
            "Post-quantum Module-Lattice-Based digital signature, NIST FIPS 204 level 2",
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_ml_dsa_44),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha512), true),
    ML_DSA_65("ML-DSA-65", "ML-DSA-65 (Dilithium)",
            "Post-quantum Module-Lattice-Based digital signature, NIST FIPS 204 level 3",
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_ml_dsa_65),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha512), true),
    ML_DSA_87("ML-DSA-87", "ML-DSA-87 (Dilithium)",
            "Post-quantum Module-Lattice-Based digital signature, NIST FIPS 204 level 5",
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_ml_dsa_87),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha512), true),
    SLH_DSA_SHA2_128S("SLH-DSA-SHA2-128S", "SLH-DSA-SHA2-128S (SPHINCS+)",
            "Post-quantum stateless hash-based signature, NIST FIPS 205 SHA2-128S",
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_slh_dsa_sha2_128s),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha256), true),
    SLH_DSA_SHA2_128F("SLH-DSA-SHA2-128F", "SLH-DSA-SHA2-128F (SPHINCS+)",
            "Post-quantum stateless hash-based signature, NIST FIPS 205 SHA2-128F",
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_slh_dsa_sha2_128f),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha256), true),
    SLH_DSA_SHA2_192S("SLH-DSA-SHA2-192S", "SLH-DSA-SHA2-192S (SPHINCS+)",
            "Post-quantum stateless hash-based signature, NIST FIPS 205 SHA2-192S",
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_slh_dsa_sha2_192s),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha512), true),
    SLH_DSA_SHA2_192F("SLH-DSA-SHA2-192F", "SLH-DSA-SHA2-192F (SPHINCS+)",
            "Post-quantum stateless hash-based signature, NIST FIPS 205 SHA2-192F",
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_slh_dsa_sha2_192f),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha512), true),
    SLH_DSA_SHA2_256S("SLH-DSA-SHA2-256S", "SLH-DSA-SHA2-256S (SPHINCS+)",
            "Post-quantum stateless hash-based signature, NIST FIPS 205 SHA2-256S",
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_slh_dsa_sha2_256s),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha512), true),
    SLH_DSA_SHA2_256F("SLH-DSA-SHA2-256F", "SLH-DSA-SHA2-256F (SPHINCS+)",
            "Post-quantum stateless hash-based signature, NIST FIPS 205 SHA2-256F",
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_slh_dsa_sha2_256f),
            new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha512), true);

    private static final SignatureAlgorithm[] VALUES;

    static {
        VALUES = values();
    }

    private static AlgorithmIdentifier createPssAlgorithmIdentifier(ASN1ObjectIdentifier hashOid, int saltLength) {
        AlgorithmIdentifier hashAlgId = new AlgorithmIdentifier(hashOid, DERNull.INSTANCE);
        AlgorithmIdentifier mgfAlgId = new AlgorithmIdentifier(PKCSObjectIdentifiers.id_mgf1, hashAlgId);
        RSASSAPSSparams pssParams = new RSASSAPSSparams(hashAlgId, mgfAlgId, new ASN1Integer(saltLength),
                RSASSAPSSparams.DEFAULT_TRAILER_FIELD);
        return new AlgorithmIdentifier(PKCSObjectIdentifiers.id_RSASSA_PSS, pssParams);
    }

    @Schema(description = "Signature algorithm code", examples = {"SHA256withECDSA"},
            requiredMode = Schema.RequiredMode.REQUIRED)
    private final String code;
    private final String label;
    private final String description;
    @Getter
    private final AlgorithmIdentifier algorithmIdentifier;
    /**
     * The CMS form: a SHA-2 identifier has absent parameters, and Ed448's SHAKE256 carries its output length. RSA
     * PKCS#1 v1.5 is the only scheme that puts this identifier into what it signs, a {@code DigestInfo}, where RFC 8017
     * needs explicit NULL parameters, so build that one from the algorithm OID with {@code DERNull.INSTANCE}.
     */
    @Getter
    private final AlgorithmIdentifier digestAlgorithmIdentifier;
    @Getter
    private final boolean digestAlgorithmIsImplicit;

    SignatureAlgorithm(String code, String label, String description, AlgorithmIdentifier algorithmIdentifier,
            AlgorithmIdentifier digestAlgorithmIdentifier, boolean digestAlgorithmIsImplicit) {
        this.code = code;
        this.label = label;
        this.description = description;
        this.algorithmIdentifier = algorithmIdentifier;
        this.digestAlgorithmIdentifier = digestAlgorithmIdentifier;
        this.digestAlgorithmIsImplicit = digestAlgorithmIsImplicit;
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

    /**
     * Matches an identifier that encodes this algorithm in any form its standard allows. RFC 4055 treats NULL and
     * absent parameters alike on an RSA identifier and on the hash identifiers inside RSASSA-PSS parameters.
     */
    public boolean isIdentifiedBy(AlgorithmIdentifier identifier) {
        return algorithmIdentifier.getAlgorithm().equals(identifier.getAlgorithm())
                && hasEquivalentParameters(identifier.getParameters());
    }

    private boolean hasEquivalentParameters(ASN1Encodable parameters) {
        ASN1Encodable own = algorithmIdentifier.getParameters();
        if (own instanceof RSASSAPSSparams pss) {
            return isSamePssScheme(pss, parameters);
        }
        if (DERNull.INSTANCE.equals(own)) {
            return parameters == null || DERNull.INSTANCE.equals(parameters);
        }
        return Objects.equals(own, parameters);
    }

    /**
     * Bouncy Castle reports malformed parameters through several unchecked exceptions.
     */
    private static boolean isSamePssScheme(RSASSAPSSparams own, ASN1Encodable parameters) {
        try {
            RSASSAPSSparams signed = RSASSAPSSparams.getInstance(parameters);
            return signed != null && own.equals(withNullHashParameters(signed));
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static RSASSAPSSparams withNullHashParameters(RSASSAPSSparams parameters) {
        AlgorithmIdentifier maskGeneration = parameters.getMaskGenAlgorithm();
        AlgorithmIdentifier maskHash = AlgorithmIdentifier.getInstance(maskGeneration.getParameters());
        return new RSASSAPSSparams(withNullParameters(parameters.getHashAlgorithm()),
                new AlgorithmIdentifier(maskGeneration.getAlgorithm(), withNullParameters(maskHash)),
                new ASN1Integer(parameters.getSaltLength()), new ASN1Integer(parameters.getTrailerField()));
    }

    private static AlgorithmIdentifier withNullParameters(AlgorithmIdentifier hash) {
        return hash.getParameters() == null ? new AlgorithmIdentifier(hash.getAlgorithm(), DERNull.INSTANCE) : hash;
    }

    public static Optional<SignatureAlgorithm> lookupByCode(String code) {
        return Arrays.stream(VALUES).filter(k -> k.code.equalsIgnoreCase(code)).findFirst();
    }

    /** Decodes a typed wire field, which must carry the code exactly as published. */
    @JsonCreator
    public static SignatureAlgorithm findByCode(String code) {
        return Arrays.stream(VALUES).filter(k -> k.code.equals(code)).findFirst().orElseThrow(() -> unknownCode(code));
    }

    /** Resolves an attribute value, which any letter case may spell. */
    public static SignatureAlgorithm findByCodeIgnoringCase(String code) {
        return lookupByCode(code).orElseThrow(() -> unknownCode(code));
    }

    private static ValidationException unknownCode(String code) {
        return new ValidationException(ValidationError.create("Unknown signature algorithm code {}", code));
    }
}
