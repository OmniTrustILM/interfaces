package com.otilm.api.config.jackson3;

import com.otilm.api.model.connector.discovery.v2.DiscoveredItemDto;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

/** Jackson 3 twin of {@link com.otilm.api.model.connector.discovery.v2.DrainedItemDeserializer}. */
final class DrainedItemDeserializer extends ValueDeserializer<DiscoveredItemDto> {

    @Override
    public DiscoveredItemDto getNullValue(DeserializationContext context) {
        return DiscoveredItemDto.unreadable(null, null);
    }

    @Override
    public DiscoveredItemDto deserialize(JsonParser parser, DeserializationContext context) {
        JsonNode node = context.readTree(parser);
        try {
            return context.readTreeAsValue(node, DiscoveredItemDto.class);
        } catch (JacksonException unreadable) {
            JsonNode sequence = node.path("sequence");
            return DiscoveredItemDto
                    .unreadable(
                            sequence.isIntegralNumber() && sequence.canConvertToLong() ? sequence.longValue() : null,
                            node.path("uniqueRef").stringValue(null));
        }
    }
}
