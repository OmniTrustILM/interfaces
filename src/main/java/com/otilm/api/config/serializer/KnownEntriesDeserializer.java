package com.otilm.api.config.serializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.BeanUtils;

/**
 * Reads a list of entries, dropping with a warning each entry whose {@link AdvertisedCode} field holds a code this
 * version does not know. An entry that is broken in any other way still fails the read.
 */
public class KnownEntriesDeserializer extends JsonDeserializer<List<Object>> implements ContextualDeserializer {

    private final JavaType listType;
    private final String codeProperty;
    private final AdvertisedCodes codes;

    public KnownEntriesDeserializer() {
        this(null, null, null);
    }

    private KnownEntriesDeserializer(JavaType listType, String codeProperty, AdvertisedCodes codes) {
        this.listType = listType;
        this.codeProperty = codeProperty;
        this.codes = codes;
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext context, BeanProperty property) {
        JavaType contextualType = context.getContextualType();
        Field codeField = AdvertisedCodes.codeFieldOf(contextualType.getContentType().getRawClass());
        return new KnownEntriesDeserializer(contextualType, codeField.getName(),
                AdvertisedCodes.of(codeField.getType()));
    }

    @Override
    public List<Object> deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (parser.currentToken() != JsonToken.START_ARRAY) {
            return context.reportInputMismatch(this, "must be an array of objects");
        }
        List<Object> known = newList();
        List<String> skipped = new ArrayList<>();
        while (parser.nextToken() != JsonToken.END_ARRAY) {
            JsonNode entry = context.readTree(parser);
            if (!entry.isObject()) {
                return context.reportInputMismatch(this, "must be an array of objects");
            }
            JsonNode code = entry.path(codeProperty);
            if (code.isTextual() && codes.find(code.textValue()) == null) {
                skipped.add(code.textValue());
            } else {
                known.add(context.readTreeAsValue(entry, listType.getContentType()));
            }
        }
        codes.warnSkipped(skipped);
        return known;
    }

    @SuppressWarnings("unchecked")
    private List<Object> newList() {
        Class<?> rawClass = listType.getRawClass();
        return rawClass.isInterface() ? new ArrayList<>() : (List<Object>) BeanUtils.instantiateClass(rawClass);
    }
}
