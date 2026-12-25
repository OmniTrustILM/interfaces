package com.otilm.api.config.jackson3;

import com.otilm.api.config.serializer.AdvertisedCodes;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.BeanUtils;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

/** Jackson 3 twin of {@link com.otilm.api.config.serializer.KnownEntriesDeserializer}. */
final class KnownEntriesDeserializer extends ValueDeserializer<List<Object>> {

    private final JavaType listType;
    private final String codeProperty;
    private final AdvertisedCodes codes;

    KnownEntriesDeserializer() {
        this(null, null, null);
    }

    private KnownEntriesDeserializer(JavaType listType, String codeProperty, AdvertisedCodes codes) {
        this.listType = listType;
        this.codeProperty = codeProperty;
        this.codes = codes;
    }

    @Override
    public ValueDeserializer<?> createContextual(DeserializationContext context, BeanProperty property) {
        JavaType contextualType = context.getContextualType();
        Field codeField = AdvertisedCodes.codeFieldOf(contextualType.getContentType().getRawClass());
        return new KnownEntriesDeserializer(contextualType, codeField.getName(),
                AdvertisedCodes.of(codeField.getType()));
    }

    @Override
    public List<Object> deserialize(JsonParser parser, DeserializationContext context) {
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
            if (code.isString() && codes.find(code.stringValue()) == null) {
                skipped.add(code.stringValue());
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
