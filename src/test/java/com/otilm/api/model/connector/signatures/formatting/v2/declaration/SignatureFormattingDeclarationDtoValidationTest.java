package com.otilm.api.model.connector.signatures.formatting.v2.declaration;

import com.otilm.api.model.client.signing.profile.workflow.SigningWorkflowType;
import com.otilm.api.model.common.enums.cryptography.DigestAlgorithm;
import com.otilm.api.model.common.enums.cryptography.SignatureAlgorithm;
import com.otilm.api.model.common.signature.DocumentTransferMode;
import com.otilm.api.model.common.signature.SignatureLevel;
import com.otilm.api.model.common.validation.SignatureFamilyFormat;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SignatureFormattingDeclarationDtoValidationTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void aFamilyUpToTimestampedIsValid() {
        assertEquals(List.of(), violations(declarationOf(pades(SignatureLevel.TIMESTAMPED))));
    }

    @Test
    void aFamilyOnlyTheConnectorKnowsIsValid() {
        assertEquals(List.of(), violations(declarationOf(mrtd())));
    }

    @ParameterizedTest
    @NullSource
    @EnumSource(value = SigningWorkflowType.class, names = {"DOCUMENT_SIGNING", "CODE_SIGNING", "CUSTOM_SIGNING"})
    void aFamilyOfAContentSigningTypeOrOfNoStatedTypeIsValid(SigningWorkflowType workflowType) {
        SignatureFamilyDeclarationDto family = mrtd();
        family.setWorkflowType(workflowType);

        assertEquals(List.of(), violations(declarationOf(family)));
    }

    @ParameterizedTest
    @EnumSource(value = SigningWorkflowType.class, names = {"RAW_SIGNING", "TIMESTAMPING"})
    void aFamilyOfAnyOtherTypeIsInvalid(SigningWorkflowType otherType) {
        SignatureFamilyDeclarationDto family = mrtd();
        family.setWorkflowType(otherType);

        assertEquals(List.of("families[0].workflowType: must be document_signing, code_signing or custom_signing"),
                violations(declarationOf(family)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void aDeclarationWithoutFamiliesIsInvalid(List<SignatureFamilyDeclarationDto> noFamilies) {
        SignatureFormattingDeclarationDto withoutFamilies = new SignatureFormattingDeclarationDto(noFamilies);

        assertEquals(List.of("families: must not be empty"), violations(withoutFamilies));
    }

    @Test
    void anEmptyDeclarationObjectIsInvalid() {
        assertEquals(List.of("families: must not be empty"), violations(new SignatureFormattingDeclarationDto()));
    }

    @Test
    void twoFamiliesWithOneCodeAreInvalid() {
        SignatureFormattingDeclarationDto twoPades = declarationOf(pades(SignatureLevel.SIGNED),
                pades(SignatureLevel.SIGNED));

        assertEquals(List.of("families[1].code: must not repeat a family code; duplicates the family at index 0"),
                violations(twoPades));
    }

    @Test
    void aFamilyWithoutACodeIsInvalid() {
        SignatureFamilyDeclarationDto codeless = pades(SignatureLevel.SIGNED);
        codeless.setCode(null);

        assertEquals(List.of("families[0].code: must not be null"), violations(declarationOf(codeless)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"m", "cose-sign1"})
    void aFamilyWithAWellFormedCodeIsValid(String code) {
        SignatureFamilyDeclarationDto family = mrtd();
        family.setCode(code);

        assertEquals(List.of(), violations(declarationOf(family)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "PAdES", "1pades", "-pades", "pa des", "pades_b", "pkcs#7"})
    void aFamilyWithAMalformedCodeIsInvalid(String malformed) {
        SignatureFamilyDeclarationDto family = mrtd();
        family.setCode(malformed);

        assertEquals(List.of("families[0].code: " + SignatureFamilyFormat.MESSAGE), violations(declarationOf(family)));
    }

    @Test
    void anEmptyFamilyEntryIsInvalid() {
        SignatureFormattingDeclarationDto withEmptyEntry = declarationOf(pades(SignatureLevel.SIGNED));
        withEmptyEntry.getFamilies().add(null);

        assertEquals(List.of("families[1].<list element>: must not be null"), violations(withEmptyEntry));
    }

    @Test
    void anEmptyLevelEntryIsInvalid() {
        SignatureFamilyDeclarationDto withEmptyLevel = pades(SignatureLevel.SIGNED);
        withEmptyLevel.getLevels().add(null);

        assertEquals(List.of("families[0].levels[1].<list element>: must not be null"),
                violations(declarationOf(withEmptyLevel)));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void aFamilyWithoutALabelIsInvalid(String missingLabel) {
        SignatureFamilyDeclarationDto unlabelled = mrtd();
        unlabelled.setLabel(missingLabel);

        assertEquals(List.of("families[0].label: must not be blank"), violations(declarationOf(unlabelled)));
    }

    @Test
    void aLevelWithoutANameIsValid() {
        SignatureFamilyDeclarationDto unnamedLevel = mrtd();
        unnamedLevel.getLevels().getFirst().setName(null);

        assertEquals(List.of(), violations(declarationOf(unnamedLevel)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\u2003"})
    void aBlankLevelNameIsInvalid(String blankName) {
        SignatureFamilyDeclarationDto blankLevel = mrtd();
        blankLevel.getLevels().getFirst().setName(blankName);

        assertEquals(List.of("families[0].levels[0].name: must not be blank when present"),
                violations(declarationOf(blankLevel)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void aFamilyWithoutATransferModeIsInvalid(Set<DocumentTransferMode> noTransferModes) {
        SignatureFamilyDeclarationDto untransferable = pades(SignatureLevel.SIGNED);
        untransferable.setTransferModes(noTransferModes);

        assertEquals(List.of("families[0].transferModes: must not be empty"),
                violations(declarationOf(untransferable)));
    }

    @Test
    void anEmptyTransferModeEntryIsInvalid() {
        SignatureFamilyDeclarationDto family = pades(SignatureLevel.SIGNED);
        family.setTransferModes(new HashSet<>(Arrays.asList(DocumentTransferMode.INLINE, null)));

        assertEquals(List.of("families[0].transferModes[].<iterable element>: must not be null"),
                violations(declarationOf(family)));
    }

    @Test
    void anEmptySignatureAlgorithmEntryIsInvalid() {
        SignatureFamilyDeclarationDto family = pades(SignatureLevel.SIGNED);
        family.setSignatureAlgorithms(new HashSet<>(Arrays.asList(SignatureAlgorithm.SHA256_WITH_RSA, null)));

        assertEquals(List.of("families[0].signatureAlgorithms[].<iterable element>: must not be null"),
                violations(declarationOf(family)));
    }

    @Test
    void anEmptySetOfSignatureAlgorithmsIsInvalid() {
        SignatureFamilyDeclarationDto unsignable = pades(SignatureLevel.SIGNED);
        unsignable.setSignatureAlgorithms(Set.of());

        assertEquals(List.of("families[0].signatureAlgorithms: must not be empty when present"),
                violations(declarationOf(unsignable)));
    }

    @Test
    void anEmptyTimestampSignatureAlgorithmEntryIsInvalid() {
        SignatureFamilyDeclarationDto family = pades(SignatureLevel.TIMESTAMPED);
        family.setTimestampSignatureAlgorithms(new HashSet<>(Arrays.asList(SignatureAlgorithm.SHA256_WITH_RSA, null)));

        assertEquals(List.of("families[0].timestampSignatureAlgorithms[].<iterable element>: must not be null"),
                violations(declarationOf(family)));
    }

    @Test
    void anEmptySetOfTimestampSignatureAlgorithmsIsInvalid() {
        SignatureFamilyDeclarationDto family = pades(SignatureLevel.TIMESTAMPED);
        family.setTimestampSignatureAlgorithms(Set.of());

        assertEquals(List.of("families[0].timestampSignatureAlgorithms: must not be empty when present"),
                violations(declarationOf(family)));
    }

    @Test
    void anEmptyTimestampImprintDigestAlgorithmEntryIsInvalid() {
        SignatureFamilyDeclarationDto family = pades(SignatureLevel.TIMESTAMPED);
        family.setTimestampImprintDigestAlgorithms(new HashSet<>(Arrays.asList(DigestAlgorithm.SHA_512, null)));

        assertEquals(List.of("families[0].timestampImprintDigestAlgorithms[].<iterable element>: must not be null"),
                violations(declarationOf(family)));
    }

    @Test
    void anEmptySetOfTimestampImprintDigestAlgorithmsIsInvalid() {
        SignatureFamilyDeclarationDto family = pades(SignatureLevel.TIMESTAMPED);
        family.setTimestampImprintDigestAlgorithms(Set.of());

        assertEquals(List.of("families[0].timestampImprintDigestAlgorithms: must not be empty when present"),
                violations(declarationOf(family)));
    }

    @Test
    void aSignedOnlyFamilyDeclaringTimestampTokenSetsIsValid() {
        SignatureFamilyDeclarationDto family = mrtd();
        family.setTimestampSignatureAlgorithms(Set.of(SignatureAlgorithm.SHA256_WITH_RSA));
        family.setTimestampImprintDigestAlgorithms(Set.of(DigestAlgorithm.SHA_512));

        assertEquals(List.of(), violations(declarationOf(family)));
    }

    @Test
    void aRepeatedLevelIsInvalid() {
        SignatureFamilyDeclarationDto signedTwice = pades(SignatureLevel.SIGNED);
        signedTwice.getLevels().add(new SignatureLevelDeclarationDto(SignatureLevel.SIGNED, "PAdES-B-B"));

        assertEquals(List
                .of("families[0].levels: must run up from SIGNED without a gap, but SIGNED comes where "
                        + "TIMESTAMPED belongs"),
                violations(declarationOf(signedTwice)));
    }

    @Test
    void levelsStartingAboveSignedAreInvalid() {
        SignatureFamilyDeclarationDto fromTimestamped = pades(SignatureLevel.TIMESTAMPED);
        fromTimestamped.getLevels().removeFirst();

        assertEquals(List
                .of("families[0].levels: must run up from SIGNED without a gap, but TIMESTAMPED comes where "
                        + "SIGNED belongs"),
                violations(declarationOf(fromTimestamped)));
    }

    @Test
    void moreLevelsThanTheLadderHasAreInvalid() {
        SignatureFamilyDeclarationDto overlong = pades(SignatureLevel.TIMESTAMPED);
        overlong.getLevels().add(new SignatureLevelDeclarationDto(SignatureLevel.TIMESTAMPED, "PAdES-B-T"));

        assertEquals(List.of("families[0].levels: must run up from SIGNED without a gap, but it declares 3 levels"),
                violations(declarationOf(overlong)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void aFamilyWithoutLevelsIsInvalid(List<SignatureLevelDeclarationDto> noLevels) {
        SignatureFamilyDeclarationDto levelless = pades(SignatureLevel.SIGNED);
        levelless.setLevels(noLevels);

        assertEquals(List.of("families[0].levels: must not be empty"), violations(declarationOf(levelless)));
    }

    private static List<String> violations(SignatureFormattingDeclarationDto declaration) {
        return VALIDATOR
                .validate(declaration)
                .stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .sorted()
                .toList();
    }

    private static SignatureFormattingDeclarationDto declarationOf(SignatureFamilyDeclarationDto... families) {
        return new SignatureFormattingDeclarationDto(new ArrayList<>(List.of(families)));
    }

    private static SignatureFamilyDeclarationDto pades(SignatureLevel highest) {
        SignatureFamilyDeclarationDto family = familyUpTo(highest);
        family.setCode("pades");
        family.setLabel("PAdES");
        family.getLevels().forEach(level -> level.setName("PAdES " + level.getLevel().name()));
        return family;
    }

    private static SignatureFamilyDeclarationDto mrtd() {
        SignatureFamilyDeclarationDto family = familyUpTo(SignatureLevel.SIGNED);
        family.setCode("mrtd");
        family.setLabel("Machine-readable travel document");
        family.getLevels().getFirst().setName("ICAO 9303");
        return family;
    }

    private static SignatureFamilyDeclarationDto familyUpTo(SignatureLevel highest) {
        List<SignatureLevelDeclarationDto> levels = Arrays
                .stream(SignatureLevel.values())
                .filter(level -> level.compareTo(highest) <= 0)
                .map(level -> new SignatureLevelDeclarationDto(level, null))
                .collect(Collectors.toCollection(ArrayList::new));
        SignatureFamilyDeclarationDto family = new SignatureFamilyDeclarationDto();
        family.setLevels(levels);
        family.setTransferModes(new HashSet<>(Set.of(DocumentTransferMode.INLINE)));
        return family;
    }
}
