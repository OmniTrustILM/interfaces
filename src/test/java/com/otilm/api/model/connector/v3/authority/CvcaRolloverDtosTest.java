package com.otilm.api.model.connector.v3.authority;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.model.common.attribute.v3.MetadataAttributeV3;
import com.otilm.api.testsupport.ValidatorFixture;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CvcaRolloverDtosTest {

    @AutoClose
    private static final ValidatorFixture VALIDATORS = new ValidatorFixture();
    private static final Validator VALIDATOR = VALIDATORS.validator();

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void prepareRequestCarriesTheCvcaAndTheNextHolderReference_whenItIsSerialized() throws Exception {
        // given
        CvcaRolloverPrepareRequestDtoV3 request = prepareRequest();

        // when
        JsonNode json = mapper.readTree(mapper.writeValueAsString(request));

        // then
        assertEquals("Y3ZjYQ==", json.get("cvcaCertificate").asText());
        assertEquals("SEILMCVCA00002", json.get("nextHolderReference").asText());
        assertTrue(json.has("authorityAttributes"));
        assertTrue(json.has("raProfileAttributes"));
    }

    @Test
    void prepareRequestHasNoFieldForAPrivateKey_whenItIsSerialized() throws Exception {
        // given
        CvcaRolloverPrepareRequestDtoV3 request = prepareRequest();

        // when
        JsonNode json = mapper.readTree(mapper.writeValueAsString(request));

        // then
        json.fieldNames().forEachRemaining(name -> assertFalse(name.toLowerCase().contains("private"), name));
    }

    @Test
    void prepareRequestIsInvalid_whenTheNextHolderReferenceIsMissing() {
        // given
        CvcaRolloverPrepareRequestDtoV3 request = prepareRequest();
        request.setNextHolderReference(" ");

        // when
        Set<ConstraintViolation<CvcaRolloverPrepareRequestDtoV3>> violations = VALIDATOR.validate(request);

        // then
        assertEquals(1, violations.size());
        assertEquals("nextHolderReference", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void prepareRequestIsInvalid_whenTheCvcaCertificateIsMissing() {
        // given
        CvcaRolloverPrepareRequestDtoV3 request = prepareRequest();
        request.setCvcaCertificate(null);

        // when
        Set<ConstraintViolation<CvcaRolloverPrepareRequestDtoV3>> violations = VALIDATOR.validate(request);

        // then
        assertEquals(1, violations.size());
        assertEquals("cvcaCertificate", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void prepareRequestIsInvalid_whenTheAuthorityAttributesAreMissing() {
        // given
        CvcaRolloverPrepareRequestDtoV3 request = prepareRequest();
        request.setAuthorityAttributes(null);

        // when
        Set<ConstraintViolation<CvcaRolloverPrepareRequestDtoV3>> violations = VALIDATOR.validate(request);

        // then
        assertEquals(1, violations.size());
    }

    @Test
    void rolloverRequestLeavesOutTheMetadata_whenThereIsNone() throws Exception {
        // given
        CvcaRolloverRequestDtoV3 request = rolloverRequest();

        // when
        JsonNode json = mapper.readTree(mapper.writeValueAsString(request));

        // then
        assertEquals("Y3ZjYQ==", json.get("cvcaCertificate").asText());
        assertFalse(json.has("meta"));
    }

    @Test
    void rolloverRequestIsInvalid_whenTheCvcaCertificateIsMissing() {
        // given
        CvcaRolloverRequestDtoV3 request = rolloverRequest();
        request.setCvcaCertificate("");

        // when
        Set<ConstraintViolation<CvcaRolloverRequestDtoV3>> violations = VALIDATOR.validate(request);

        // then
        assertEquals(1, violations.size());
        assertEquals("cvcaCertificate", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void prepareResponseRoundTripsWithBothCertificates_whenItIsRead() throws Exception {
        // given
        String body = "{\"newCvcaCertificate\":\"bmV3\",\"linkCertificate\":\"bGluaw==\"}";

        // when
        CvcaRolloverPrepareResponseDto response = mapper.readValue(body, CvcaRolloverPrepareResponseDto.class);

        // then
        assertEquals("bmV3", response.getNewCvcaCertificate());
        assertEquals("bGluaw==", response.getLinkCertificate());
        assertNull(response.getMeta());
    }

    @Test
    void prepareResponseHasNoFieldForAPrivateKey_whenItIsSerialized() throws Exception {
        // given
        CvcaRolloverPrepareResponseDto response = new CvcaRolloverPrepareResponseDto();
        response.setNewCvcaCertificate("bmV3");
        response.setLinkCertificate("bGluaw==");
        response.setMeta(List.of(new MetadataAttributeV3()));

        // when
        JsonNode json = mapper.readTree(mapper.writeValueAsString(response));

        // then
        json.fieldNames().forEachRemaining(name -> assertFalse(name.toLowerCase().contains("private"), name));
        assertTrue(json.has("meta"));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static CvcaRolloverPrepareRequestDtoV3 prepareRequest() {
        CvcaRolloverPrepareRequestDtoV3 request = new CvcaRolloverPrepareRequestDtoV3();
        request.setAuthorityAttributes(List.of());
        request.setRaProfileAttributes(List.of());
        request.setCvcaCertificate("Y3ZjYQ==");
        request.setNextHolderReference("SEILMCVCA00002");
        return request;
    }

    private static CvcaRolloverRequestDtoV3 rolloverRequest() {
        CvcaRolloverRequestDtoV3 request = new CvcaRolloverRequestDtoV3();
        request.setAuthorityAttributes(List.of());
        request.setRaProfileAttributes(List.of());
        request.setCvcaCertificate("Y3ZjYQ==");
        return request;
    }
}
