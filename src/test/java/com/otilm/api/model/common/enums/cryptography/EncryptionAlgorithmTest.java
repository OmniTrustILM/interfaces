package com.otilm.api.model.common.enums.cryptography;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.ValueInstantiationException;
import com.otilm.api.exception.ValidationException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;
import javax.crypto.Cipher;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class EncryptionAlgorithmTest {
    @ParameterizedTest
    @MethodSource("profiles")
    void algorithm_publishesTheContractCode_andDecodesIt(EncryptionAlgorithm algorithm, String expectedCode)
            throws Exception {
        // given
        ObjectMapper mapper = new ObjectMapper();

        // when
        String encoded = mapper.writeValueAsString(algorithm);
        EncryptionAlgorithm decoded = mapper.readValue(encoded, EncryptionAlgorithm.class);

        // then
        assertEquals(expectedCode, algorithm.getCode());
        assertEquals(mapper.writeValueAsString(expectedCode), encoded);
        assertEquals(algorithm, decoded);
        assertTrue(algorithm.getLabel() != null && !algorithm.getLabel().isBlank());
        assertTrue(algorithm.getDescription() != null && !algorithm.getDescription().isBlank());
    }

    @ParameterizedTest
    @EnumSource(EncryptionAlgorithm.class)
    void typedField_rejectsTheCodeInAnotherLetterCase(EncryptionAlgorithm algorithm) {
        // given
        String json = "\"" + inAnotherLetterCase(algorithm.getCode()) + "\"";

        // when
        Executable decode = () -> new ObjectMapper().readValue(json, EncryptionAlgorithm.class);

        // then
        ValueInstantiationException thrown = assertThrows(ValueInstantiationException.class, decode);
        assertInstanceOf(ValidationException.class, thrown.getCause());
    }

    @ParameterizedTest
    @EnumSource(EncryptionAlgorithm.class)
    void attributeValue_readsTheCodeInAnotherLetterCase(EncryptionAlgorithm algorithm) {
        // when
        EncryptionAlgorithm read = EncryptionAlgorithm.findByCodeIgnoringCase(inAnotherLetterCase(algorithm.getCode()));

        // then
        assertEquals(algorithm, read);
    }

    static Stream<Arguments> profiles() {
        return Stream
                .of(arguments(EncryptionAlgorithm.RSA_PKCS1_V1_5, "RSA/ECB/PKCS1Padding"),
                        arguments(EncryptionAlgorithm.RSA_OAEP_SHA1, "RSA/ECB/OAEPWithSHA-1AndMGF1Padding"),
                        arguments(EncryptionAlgorithm.RSA_OAEP_SHA256, "RSA/ECB/OAEPWithSHA-256AndMGF1Padding"),
                        arguments(EncryptionAlgorithm.RSA_OAEP_SHA384, "RSA/ECB/OAEPWithSHA-384AndMGF1Padding"),
                        arguments(EncryptionAlgorithm.RSA_OAEP_SHA512, "RSA/ECB/OAEPWithSHA-512AndMGF1Padding"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("jcaNames")
    void jcaName_resolvesExplicitProfilesAndAliases(String name, EncryptionAlgorithm expected) {
        // given
        // when
        Optional<EncryptionAlgorithm> selected = EncryptionAlgorithm.lookupByJcaName(name);

        // then
        assertEquals(expected, selected.orElseThrow());
    }

    static Stream<Arguments> jcaNames() {
        return profiles().flatMap(profile -> {
            EncryptionAlgorithm algorithm = (EncryptionAlgorithm) profile.get()[0];
            String code = (String) profile.get()[1];
            return Stream
                    .of(code, code.replace("/ECB/", "/NONE/"), code.replace("SHA-", "SHA"),
                            code.replace("/ECB/", "/NONE/").replace("SHA-", "SHA").toLowerCase(Locale.ROOT))
                    .distinct()
                    .map(name -> arguments(named(name, name), algorithm));
        });
    }

    @Test
    void jcaName_doesNotMisclassifyBouncyCastleBareRsaAsPkcs1() throws Exception {
        // given
        String ambiguousName = "RSA";
        String rawRsaName = "RSA/ECB/NoPadding";
        byte[] plaintext = {1};
        BouncyCastleProvider provider = new BouncyCastleProvider();
        KeyPair keyPair = KeyPairGenerator.getInstance("RSA").generateKeyPair();
        Cipher bareRsa = Cipher.getInstance(ambiguousName, provider);
        Cipher rawRsa = Cipher.getInstance(rawRsaName, provider);
        bareRsa.init(Cipher.ENCRYPT_MODE, keyPair.getPublic());
        rawRsa.init(Cipher.ENCRYPT_MODE, keyPair.getPublic());
        byte[] expectedRawCiphertext = rawRsa.doFinal(plaintext);
        byte[] actualCiphertext = bareRsa.doFinal(plaintext);

        // when
        Optional<EncryptionAlgorithm> selected = EncryptionAlgorithm.lookupByJcaName(bareRsa.getAlgorithm());

        // then
        assertArrayEquals(expectedRawCiphertext, actualCiphertext);
        assertTrue(selected.isEmpty());
    }

    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = {
            "RSA",
            "rsa",
            "AES/GCM/NoPadding",
            "RSA/ECB/OAEPPadding",
            "RSA/ECB/NoPadding",
            "RSA/ECB/OAEPWithSHA-224AndMGF1Padding",
            " RSA "})
    void jcaName_returnsEmptyForUnsupportedOrUnspecifiedProfiles(String unsupportedName) {
        // given
        // when
        Optional<EncryptionAlgorithm> selected = EncryptionAlgorithm.lookupByJcaName(unsupportedName);

        // then
        assertTrue(selected.isEmpty());
    }

    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = {
            "AES/GCM/NoPadding",
            "RSA",
            "RSA/NONE/PKCS1Padding",
            "RSA/ECB/OAEPWithSHA256AndMGF1Padding",
            "RSA/ECB/OAEPPadding",
            "RSA/ECB/NoPadding"})
    void codeReader_rejectsUnknownCodesAndJcaAliasesWithASafeMessage(String unsupportedCode) {
        // given
        String expectedMessage = "Unknown encryption algorithm code.";

        // when
        Executable read = () -> EncryptionAlgorithm.findByCode(unsupportedCode);

        // then
        assertTrue(EncryptionAlgorithm.lookupByCode(unsupportedCode).isEmpty());
        assertEquals(expectedMessage, assertThrows(ValidationException.class, read).getMessage());
    }

    private static String inAnotherLetterCase(String code) {
        String upper = code.toUpperCase(Locale.ROOT);
        return upper.equals(code) ? code.toLowerCase(Locale.ROOT) : upper;
    }
}
