package com.otilm.api.config.openapi;

import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverter;
import io.swagger.v3.core.converter.ModelConverterContext;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.media.Schema;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes the reference description of each value into the schema of an {@link IPlatformEnum} that describes any of its
 * values, so API reference renderers show the description beside the value. swagger-core loads this converter from
 * {@code META-INF/services}.
 */
public class EnumValueDescriptionsConverter implements ModelConverter {

    public static final String ENUM_DESCRIPTIONS_EXTENSION = "x-enumDescriptions";

    private static final String LOCAL_COMPONENT_REF_PREFIX = "#/components/schemas/";

    @Override
    public Schema resolve(AnnotatedType type, ModelConverterContext context, Iterator<ModelConverter> chain) {
        if (!chain.hasNext()) {
            return null;
        }
        Schema<?> schema = chain.next().resolve(type, context, chain);
        Class<?> rawType = Json.mapper().constructType(type.getType()).getRawClass();
        if (schema != null && isPlatformEnum(rawType)) {
            Schema<?> enumSchema = enumDefinition(schema, context);
            if (enumSchema != null && enumSchema.getEnum() != null) {
                describeValues(enumSchema, rawType);
            }
        }
        return schema;
    }

    private static boolean isPlatformEnum(Class<?> type) {
        return type.isEnum() && IPlatformEnum.class.isAssignableFrom(type);
    }

    /**
     * Returns the schema that lists the enum's values: the local component a {@code $ref} points to, or the schema
     * itself. A {@code $ref} into another document, such as an {@code @Schema(ref)} target, returns null.
     */
    private static Schema<?> enumDefinition(Schema<?> schema, ModelConverterContext context) {
        String ref = schema.get$ref();
        if (ref == null) {
            return schema;
        }
        return ref.startsWith(LOCAL_COMPONENT_REF_PREFIX)
                ? context.getDefinedModels().get(ref.substring(LOCAL_COMPONENT_REF_PREFIX.length()))
                : null;
    }

    private static void describeValues(Schema<?> enumSchema, Class<?> enumType) {
        List<IPlatformEnum> listedValues = Arrays
                .stream(enumType.getEnumConstants())
                .map(IPlatformEnum.class::cast)
                .filter(value -> enumSchema.getEnum().contains(schemaValue(value)))
                .toList();
        if (listedValues.stream().anyMatch(IPlatformEnum::hasDescription)) {
            Map<String, String> descriptions = new LinkedHashMap<>();
            listedValues.forEach(value -> descriptions.put(schemaValue(value), value.getReferenceDescription()));
            enumSchema.addExtension(ENUM_DESCRIPTIONS_EXTENSION, descriptions);
        }
    }

    private static String schemaValue(IPlatformEnum value) {
        return Json.mapper().convertValue(value, String.class);
    }
}
