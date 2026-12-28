package com.otilm.api.config.serializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads a list of platform enum codes, skipping with a warning the codes this version does not know, so what a newer
 * peer advertises still parses. Only for lists where a missing code means the same as one never advertised.
 */
public class KnownCodesDeserializer extends JsonDeserializer<List<Object>> implements ContextualDeserializer {

    private final AdvertisedCodes codes;

    public KnownCodesDeserializer() {
        this(null);
    }

    private KnownCodesDeserializer(AdvertisedCodes codes) {
        this.codes = codes;
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext context, BeanProperty property) {
        return new KnownCodesDeserializer(
                AdvertisedCodes.of(context.getContextualType().getContentType().getRawClass()));
    }

    @Override
    public List<Object> deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (parser.currentToken() != JsonToken.START_ARRAY) {
            return context.reportInputMismatch(this, "must be an array of codes");
        }
        List<Object> known = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        for (JsonToken token = parser.nextToken(); token != JsonToken.END_ARRAY; token = parser.nextToken()) {
            if (token == JsonToken.VALUE_STRING) {
                String code = parser.getText();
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
