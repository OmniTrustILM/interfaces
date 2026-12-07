package com.otilm.api.model.client.trustedcertificate.v2;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.model.client.trustedcertificate.TrustedCertificateApplyState;
import com.otilm.api.model.client.trustedcertificate.TrustedCertificatePlatformSource;
import com.otilm.api.model.client.trustedcertificate.TrustedCertificatePurpose;
import com.otilm.api.model.core.certificate.CertificateDetail;
import com.otilm.api.model.core.certificate.CertificateTrustDto;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrustedCertificateDtoTest {

    @Test
    void platformCheckTimestampsKeepTheirInstant() throws Exception {
        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        Instant expected = Instant.parse("2026-11-23T09:15:30Z");
        TrustedCertificateDto dto = mapper
                .readValue("{\"platformStateCheckedAt\":\"2026-11-23T10:15:30+01:00\"}", TrustedCertificateDto.class);
        TrustedCertificateSyncDto sync = mapper
                .readValue("{\"lastSuccessfulCheckAt\":\"2026-11-23T10:15:30+01:00\"}",
                        TrustedCertificateSyncDto.class);
        assertEquals(expected, dto.getPlatformStateCheckedAt().toInstant());
        assertEquals(expected, sync.getLastSuccessfulCheckAt().toInstant());
    }

    @Test
    void validityDatesKeepTheirInstant() throws Exception {
        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        TrustedCertificateDto dto = mapper
                .readValue("{\"notBefore\":\"2026-01-01T10:00:00+01:00\",\"notAfter\":\"2027-01-01T10:00:00+01:00\"}",
                        TrustedCertificateDto.class);
        assertEquals(Instant.parse("2026-01-01T09:00:00Z"), dto.getNotBefore().toInstant());
        assertEquals(Instant.parse("2027-01-01T09:00:00Z"), dto.getNotAfter().toInstant());
    }

    @Test
    void bundleValidityDatesKeepTheirInstant() throws Exception {
        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        PlatformBundleCertificateDto dto = mapper
                .readValue("{\"notBefore\":\"2026-01-01T10:00:00+01:00\",\"notAfter\":\"2027-01-01T10:00:00+01:00\"}",
                        PlatformBundleCertificateDto.class);
        assertEquals(Instant.parse("2026-01-01T09:00:00Z"), dto.getNotBefore().toInstant());
        assertEquals(Instant.parse("2027-01-01T09:00:00Z"), dto.getNotAfter().toInstant());
    }

    @Test
    void bundleCertificateKeepsItsInventoryCertificateAndPurposes() throws Exception {
        // given
        String inventoryCertificateUuid = "c1";
        String json = """
                {"fingerprint":"ab12","certificateUuid":"%s","purposes":["validation","platform"]}"""
                .formatted(inventoryCertificateUuid);

        // when
        PlatformBundleCertificateDto dto = new ObjectMapper()
                .findAndRegisterModules()
                .readValue(json, PlatformBundleCertificateDto.class);

        // then
        assertEquals(inventoryCertificateUuid, dto.getCertificateUuid());
        assertEquals(EnumSet.of(TrustedCertificatePurpose.VALIDATION, TrustedCertificatePurpose.PLATFORM),
                dto.getPurposes());
    }

    @Test
    void bundleCertificateSchemaPublishesTheInventoryCertificateAsOptionalAndPurposesAsRequired() {
        // when
        var schemas = ModelConverters.getInstance().readAll(PlatformBundleCertificateDto.class);

        // then
        var schema = schemas.get("PlatformBundleCertificateDto");
        assertTrue(schema.getProperties().keySet().containsAll(Set.of("certificateUuid", "purposes")),
                schema.getProperties().keySet().toString());
        assertFalse(schema.getRequired().contains("certificateUuid"), schema.getRequired().toString());
        assertTrue(schema.getRequired().contains("purposes"), schema.getRequired().toString());
    }

    @Test
    void itemIsPublishedUnderItsOwnSchemaName() {
        assertEquals("TrustedCertificateDtoV2", TrustedCertificateDto.class.getAnnotation(Schema.class).name());
    }

    @Test
    void listItemSchemaHasNoCertificateContent() {
        // when
        var schemas = ModelConverters.getInstance().readAll(TrustedCertificateListDto.class);

        // then
        var properties = schemas.get("TrustedCertificateListDto").getProperties();
        assertTrue(properties.containsKey("thumbprint"), properties.keySet().toString());
        assertFalse(properties.containsKey("certificateContent"), properties.keySet().toString());
    }

    @Test
    void detailSchemaKeepsTheListFieldsAndAddsTheCertificateContent() {
        // given
        var listSchemas = ModelConverters.getInstance().readAll(TrustedCertificateListDto.class);
        Set<String> listFields = listSchemas.get("TrustedCertificateListDto").getProperties().keySet();

        // when
        var detailSchemas = ModelConverters.getInstance().readAll(TrustedCertificateDto.class);

        // then
        var detail = detailSchemas.get("TrustedCertificateDtoV2");
        assertTrue(detail.getProperties().keySet().containsAll(listFields), detail.getProperties().keySet().toString());
        assertTrue(detail.getProperties().containsKey("certificateContent"));
        assertTrue(detail.getRequired().contains("certificateContent"));
    }

    @Test
    void readsAnItemFromACoreThatSendsNoPlatformState() throws Exception {
        TrustedCertificateDto dto = new ObjectMapper()
                .findAndRegisterModules()
                .readValue(
                        "{\"uuid\":\"u1\",\"certificateUuid\":\"c1\",\"purposes\":[\"validation\"],\"expiring\":false}",
                        TrustedCertificateDto.class);
        assertNull(dto.getPlatformState());
        assertNull(dto.getPlatformStateCheckedAt());
        assertEquals(Set.of(TrustedCertificatePurpose.VALIDATION), dto.getPurposes());
    }

    @Test
    void purposesAndPlatformStateDescribeAPendingPlatformRemoval() throws Exception {
        assertTrue(TrustedCertificateListDto.class
                .getDeclaredField("purposes")
                .getAnnotation(Schema.class)
                .description()
                .contains("empty only while a platform removal is pending"));
        assertTrue(TrustedCertificateListDto.class
                .getDeclaredField("platformState")
                .getAnnotation(Schema.class)
                .description()
                .contains("a pending platform removal"));
    }

    @Test
    void archivedMarkIsAlwaysSent() throws Exception {
        String json = new ObjectMapper().findAndRegisterModules().writeValueAsString(new TrustedCertificateDto());
        assertTrue(json.contains("\"archived\":false"));
        assertEquals(Schema.RequiredMode.REQUIRED,
                TrustedCertificateListDto.class
                        .getDeclaredField("archived")
                        .getAnnotation(Schema.class)
                        .requiredMode());
    }

    @Test
    void dtoWithoutPlatformStateRoundTrips() throws Exception {
        TrustedCertificateDto dto = new TrustedCertificateDto();
        dto.setUuid("u1");
        dto.setCertificateUuid("c1");
        dto.setPurposes(EnumSet.of(TrustedCertificatePurpose.VALIDATION));
        String json = new ObjectMapper().findAndRegisterModules().writeValueAsString(dto);
        assertTrue(json.contains("\"purposes\":[\"validation\"]"));
        assertFalse(json.contains("platformState\":\""));
        TrustedCertificateDto back = new ObjectMapper()
                .findAndRegisterModules()
                .readValue(json, TrustedCertificateDto.class);
        assertNull(back.getPlatformState());
    }

    @Test
    void bulkResultSerializesItemReferenceAndSuccess() throws Exception {
        TrustedCertificateBulkItemDto item = new TrustedCertificateBulkItemDto();
        item.setReference("c1");
        item.setSuccess(false);
        item.setMessage("Certificate is already trusted");
        TrustedCertificateBulkResultDto result = new TrustedCertificateBulkResultDto();
        result.setItems(List.of(item));
        String json = new ObjectMapper().writeValueAsString(result);
        assertTrue(json.contains("\"reference\":\"c1\"") && json.contains("\"success\":false"));
    }

    @Test
    void lastApplyKeepsItsDeploymentIdStateAndInstants() throws Exception {
        // given
        String json = """
                {"initialImportDone":true,"lastApply":{"deploymentId":"dep-42","state":"failed",
                "startedAt":"2026-11-30T10:00:00+01:00","finishedAt":"2026-11-30T10:05:00+01:00"}}""";

        // when
        TrustedCertificateSyncDto sync = new ObjectMapper()
                .findAndRegisterModules()
                .readValue(json, TrustedCertificateSyncDto.class);

        // then
        TrustedCertificateLastApplyDto lastApply = sync.getLastApply();
        assertEquals("dep-42", lastApply.getDeploymentId());
        assertEquals(TrustedCertificateApplyState.FAILED, lastApply.getState());
        assertEquals(Instant.parse("2026-11-30T09:00:00Z"), lastApply.getStartedAt().toInstant());
        assertEquals(Instant.parse("2026-11-30T09:05:00Z"), lastApply.getFinishedAt().toInstant());
    }

    @Test
    void lastApplyIsOptionalAndStatesWhenItIsAbsent() throws Exception {
        // when
        Schema lastApply = TrustedCertificateSyncDto.class.getDeclaredField("lastApply").getAnnotation(Schema.class);

        // then
        assertEquals(Schema.RequiredMode.NOT_REQUIRED, lastApply.requiredMode());
        assertTrue(lastApply.description().contains("does not manage platform trust"), lastApply.description());
        assertTrue(lastApply.description().contains("does not report"), lastApply.description());
    }

    @Test
    void lastApplyAndItsStatePublishTheirOwnDescriptions() {
        // when
        var syncSchema = ModelConverters.getInstance().readAll(TrustedCertificateSyncDto.class);
        var lastApplySchema = ModelConverters.getInstance().readAll(TrustedCertificateLastApplyDto.class);

        // then
        var lastApply = (io.swagger.v3.oas.models.media.Schema<?>) syncSchema
                .get("TrustedCertificateSyncDto")
                .getProperties()
                .get("lastApply");
        var state = (io.swagger.v3.oas.models.media.Schema<?>) lastApplySchema
                .get("TrustedCertificateLastApplyDto")
                .getProperties()
                .get("state");
        assertNotNull(lastApply.getDescription(), "TrustedCertificateSyncDto.lastApply needs ALL_OF_REF");
        assertNotNull(state.getDescription(), "TrustedCertificateLastApplyDto.state needs ALL_OF_REF");
    }

    @Test
    void platformDtoSerializesSourceAndSync() throws Exception {
        TrustedCertificatePlatformDto dto = new TrustedCertificatePlatformDto();
        dto.setManaged(true);
        dto.setSource(TrustedCertificatePlatformSource.PROVISIONING);
        dto.setCertificates(List.of());
        TrustedCertificateSyncDto sync = new TrustedCertificateSyncDto();
        sync.setInitialImportDone(false);
        dto.setSync(sync);
        String json = new ObjectMapper().findAndRegisterModules().writeValueAsString(dto);
        assertTrue(json.contains("\"source\":\"provisioning\"") && json.contains("\"initialImportDone\":false"));
    }

    @ParameterizedTest(name = "{0}.{1}")
    @MethodSource("describedReferences")
    void describedReferencePublishesItsDescription(Class<?> type, String field) {
        // when
        io.swagger.v3.oas.models.media.Schema<?> property = ModelConverters
                .getInstance()
                .readAll(type)
                .values()
                .stream()
                .map(io.swagger.v3.oas.models.media.Schema::getProperties)
                .filter(properties -> properties != null && properties.containsKey(field))
                .map(properties -> (io.swagger.v3.oas.models.media.Schema<?>) properties.get(field))
                .findFirst()
                .orElseThrow();

        // then
        assertNotNull(property.getDescription(), type.getSimpleName() + "." + field + " needs ALL_OF_REF");
    }

    static Stream<Arguments> describedReferences() {
        return Stream
                .of(Arguments.of(TrustedCertificateListDto.class, "platformState"),
                        Arguments.of(CertificateTrustDto.class, "platformState"),
                        Arguments.of(TrustedCertificatePlatformDto.class, "source"),
                        Arguments.of(TrustedCertificatePlatformDto.class, "sync"),
                        Arguments.of(CertificateDetail.class, "trust"),
                        Arguments.of(TrustedCertificateAddRequestDto.class, "certificateContent"));
    }
}
