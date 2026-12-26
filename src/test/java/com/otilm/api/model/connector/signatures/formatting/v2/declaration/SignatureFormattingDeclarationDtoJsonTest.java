package com.otilm.api.model.connector.signatures.formatting.v2.declaration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.model.client.signing.profile.workflow.SigningWorkflowType;
import com.otilm.api.model.common.enums.cryptography.DigestAlgorithm;
import com.otilm.api.model.common.enums.cryptography.SignatureAlgorithm;
import com.otilm.api.model.common.signature.DocumentTransferMode;
import com.otilm.api.model.common.signature.SignatureLevel;
import com.otilm.api.testsupport.OpenApiSchemaTestSupport;
import io.swagger.v3.oas.models.media.Schema;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A declaration as a connector writes it and Core reads it back. */
class SignatureFormattingDeclarationDtoJsonTest {

    private static final List<SignatureLevelDeclarationDto> PADES_LEVELS = List
            .of(new SignatureLevelDeclarationDto(SignatureLevel.SIGNED, "PAdES-B-B"),
                    new SignatureLevelDeclarationDto(SignatureLevel.TIMESTAMPED, "PAdES-B-T"));
    private static final Set<SignatureAlgorithm> PADES_ALGORITHMS = Set
            .of(SignatureAlgorithm.SHA256_WITH_RSA, SignatureAlgorithm.SHA256_WITH_ECDSA);
    private static final Set<SignatureAlgorithm> PADES_TIMESTAMP_ALGORITHMS = Set
            .of(SignatureAlgorithm.SHA256_WITH_RSA, SignatureAlgorithm.ED448);
    private static final Set<DigestAlgorithm> PADES_IMPRINT_DIGESTS = Set.of(DigestAlgorithm.SHA_512);

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void writesTheFamilyCodeAsAPlainString() throws Exception {
        // given
        SignatureFormattingDeclarationDto declaration = new SignatureFormattingDeclarationDto(
                List.of(padesUpToTimestamped()));

        // when
        JsonNode code = mapper.readTree(mapper.writeValueAsString(declaration)).at("/families/0/code");

        // then
        assertTrue(code.isTextual(), () -> "code must be a string on the wire, was " + code);
        assertEquals("pades", code.asText());
    }

    @Test
    void writesTheTimestampSetsUnderTheirPublishedKeys() throws Exception {
        // given
        SignatureFormattingDeclarationDto declaration = new SignatureFormattingDeclarationDto(
                List.of(padesUpToTimestamped()));

        // when
        JsonNode family = mapper.readTree(mapper.writeValueAsString(declaration)).at("/families/0");

        // then
        assertEquals(Set.of("SHA256withRSA", "Ed448"), codesAt(family, "timestampSignatureAlgorithms"));
        assertEquals(Set.of("SHA-512"), codesAt(family, "timestampImprintDigestAlgorithms"));
    }

    @Test
    void writesTheWorkflowTypeAsItsCode() throws Exception {
        // given
        SignatureFamilyDeclarationDto family = padesUpToTimestamped();
        family.setWorkflowType(SigningWorkflowType.DOCUMENT_SIGNING);

        // when
        JsonNode written = mapper.readTree(mapper.writeValueAsString(family));

        // then
        assertEquals("document_signing", written.path("workflowType").asText());
    }

    @Test
    void readsTheWorkflowTypeAConnectorStates() throws Exception {
        // given
        String family = "{\"code\": \"mrtd-sod\", \"workflowType\": \"custom_signing\"}";

        // when
        SignatureFamilyDeclarationDto read = mapper.readValue(family, SignatureFamilyDeclarationDto.class);

        // then
        assertEquals(SigningWorkflowType.CUSTOM_SIGNING, read.getWorkflowType());
    }

    @Test
    void publishesAnOptionalWorkflowTypeOfTheSharedEnum() {
        // when
        Schema<?> family = OpenApiSchemaTestSupport
                .openApi31Schemas(SignatureFamilyDeclarationDto.class)
                .get("SignatureFamilyDeclaration");

        // then
        Schema<?> workflowType = (Schema<?>) family.getProperties().get("workflowType");
        assertEquals("#/components/schemas/SigningWorkflowType", workflowType.get$ref());
        assertNull(workflowType.getEnum(),
                "an enum beside the reference makes client generators split the shared type");
        assertFalse(family.getRequired().contains("workflowType"));
    }

    @Test
    void leavesAnUnstatedWorkflowTypeOut() throws Exception {
        // given
        SignatureFamilyDeclarationDto family = padesUpToTimestamped();
        family.setWorkflowType(null);

        // when
        JsonNode written = mapper.readTree(mapper.writeValueAsString(family));

        // then
        assertFalse(written.has("workflowType"), () -> "unexpected key in " + written);
    }

    @Test
    void leavesUnsetTimestampSetsOut() throws Exception {
        // given
        SignatureFamilyDeclarationDto unrestricted = padesUpToTimestamped();
        unrestricted.setTimestampSignatureAlgorithms(null);
        unrestricted.setTimestampImprintDigestAlgorithms(null);

        // when
        JsonNode family = mapper
                .readTree(mapper.writeValueAsString(new SignatureFormattingDeclarationDto(List.of(unrestricted))))
                .at("/families/0");

        // then
        assertFalse(family.has("timestampSignatureAlgorithms"), () -> "unexpected key in " + family);
        assertFalse(family.has("timestampImprintDigestAlgorithms"), () -> "unexpected key in " + family);
    }

    @Test
    void leavesAnUnnamedLevelsNameOut() throws Exception {
        // given
        SignatureFamilyDeclarationDto unnamed = padesUpToTimestamped();
        unnamed.setLevels(List.of(new SignatureLevelDeclarationDto(SignatureLevel.SIGNED, null)));

        // when
        JsonNode level = mapper
                .readTree(mapper.writeValueAsString(new SignatureFormattingDeclarationDto(List.of(unnamed))))
                .at("/families/0/levels/0");

        // then
        assertEquals("signed", level.path("level").asText(), () -> "the unnamed level is missing from " + level);
        assertFalse(level.has("name"), () -> "unexpected key in " + level);
    }

    @Test
    void readsADeclarationCarryingPropertiesAddedLater() throws Exception {
        // given
        String fromALaterContract = """
                {"families": [{"code": "pades", "label": "PAdES", "transferModes": ["inline"],
                  "levels": [{"level": "signed", "name": "PAdES-B-B", "laterLevelFact": 1}],
                  "laterFamilyFact": true}],
                 "laterConnectorFact": "x"}""";

        // when
        SignatureFormattingDeclarationDto read = mapper
                .readValue(fromALaterContract, SignatureFormattingDeclarationDto.class);

        // then
        assertEquals("pades", read.getFamilies().getFirst().getCode());
        assertEquals(List.of("SIGNED PAdES-B-B"), levelsOf(read.getFamilies().getFirst()));
    }

    @Test
    void readsBackEveryFieldItWrote() throws Exception {
        // given
        SignatureFormattingDeclarationDto written = new SignatureFormattingDeclarationDto(
                List.of(padesUpToTimestamped()));

        // when
        SignatureFormattingDeclarationDto read = mapper
                .readValue(mapper.writeValueAsString(written), SignatureFormattingDeclarationDto.class);

        // then
        SignatureFamilyDeclarationDto family = read.getFamilies().getFirst();
        assertEquals(1, read.getFamilies().size());
        assertEquals("pades", family.getCode());
        assertEquals("PAdES", family.getLabel());
        assertEquals("PDF Advanced Electronic Signatures, ETSI EN 319 142", family.getDescription());
        assertEquals(List.of("SIGNED PAdES-B-B", "TIMESTAMPED PAdES-B-T"), levelsOf(family));
        assertEquals(Set.of(DocumentTransferMode.INLINE), family.getTransferModes());
        assertEquals(PADES_ALGORITHMS, family.getSignatureAlgorithms());
        assertEquals(PADES_TIMESTAMP_ALGORITHMS, family.getTimestampSignatureAlgorithms());
        assertEquals(PADES_IMPRINT_DIGESTS, family.getTimestampImprintDigestAlgorithms());
    }

    private static SignatureFamilyDeclarationDto padesUpToTimestamped() {
        return SignatureFamilyDeclarationDto
                .builder()
                .code("pades")
                .label("PAdES")
                .description("PDF Advanced Electronic Signatures, ETSI EN 319 142")
                .levels(PADES_LEVELS)
                .transferModes(Set.of(DocumentTransferMode.INLINE))
                .signatureAlgorithms(PADES_ALGORITHMS)
                .timestampSignatureAlgorithms(PADES_TIMESTAMP_ALGORITHMS)
                .timestampImprintDigestAlgorithms(PADES_IMPRINT_DIGESTS)
                .build();
    }

    private static Set<String> codesAt(JsonNode family, String key) {
        Set<String> codes = new HashSet<>();
        family.get(key).forEach(code -> codes.add(code.asText()));
        return codes;
    }

    private static List<String> levelsOf(SignatureFamilyDeclarationDto family) {
        return family.getLevels().stream().map(level -> level.getLevel() + " " + level.getName()).toList();
    }
}
