package com.otilm.api.config.jackson3;

import com.otilm.api.config.serializer.AdvertisedCodes;
import java.util.ArrayList;
import java.util.List;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

/** Jackson 3 twin of {@link com.otilm.api.config.serializer.KnownCodesDeserializer}. */
final class KnownCodesDeserializer extends ValueDeserializer<List<Object>> {

    private final AdvertisedCodes codes;

    KnownCodesDeserializer() {
        this(null);
    }

    private KnownCodesDeserializer(AdvertisedCodes codes) {
        this.codes = codes;
    }

    @Override
    public ValueDeserializer<?> createContextual(DeserializationContext context, BeanProperty property) {
        return new KnownCodesDeserializer(
                AdvertisedCodes.of(context.getContextualType().getContentType().getRawClass()));
    }

    @Override
    public List<Object> deserialize(JsonParser parser, DeserializationContext context) {
        if (parser.currentToken() != JsonToken.START_ARRAY) {
            return context.reportInputMismatch(this, "must be an array of codes");
        }
        List<Object> known = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        for (JsonToken token = parser.nextToken(); token != JsonToken.END_ARRAY; token = parser.nextToken()) {
            if (token == JsonToken.VALUE_STRING) {
                String code = parser.getString();
                Object constant = codes.find(code);
                if (constant == null) {
                    skipped.add(code);
                } else {
                    known.add(constant);
                }
            } else {
                parser.skipChildren();
            }
        }
        codes.warnSkipped(skipped);
        return known;
    }
}
