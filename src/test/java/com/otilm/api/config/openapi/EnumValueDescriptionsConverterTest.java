package com.otilm.api.config.openapi;

import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.model.client.connector.v2.ConnectorInterfaceInfo;
import com.otilm.api.model.client.connector.v2.FeatureFlag;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverterContextImpl;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.core.converter.ResolvedSchema;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.models.media.Schema;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AssignableTypeFilter;

import static com.otilm.api.testsupport.OpenApiSchemaTestSupport.openApi31Schemas;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnumValueDescriptionsConverterTest {

    enum Planet implements IPlatformEnum {
        MERCURY("mercury", "Mercury", "Closest to the Sun."),
        VENUS("venus", "Venus", null);

        private final String code;
        private final String label;
        private final String description;

        Planet(String code, String label, String description) {
            this.code = code;
            this.label = label;
            this.description = description;
        }

        @Override
        @JsonValue
        public String getCode() {
            return code;
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public String getDescription() {
            return description;
        }
    }

    enum Moon implements IPlatformEnum {
        PHOBOS("phobos", "Phobos"),
        DEIMOS("deimos", "Deimos");

        private final String code;
        private final String label;

        Moon(String code, String label) {
            this.code = code;
            this.label = label;
        }

        @Override
        @JsonValue
        public String getCode() {
            return code;
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public String getDescription() {
            return null;
        }
    }

    enum Comet implements IPlatformEnum {
        HALLEY("halley", "Halley", "Returns every 76 years."),
        @Hidden
        ENCKE("encke", "Encke", "Returns every 3.3 years.");

        private final String code;
        private final String label;
        private final String description;

        Comet(String code, String label, String description) {
            this.code = code;
            this.label = label;
            this.description = description;
        }

        @Override
        @JsonValue
        public String getCode() {
            return code;
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public String getDescription() {
            return description;
        }
    }

    @io.swagger.v3.oas.annotations.media.Schema(enumAsRef = true)
    enum Star implements IPlatformEnum {
        SIRIUS("sirius", "Sirius", "Brightest star in the night sky.");

        private final String code;
        private final String label;
        private final String description;

        Star(String code, String label, String description) {
            this.code = code;
            this.label = label;
            this.description = description;
        }

        @Override
        @JsonValue
        public String getCode() {
            return code;
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public String getDescription() {
            return description;
        }
    }

    static class ExternalStarReference {
        @io.swagger.v3.oas.annotations.media.Schema(ref = "https://example.com/schemas/Star")
        public FeatureFlag feature;
    }

    @Test
    void referencedEnumComponentDescribesEachValueByItsCode() {
        // given
        Schema<?> featureFlag = openApi31Schemas(ConnectorInterfaceInfo.class).get("FeatureFlag");

        // when
        Map<String, String> descriptions = enumDescriptions(featureFlag);

        // then
        assertEquals(featureFlag.getEnum(), List.copyOf(descriptions.keySet()));
        assertEquals("**Secret Rotation** (enforced; `secret` interface). Supports triggering rotation of secrets",
                descriptions.get("secretRotation"));
    }

    @Test
    void connectorInterfaceComponentNamesEachInterfaceCategory() {
        // given
        Schema<?> connectorInterface = openApi31Schemas(ConnectorInterfaceInfo.class).get("ConnectorInterface");

        // when
        Map<String, String> descriptions = enumDescriptions(connectorInterface);

        // then
        assertEquals("**Info** (common)", descriptions.get("info"));
        assertEquals("**Authority** (functional)", descriptions.get("authority"));
    }

    @Test
    void hiddenValueIsLeftOutOfTheDescriptions() {
        // when
        Schema<?> schema = enumSchema(Comet.class);

        // then
        assertEquals(List.of("halley"), List.copyOf(enumDescriptions(schema).keySet()));
    }

    @Test
    void externalReferenceLeavesTheLocalComponentOfTheSameNameAlone() throws NoSuchFieldException {
        // given
        ModelConverterContextImpl context = new ModelConverterContextImpl(
                ModelConverters.getInstance(true).getConverters());
        context.resolve(new AnnotatedType(Star.class).resolveAsRef(true));
        Field feature = ExternalStarReference.class.getField("feature");

        // when
        context
                .resolve(new AnnotatedType(FeatureFlag.class)
                        .ctxAnnotations(feature.getAnnotations())
                        .resolveAsRef(true));

        // then
        Schema<?> star = context.getDefinedModels().get("Star");
        assertEquals(List.of("sirius"), List.copyOf(enumDescriptions(star).keySet()));
    }

    @Test
    void inlineEnumSchemaDescribesEachValueByItsCode() {
        // when
        Map<String, String> descriptions = enumDescriptions(enumSchema(Planet.class));

        // then
        assertEquals(Map.of("mercury", "**Mercury**. Closest to the Sun.", "venus", "**Venus**"), descriptions);
    }

    @Test
    void enumWithLabelsOnlyKeepsItsSchema() {
        // when
        Schema<?> schema = enumSchema(Moon.class);

        // then
        assertNull(schema.getExtensions());
    }

    @Test
    void everyDescribedPlatformEnumDescribesExactlyTheValuesItsSchemaLists() {
        // given
        List<Class<?>> describedEnums = describedPlatformEnums();

        // when
        Map<Class<?>, Schema<?>> schemas = describedEnums
                .stream()
                .collect(Collectors.toMap(Function.identity(), EnumValueDescriptionsConverterTest::enumSchema));

        // then
        assertTrue(schemas.containsKey(FeatureFlag.class), "expected the scan to find FeatureFlag");
        assertAll(schemas.entrySet().stream().map(entry -> () -> {
            Schema<?> schema = entry.getValue();
            assertEquals(schema.getEnum(), List.copyOf(enumDescriptions(schema).keySet()), entry.getKey().getName());
        }));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> enumDescriptions(Schema<?> schema) {
        Map<String, Object> extensions = schema.getExtensions() == null ? Map.of() : schema.getExtensions();
        Object descriptions = extensions.get("x-enumDescriptions");
        assertNotNull(descriptions, "expected x-enumDescriptions on the enum schema");
        return (Map<String, String>) descriptions;
    }

    private static Schema<?> enumSchema(Class<?> enumClass) {
        ResolvedSchema resolved = ModelConverters
                .getInstance(true)
                .resolveAsResolvedSchema(new AnnotatedType(enumClass));
        String ref = resolved.schema.get$ref();
        return ref == null ? resolved.schema : resolved.referencedSchemas.get(ref.substring(ref.lastIndexOf('/') + 1));
    }

    private static List<Class<?>> describedPlatformEnums() {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false) {
            @Override
            protected boolean isCandidateComponent(AnnotatedBeanDefinition beanDefinition) {
                return beanDefinition.getMetadata().isIndependent();
            }
        };
        scanner.addIncludeFilter(new AssignableTypeFilter(IPlatformEnum.class));
        List<Class<?>> describedEnums = new ArrayList<>();
        for (var candidate : scanner.findCandidateComponents("com.otilm.api")) {
            Class<?> type = loadClass(candidate.getBeanClassName());
            if (type.isEnum() && Arrays
                    .stream(type.getEnumConstants())
                    .map(IPlatformEnum.class::cast)
                    .anyMatch(IPlatformEnum::hasDescription)) {
                describedEnums.add(type);
            }
        }
        return describedEnums;
    }

    private static Class<?> loadClass(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }
}
