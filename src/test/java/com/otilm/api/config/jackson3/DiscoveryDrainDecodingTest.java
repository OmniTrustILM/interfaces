package com.otilm.api.config.jackson3;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.model.connector.discovery.v2.DiscoveredItemDto;
import com.otilm.api.model.connector.discovery.v2.DiscoveryResultsResponseDto;
import com.otilm.api.model.core.auth.Resource;
import com.otilm.api.testsupport.ValidatorFixture;
import java.util.List;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscoveryDrainDecodingTest {

    @AutoClose
    private static final ValidatorFixture VALIDATORS = new ValidatorFixture();

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void nullItemBecomesAnInvalidPlaceholderButAnAbsentListRemainsAbsent(boolean jackson3) throws Exception {
        String json = """
                {"items":[null,{"sequence":2,"uniqueRef":"next","payload":{"resource":"certificates","certificateData":"YQ=="}}]}
                """;
        List<DiscoveredItemDto> items = decodePage(json, jackson3).getItems();
        assertNull(items.getFirst().getSequence());
        assertNull(items.getFirst().getUniqueRef());
        assertTrue(VALIDATORS
                .validator()
                .validate(items.getFirst())
                .stream()
                .anyMatch(v -> v.getMessage().equals("item could not be read")));
        assertEquals(Resource.CERTIFICATE, items.getLast().getResource());
        assertNull(decodePage("{}", jackson3).getItems());
        assertNull(decodePage("{\"items\":null}", jackson3).getItems());
    }

    private static DiscoveryResultsResponseDto decodePage(String json, boolean jackson3) throws Exception {
        if (jackson3) {
            return Jackson3Mvc.MAPPER.readValue(json, DiscoveryResultsResponseDto.class);
        }
        ObjectMapper mapper = new ObjectMapper();
        return mapper.convertValue(mapper.readTree(json), DiscoveryResultsResponseDto.class);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void recoversEachReadableIdentifierIndependently(boolean jackson3) throws Exception {
        String json = """
                {"items":[
                  {"sequence":9223372036854775808,"uniqueRef":"known","payload":{"resource":"future"}},
                  {"sequence":9,"uniqueRef":{},"payload":{"resource":"future"}}
                ]}
                """;
        List<DiscoveredItemDto> items = decodePage(json, jackson3).getItems();
        assertNull(items.getFirst().getSequence());
        assertEquals("known", items.getFirst().getUniqueRef());
        assertEquals(9L, items.getLast().getSequence());
        assertNull(items.getLast().getUniqueRef());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void unreadableItemsKeepTheirPositionBetweenValidCertificates(boolean jackson3) throws Exception {
        String json = """
                {"highestSequence":5,"more":false,"items":[
                  {"sequence":1,"uniqueRef":"legacy","payload":{"resource":"certificates","certificateData":"YQ=="}},
                  {"sequence":2,"uniqueRef":"future-cert","payload":{"resource":"certificates","certificateType":"future"}},
                  {"sequence":3,"uniqueRef":"future-key","payload":{"resource":"keys","algorithm":"future"}},
                  {"sequence":4,"uniqueRef":"future-resource","payload":{"resource":"future"}},
                  {"sequence":5,"uniqueRef":"cvc","payload":{"resource":"certificates","certificateType":"CVC","certificateData":"Yg=="}}
                ]}
                """;
        ObjectMapper mapper = new ObjectMapper();
        DiscoveryResultsResponseDto page = decodePage(json, jackson3);
        List<DiscoveredItemDto> items = page.getItems();
        assertEquals(List.of("legacy", "future-cert", "future-key", "future-resource", "cvc"),
                items.stream().map(DiscoveredItemDto::getUniqueRef).toList());
        assertEquals(List.of(1L, 2L, 3L, 4L, 5L), items.stream().map(DiscoveredItemDto::getSequence).toList());

        for (DiscoveredItemDto item : items.subList(1, 4)) {
            assertNull(item.getPayload());
            assertTrue(VALIDATORS
                    .validator()
                    .validate(item)
                    .stream()
                    .anyMatch(v -> v.getMessage().equals("item could not be read")));
            String encoded = jackson3 ? Jackson3Mvc.MAPPER.writeValueAsString(item) : mapper.writeValueAsString(item);
            assertEquals(mapper.readTree("""
                    {"sequence":%d,"uniqueRef":"%s"}
                    """.formatted(item.getSequence(), item.getUniqueRef())), mapper.readTree(encoded));
        }
        assertEquals(Resource.CERTIFICATE, items.getFirst().getResource());
        assertTrue(VALIDATORS.validator().validate(items.getFirst()).isEmpty());
        assertFalse(mapper.valueToTree(items.getFirst().getPayload()).has("certificateType"));
        assertTrue(VALIDATORS.validator().validate(items.getLast()).isEmpty());
        assertEquals("CVC", mapper.valueToTree(items.getLast().getPayload()).get("certificateType").asText());
    }
}
