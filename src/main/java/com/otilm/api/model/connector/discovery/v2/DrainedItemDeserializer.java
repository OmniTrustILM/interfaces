package com.otilm.api.model.connector.discovery.v2;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;

/** Buffers one item so a mapping failure cannot consume another item's tokens. */
public class DrainedItemDeserializer extends JsonDeserializer<DiscoveredItemDto> {

    @Override
    public DiscoveredItemDto getNullValue(DeserializationContext context) {
        return DiscoveredItemDto.unreadable(null, null);
    }

    @Override
    public DiscoveredItemDto deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        JsonNode node = context.readTree(parser);
        try {
            return context.readTreeAsValue(node, DiscoveredItemDto.class);
        } catch (JsonProcessingException unreadable) {
            JsonNode sequence = node.path("sequence");
            return DiscoveredItemDto
                    .unreadable(
                            sequence.isIntegralNumber() && sequence.canConvertToLong() ? sequence.longValue() : null,
                            node.path("uniqueRef").textValue());
        }
    }
}
