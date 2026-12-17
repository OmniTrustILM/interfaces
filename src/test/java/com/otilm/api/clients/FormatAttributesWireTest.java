package com.otilm.api.clients;

import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.connector.signatures.formatting.FormatDtbsRequestDto;
import com.otilm.api.model.connector.signatures.formatting.FormatResponseRequestDto;
import com.otilm.api.model.connector.signatures.formatting.TimestampingFormatDtbsRequestDto;
import com.otilm.api.model.connector.signatures.formatting.TimestampingFormatResponseRequestDto;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A Signing Profile may hold no formatting attributes. The connector then applies its defaults. */
class FormatAttributesWireTest {

    /** Reads JSON as a connector on Spring Boot 4.1 does. */
    private static final ObjectMapper CONNECTOR_MAPPER = JsonMapper
            .builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    @Test
    void readsEmptyList_whenDtbsRequestHasNoFormatAttributes() throws Exception {
        // given
        List<RequestAttribute> noFormatAttributes = List.of();
        TimestampingFormatDtbsRequestDto request = new TimestampingFormatDtbsRequestDto();
        request.setFormatAttributes(noFormatAttributes);

        // when
        FormatDtbsRequestDto read = CONNECTOR_MAPPER
                .readValue(ApiClientCodecs.objectMapper().writeValueAsString(request), FormatDtbsRequestDto.class);

        // then
        assertEquals(noFormatAttributes, read.getFormatAttributes());
    }

    @Test
    void readsEmptyList_whenResponseRequestHasNoFormatAttributes() throws Exception {
        // given
        List<RequestAttribute> noFormatAttributes = List.of();
        TimestampingFormatResponseRequestDto request = new TimestampingFormatResponseRequestDto();
        request.setFormatAttributes(noFormatAttributes);

        // when
        FormatResponseRequestDto read = CONNECTOR_MAPPER
                .readValue(ApiClientCodecs.objectMapper().writeValueAsString(request), FormatResponseRequestDto.class);

        // then
        assertEquals(noFormatAttributes, read.getFormatAttributes());
    }
}
