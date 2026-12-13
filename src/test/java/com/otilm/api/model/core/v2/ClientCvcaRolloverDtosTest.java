package com.otilm.api.model.core.v2;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.testsupport.ValidatorFixture;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientCvcaRolloverDtosTest {

    @AutoClose
    private static final ValidatorFixture VALIDATORS = new ValidatorFixture();
    private static final Validator VALIDATOR = VALIDATORS.validator();

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void prepareRequestIsRead_whenItCarriesTheNextHolderReference() throws Exception {
        // given
        String body = "{\"nextHolderReference\":\"SEILMCVCA00002\"}";

        // when
        ClientCvcaRolloverPrepareRequestDto request = mapper.readValue(body, ClientCvcaRolloverPrepareRequestDto.class);

        // then
        assertEquals("SEILMCVCA00002", request.getNextHolderReference());
    }

    @Test
    void prepareRequestIsInvalid_whenTheNextHolderReferenceIsBlank() {
        // given
        ClientCvcaRolloverPrepareRequestDto request = new ClientCvcaRolloverPrepareRequestDto();
        request.setNextHolderReference(" ");

        // when
        Set<ConstraintViolation<ClientCvcaRolloverPrepareRequestDto>> violations = VALIDATOR.validate(request);

        // then
        assertEquals(1, violations.size());
    }

    @Test
    void prepareResponseNamesBothCertificates_whenItIsSerialized() throws Exception {
        // given
        ClientCvcaRolloverPrepareResponseDto response = new ClientCvcaRolloverPrepareResponseDto();
        response.setNewCvcaCertificateUuid("11111111-1111-1111-1111-111111111111");
        response.setLinkCertificateUuid("22222222-2222-2222-2222-222222222222");

        // when
        JsonNode json = mapper.readTree(mapper.writeValueAsString(response));

        // then
        assertEquals("11111111-1111-1111-1111-111111111111", json.get("newCvcaCertificateUuid").asText());
        assertEquals("22222222-2222-2222-2222-222222222222", json.get("linkCertificateUuid").asText());
    }
}
