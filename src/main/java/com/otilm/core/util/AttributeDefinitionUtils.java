package com.otilm.core.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.node.TextNode;
import com.fasterxml.jackson.databind.type.LogicalType;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.resource.ClasspathSchemaLoader;
import com.networknt.schema.resource.DisallowSchemaLoader;
import com.otilm.api.config.serializer.AttributeContentDeserializer;
import com.otilm.api.config.serializer.BaseAttributeDeserializer;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.client.attribute.RequestAttributeDto;
import com.otilm.api.model.client.attribute.RequestAttributeV2;
import com.otilm.api.model.client.attribute.RequestAttributeV3;
import com.otilm.api.model.client.attribute.ResponseAttribute;
import com.otilm.api.model.common.NameAndIdDto;
import com.otilm.api.model.common.NameAndUuidDto;
import com.otilm.api.model.common.attribute.common.AttributeContent;
import com.otilm.api.model.common.attribute.common.AttributeType;
import com.otilm.api.model.common.attribute.common.AttributeVersion;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import com.otilm.api.model.common.attribute.common.CustomAttribute;
import com.otilm.api.model.common.attribute.common.DataAttribute;
import com.otilm.api.model.common.attribute.common.callback.AttributeCallback;
import com.otilm.api.model.common.attribute.common.callback.AttributeCallbackMapping;
import com.otilm.api.model.common.attribute.common.callback.AttributeValueTarget;
import com.otilm.api.model.common.attribute.common.callback.RequestAttributeCallback;
import com.otilm.api.model.common.attribute.common.constraint.BaseAttributeConstraint;
import com.otilm.api.model.common.attribute.common.constraint.data.DateTimeAttributeConstraintData;
import com.otilm.api.model.common.attribute.common.constraint.data.RangeAttributeConstraintData;
import com.otilm.api.model.common.attribute.common.content.AttributeContentType;
import com.otilm.api.model.common.attribute.common.content.ZonedDateTimeDeserializer;
import com.otilm.api.model.common.attribute.common.content.data.CredentialAttributeContentData;
import com.otilm.api.model.common.attribute.common.content.data.FileAttributeContentData;
import com.otilm.api.model.common.attribute.common.content.data.ProtectionLevel;
import com.otilm.api.model.common.attribute.common.properties.CustomAttributeProperties;
import com.otilm.api.model.common.attribute.common.properties.DataAttributeProperties;
import com.otilm.api.model.common.attribute.v2.DataAttributeV2;
import com.otilm.api.model.common.attribute.v2.content.BaseAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.CredentialAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.FileAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.ObjectAttributeContentV2;
import com.otilm.api.model.common.attribute.v3.DataAttributeV3;
import com.otilm.api.model.common.attribute.v3.content.BaseAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.BooleanAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.DateAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.DateTimeAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.FileAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.FloatAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.IntegerAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.StringAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.TextAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.TimeAttributeContentV3;
import com.otilm.api.model.common.enums.cryptography.EncryptionAlgorithm;
import com.otilm.api.model.common.enums.cryptography.SignatureAlgorithm;
import com.otilm.api.model.connector.cryptography.v2.operations.EncryptionAlgorithmAttribute;
import com.otilm.api.model.connector.cryptography.v2.operations.SignatureAlgorithmAttribute;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMethod;

public class AttributeDefinitionUtils {

    // Schema loading must never reach the network: a $ref target is fetched on first use, so a constraint
    // author could otherwise make the server request a URL of their choosing.
    private static final JsonSchemaFactory JSON_SCHEMA_FACTORY = JsonSchemaFactory
            .getInstance(SpecVersion.VersionFlag.V202012,
                    builder -> builder.schemaLoaders(loaders -> loaders.add(DisallowSchemaLoader.getInstance())));

    private static final ObjectMapper ATTRIBUTES_OBJECT_MAPPER = JsonMapper
            .builder()
            .addModule(new JavaTimeModule())
            .addModule(new SimpleModule()
                    .addDeserializer(BaseAttribute.class, new BaseAttributeDeserializer())
                    .addDeserializer(AttributeContent.class, new AttributeContentDeserializer())
                    .addDeserializer(ZonedDateTime.class, new ZonedDateTimeDeserializer()))
            .findAndAddModules()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
            .build();

    /** Refuses to coerce between JSON types, such as a fraction to an integer or a text to a boolean. */
    private static final ObjectMapper COMPARISON_OBJECT_MAPPER = withoutScalarCoercions(
            ATTRIBUTES_OBJECT_MAPPER.copy());

    /** A refused value of these types is never quoted. An object can nest a secret or a file under any key. */
    private static final Set<AttributeContentType> UNQUOTED_CONTENT_TYPES = Set
            .of(AttributeContentType.SECRET, AttributeContentType.CREDENTIAL, AttributeContentType.FILE,
                    AttributeContentType.OBJECT, AttributeContentType.RESOURCE);

    /** Their content classes declare a text representation. */
    private static final Set<AttributeContentType> TEXTUAL_CONTENT_TYPES = Set
            .of(AttributeContentType.DATE, AttributeContentType.TIME, AttributeContentType.DATETIME);

    private static final Logger logger = LoggerFactory.getLogger(AttributeDefinitionUtils.class);

    private static ObjectMapper withoutScalarCoercions(ObjectMapper mapper) {
        mapper.disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT);
        mapper
                .coercionConfigFor(LogicalType.Boolean)
                .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.String, CoercionAction.Fail);
        mapper.coercionConfigFor(LogicalType.Integer).setCoercion(CoercionInputShape.String, CoercionAction.Fail);
        mapper.coercionConfigFor(LogicalType.Float).setCoercion(CoercionInputShape.String, CoercionAction.Fail);
        mapper
                .coercionConfigFor(LogicalType.Textual)
                .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.Float, CoercionAction.Fail);
        return mapper;
    }

    static <T extends BaseAttribute> T getAttributeDefinition(String name, List<T> attributes) {
        return attributes.stream().filter(x -> x.getName().equals(name)).findFirst().orElse(null);
    }

    // in int
    public static <T extends BaseAttribute> boolean containsAttributeDefinition(String name, List<T> attributes) {
        BaseAttribute definition = getAttributeDefinition(name, attributes);
        return definition != null;
    }

    // in int
    public static <T> T getRequestAttributes(String name, List<?> attributes) {
        if (attributes.isEmpty()) {
            return null;
        }
        if (attributes.get(0) instanceof RequestAttribute) {
            List<RequestAttribute> reloadedAttributes = (List<RequestAttribute>) attributes;
            return (T) reloadedAttributes.stream().filter(x -> x.getName().equals(name)).findFirst().orElse(null);
        } else if (attributes.get(0) instanceof BaseAttribute) {
            List<BaseAttribute> reloadedAttributes = (List<BaseAttribute>) attributes;
            return (T) reloadedAttributes.stream().filter(x -> x.getName().equals(name)).findFirst().orElse(null);
        } else if (attributes.get(0) instanceof ResponseAttribute) {
            List<ResponseAttribute> reloadedAttributes = (List<ResponseAttribute>) attributes;
            return (T) reloadedAttributes.stream().filter(x -> x.getName().equals(name)).findFirst().orElse(null);
        } else {
            throw new IllegalArgumentException("Invalid Object to get Attribute value");
        }

    }

    public static <T extends Object> T getAttributeContent(String name, List<?> attributes, Boolean singleItem) {
        if (attributes.size() == 0) {
            return null;
        }
        if (attributes.get(0) instanceof RequestAttribute) {
            RequestAttribute definition = getRequestAttributes(name, attributes);
            if (definition == null || definition.getContent() == null) {
                return null;
            }
            if (!singleItem) {
                return definition.getContent();
            } else {
                return ((List<T>) definition.getContent()).get(0);
            }
        } else if (attributes.get(0) instanceof BaseAttribute) {
            BaseAttribute definition = getRequestAttributes(name, attributes);
            if (definition == null || definition.getContent() == null) {
                return null;
            }
            if (!singleItem) {
                return (T) definition.getContent();
            } else {
                return ((List<T>) definition.getContent()).get(0);
            }
        } else if (attributes.get(0) instanceof ResponseAttribute) {
            ResponseAttribute definition = getRequestAttributes(name, attributes);
            if (definition == null || definition.getContent() == null) {
                return null;
            }
            if (!singleItem) {
                return definition.getContent();
            } else {
                return ((List<T>) definition.getContent()).get(0);
            }
        } else {
            throw new IllegalArgumentException("Invalid Object to get Attribute value");
        }
    }

    public static <T> List<T> getAttributeContent(String name, List<?> attributes, Class<T> clazz) {
        if (attributes == null || attributes.size() == 0) {
            return null;
        }
        if (attributes.get(0) instanceof RequestAttribute) {
            RequestAttribute definition = getRequestAttributes(name, attributes);
            if (definition == null || definition.getContent() == null) {
                return null;
            }
            return ATTRIBUTES_OBJECT_MAPPER
                    .convertValue(definition.getContent(),
                            ATTRIBUTES_OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
        } else if (attributes.get(0) instanceof BaseAttribute) {
            BaseAttribute definition = getRequestAttributes(name, attributes);
            if (definition == null || definition.getContent() == null) {
                return null;
            }
            return ATTRIBUTES_OBJECT_MAPPER
                    .convertValue(definition.getContent(),
                            ATTRIBUTES_OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
        } else if (attributes.get(0) instanceof ResponseAttribute) {
            ResponseAttribute definition = getRequestAttributes(name, attributes);
            if (definition == null || definition.getContent() == null) {
                return null;
            }
            return ATTRIBUTES_OBJECT_MAPPER
                    .convertValue(definition.getContent(),
                            ATTRIBUTES_OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
        } else {
            throw new IllegalArgumentException("Invalid Object to get Attribute value");
        }
    }

    public static NameAndIdDto getNameAndIdData(String name, List<RequestAttribute> attributes) {
        List<NameAndIdDto> data = getObjectAttributeContentData(name, attributes, NameAndIdDto.class);
        return data.isEmpty() ? null : data.get(0);
    }

    public static List<NameAndUuidDto> getNameAndUuidDataList(String name, List<RequestAttribute> attributes) {
        return getObjectAttributeContentData(name, attributes, NameAndUuidDto.class);
    }

    public static CredentialAttributeContentData getCredentialContent(String name, List<RequestAttribute> attributes) {
        List<CredentialAttributeContentV2> content = AttributeDefinitionUtils
                .getAttributeContent(name, attributes, CredentialAttributeContentV2.class);
        if (content != null && !content.isEmpty()) {
            return content.get(0).getData();
        }
        return null;
    }

    public static <T extends BaseAttribute> String serialize(List<T> attributes) {
        if (attributes == null) {
            return null;
        }
        try {
            return ATTRIBUTES_OBJECT_MAPPER.writeValueAsString(attributes);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static <T extends DataAttribute> String serializeData(List<T> attributes) {
        if (attributes == null) {
            return null;
        }
        try {
            return ATTRIBUTES_OBJECT_MAPPER.writeValueAsString(attributes);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static <T extends BaseAttribute> String serialize(T attribute) {
        if (attribute == null) {
            return null;
        }
        try {
            return ATTRIBUTES_OBJECT_MAPPER.writeValueAsString(attribute);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static <T extends BaseAttributeContentV2<?>> String serializeAttributeContent(List<T> attributeContent) {
        if (attributeContent == null) {
            return null;
        }
        try {
            return ATTRIBUTES_OBJECT_MAPPER.writeValueAsString(attributeContent);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static <T extends BaseAttribute> List<T> deserialize(String attributesJson, Class<T> clazz) {
        if (attributesJson == null) {
            return null;
        }
        try {
            return ATTRIBUTES_OBJECT_MAPPER
                    .readValue(attributesJson,
                            ATTRIBUTES_OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static <T extends BaseAttributeContentV2<?>> List<T> deserializeAttributeContent(String attributeContentJson,
            Class<T> clazz) {
        if (attributeContentJson == null) {
            return null;
        }
        try {
            return ATTRIBUTES_OBJECT_MAPPER
                    .readValue(attributeContentJson,
                            ATTRIBUTES_OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static List<BaseAttribute> mergeAttributes(List<? extends BaseAttribute> definitions,
            List<RequestAttribute> attributes) throws ValidationException {
        if (definitions == null || attributes == null) {
            return List.of();
        }

        List<BaseAttribute> attributeDefinitions = clientAttributeConverter(attributes);
        return attributeDefinitions.stream().map(a -> {
            if (a.getVersion() == 2) {
                DataAttributeV2 definition = (DataAttributeV2) getAttributeDefinition(a.getName(), definitions);
                if (definition == null) {
                    return a;
                }

                DataAttributeV2 extended = new DataAttributeV2(definition);
                extended.setContent(a.getContent());
                return extended;
            }
            if (a.getVersion() == 3) {
                DataAttributeV3 definition = (DataAttributeV3) getAttributeDefinition(a.getName(), definitions);
                if (definition == null) {
                    return a;
                }

                DataAttributeV3 extended = new DataAttributeV3(definition);
                extended.setContent(a.getContent());
                return extended;
            }
            return null;
        }).collect(Collectors.toList());
    }

    public static void validateAttributes(List<? extends BaseAttribute> definitions, List<RequestAttribute> attributes)
            throws ValidationException {
        validateAttributes(definitions, attributes, null);
    }

    /**
     * Validates the attributes against their definitions. A value of a non-extensible list must carry the data of one
     * of the options its definition carries; its reference may differ or be missing. Options protected as
     * {@code ENCRYPTED} are checked only when {@code decryptor} is given.
     */
    public static void validateAttributes(List<? extends BaseAttribute> definitions, List<RequestAttribute> attributes,
            @Nullable ProtectedDefinitionValuesDecryptor decryptor) throws ValidationException {
        List<ValidationError> errors = new ArrayList<>();

        // When the Group Attribute contains a group of other attributes, we currently do not have the definition of
        // them
        // without executing the same sequence of callbacks or storing the definition in the database. Therefore,
        // we will need to skip the validation of Attributes that are unknown and rely on proper validation by the
        // connector.
        // TODO: Validation of Attributes that has unknown definition
        for (RequestAttribute attribute : attributes) {
            if (!containsAttributeDefinition(attribute.getName(), definitions)) {
                // do not throw error in case the definition is not found, warn only
                logger.warn("Cannot validate Attribute '{}' as it has unknown definition", attribute.getName());
            }
        }

        for (BaseAttribute definition : definitions) {
            validateSingleAttribute(attributes, definition, errors, decryptor);
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Attributes validation failed.", errors);
        }
    }

    private static void validateSingleAttribute(List<RequestAttribute> attributes, BaseAttribute definition,
            List<ValidationError> errors, @Nullable ProtectedDefinitionValuesDecryptor decryptor) {
        RequestAttribute attribute = getRequestAttributes(definition.getName(), attributes);

        boolean isRequired = false;
        boolean isReadOnly = false;
        String label = null;
        AttributeContentType contentType;
        int version = definition.getVersion();

        if (definition.getType().equals(AttributeType.DATA)) {
            DataAttribute dataAttribute = (DataAttribute) definition;
            contentType = dataAttribute.getContentType();
            if (dataAttribute.getProperties() != null) {
                isRequired = dataAttribute.getProperties().isRequired();
                isReadOnly = dataAttribute.getProperties().isReadOnly();
                label = dataAttribute.getProperties().getLabel();
            }
        } else if (definition.getType().equals(AttributeType.CUSTOM)) {
            CustomAttribute customAttribute = (CustomAttribute) definition;
            contentType = customAttribute.getContentType();
            if (customAttribute.getProperties() != null) {
                isRequired = customAttribute.getProperties().isRequired();
                isReadOnly = customAttribute.getProperties().isReadOnly();
                label = customAttribute.getProperties().getLabel();
            }
        } else {
            logger.warn("Cannot validate {} attributes", definition.getType());
            return;
        }

        label = StringUtils.defaultIfBlank(label, definition.getName());

        if (attribute == null) {
            if (isRequired) {
                errors.add(ValidationError.create("Required attribute {} not found.", label));
            }
            return;
        }

        Object attributeContent = null;
        try {
            attributeContent = getAttributeContent(version, attributeContent, attribute, contentType);
        } catch (IllegalArgumentException e) {
            errors.add(ValidationError.create("Wrong type of value for attribute {}.", label));
            return;
        }

        if (isRequired && attributeContent == null) {
            errors.add(ValidationError.create("Value of required attribute {} not set.", label));
            return;
        }

        if (isReadOnly) {
            validateReadOnly(definition, errors, attributeContent, label);
        }

        if (hasValidContentAndListValues(definition, attribute, attributeContent != null, label, decryptor, errors)) {
            // The constraints cast to the definition's types, which only the converted content is sure to hold.
            errors.addAll(validateConstraints(definition, (List<? extends AttributeContent>) attributeContent));
        }
    }

    /**
     * List membership is checked only for content that passed the content check. A value either check refuses is not
     * held against the constraints, whose errors would quote it again.
     */
    private static boolean hasValidContentAndListValues(BaseAttribute definition, RequestAttribute attribute,
            boolean hasContent, String label, @Nullable ProtectedDefinitionValuesDecryptor decryptor,
            List<ValidationError> errors) {
        int errorsBefore = errors.size();
        validateAttributeContent(definition, attribute, errors);
        if (hasContent && errors.size() == errorsBefore) {
            validateListMembership(definition, attribute, label, decryptor, errors);
        }
        return errors.size() == errorsBefore;
    }

    private static void validateListMembership(BaseAttribute definition, RequestAttribute attribute, String label,
            @Nullable ProtectedDefinitionValuesDecryptor decryptor, List<ValidationError> errors) {
        List<? extends AttributeContent> values = attribute.getContent();
        ListProperties listProperties = ListProperties.of(definition);
        if (listProperties == null || !listProperties.list() || listProperties.extensibleList() || values == null
                || values.isEmpty()) {
            return;
        }
        List<? extends AttributeContent> definitionValues = definition.getContent();
        if (offersNothingToCompare(definitionValues, label, errors)) {
            return;
        }
        if (listProperties.protectionLevel() == ProtectionLevel.ENCRYPTED) {
            if (decryptor == null) {
                return;
            }
            definitionValues = decryptedValues(definition, decryptor, label, errors);
            if (offersNothingToCompare(definitionValues, label, errors)) {
                return;
            }
        }
        boolean algorithmSelector = isAlgorithmSelector(definition);
        List<ComparableValue> offered;
        try {
            offered = ComparableValue.allOf(definitionValues, listProperties.contentType(), algorithmSelector);
        } catch (IllegalArgumentException | JsonProcessingException e) {
            // The exception text can quote the value, so only its type is logged.
            logger
                    .warn("Cannot compare the values offered for Attribute '{}': {}", definition.getName(),
                            e.getClass().getSimpleName());
            errors
                    .add(ValidationError
                            .create("Values of attribute {} cannot be compared with the offered options.", label));
            return;
        }
        for (AttributeContent value : values) {
            if (!isOffered(value, offered, listProperties.contentType(), algorithmSelector, definition.getName())) {
                errors
                        .add(listMembershipViolation(value, label, listProperties.protectionLevel(),
                                listProperties.contentType(), attribute.getContentType()));
            }
        }
    }

    /**
     * A value that cannot take the definition's content class is not one of its values. A reference only labels a
     * value, so one that differs from the offered value's is logged and does not refuse the value.
     */
    private static boolean isOffered(AttributeContent value, List<ComparableValue> offered,
            AttributeContentType definitionContentType, boolean algorithmSelector, String attributeName) {
        ComparableValue sent;
        try {
            sent = ComparableValue.of(value, definitionContentType, algorithmSelector);
        } catch (IllegalArgumentException | JsonProcessingException e) {
            return false;
        }
        List<ComparableValue> matching = offered.stream().filter(sent::matches).toList();
        if (matching.isEmpty()) {
            return false;
        }
        if (sent.reference() != null
                && matching.stream().noneMatch(option -> sent.reference().equals(option.reference()))) {
            // A reference can repeat the data, so neither reference is logged.
            logger.debug("Attribute '{}' carries an offered value under another reference", attributeName);
        }
        return true;
    }

    /** The plaintext options, or an empty list once the failure to read them is reported. */
    private static List<? extends AttributeContent> decryptedValues(BaseAttribute definition,
            ProtectedDefinitionValuesDecryptor decryptor, String label, List<ValidationError> errors) {
        try {
            List<AttributeContent> values = decryptor.decrypt(definition);
            if (values != null && !values.isEmpty()) {
                return values;
            }
            logger.warn("Decrypting the options of Attribute '{}' returned none", definition.getName());
        } catch (Exception e) {
            // The exception text can quote a value, so only its type is logged.
            logger
                    .warn("Cannot decrypt the options of Attribute '{}': {}", definition.getName(),
                            e.getClass().getSimpleName());
        }
        errors.add(ValidationError.create("Options of attribute {} could not be decrypted.", label));
        return List.of();
    }

    /**
     * An empty list means a callback supplies the values. An empty item means the definition is malformed, which is
     * reported rather than skipped so that a list of empty items cannot accept any value.
     */
    private static boolean offersNothingToCompare(@Nullable List<? extends AttributeContent> definitionValues,
            String label, List<ValidationError> errors) {
        if (definitionValues == null || definitionValues.isEmpty()) {
            return true;
        }
        if (definitionValues.stream().anyMatch(Objects::isNull)) {
            errors.add(ValidationError.create("Values offered for attribute {} contain an empty item.", label));
            return true;
        }
        return false;
    }

    /** The reserved algorithm selectors, whose readers resolve a code in any case. */
    private static boolean isAlgorithmSelector(BaseAttribute definition) {
        return SignatureAlgorithmAttribute.ATTRIBUTE_UUID.toString().equalsIgnoreCase(definition.getUuid())
                || EncryptionAlgorithmAttribute.ATTRIBUTE_UUID.toString().equalsIgnoreCase(definition.getUuid());
    }

    /**
     * A content item as list membership compares it: by content type and data. Data is compared as the JSON it travels
     * as, so a definition value matches the same value sent back in a request whatever Java types the two hold, and a
     * FLOAT matches at {@code Float} precision. A v2 content item names no content type, so content types are compared
     * only when both items name one.
     */
    private record ComparableValue(String reference, AttributeContentType contentType, JsonNode data) {

        private static List<ComparableValue> allOf(List<? extends AttributeContent> contents,
                AttributeContentType definitionContentType, boolean algorithmSelector) throws JsonProcessingException {
            List<ComparableValue> comparable = new ArrayList<>(contents.size());
            for (AttributeContent content : contents) {
                comparable.add(of(content, definitionContentType, algorithmSelector));
            }
            return comparable;
        }

        /**
         * An item takes the definition's content class first, which carries the number type and the date format the
         * definition's own values are written with. A v2 item read from a request holds untyped data, and a v3 item can
         * be a generic content holding the right type. A v2 date or time must travel as text, since its content class
         * would also read a number or an array as one.
         */
        private static ComparableValue of(AttributeContent content, AttributeContentType definitionContentType,
                boolean algorithmSelector) throws JsonProcessingException {
            boolean v2 = content instanceof BaseAttributeContentV2<?>;
            if (v2 && TEXTUAL_CONTENT_TYPES.contains(definitionContentType) && !isTextOrNull(toJson(content))) {
                throw new IllegalArgumentException("A date or time value is not text");
            }
            Class<?> contentClass = contentClass(content, definitionContentType);
            Object typed = contentClass == null
                    ? content
                    : COMPARISON_OBJECT_MAPPER.convertValue(content, contentClass);
            JsonNode data = toJson(typed);
            return new ComparableValue(content.getReference(), content.getContentType(),
                    algorithmSelector ? canonicalAlgorithmCode(data) : data);
        }

        /**
         * A v3 item takes the definition's v3 content class only when it names the definition's content type. One that
         * names another type keeps its own form, and the content types then decide.
         */
        private static @Nullable Class<?> contentClass(AttributeContent content,
                AttributeContentType definitionContentType) {
            if (definitionContentType == null) {
                return null;
            }
            if (content instanceof BaseAttributeContentV2<?>) {
                return definitionContentType.getContentV2Class();
            }
            return content instanceof BaseAttributeContentV3<?> && content.getContentType() == definitionContentType
                    ? definitionContentType.getContentV3Class()
                    : null;
        }

        private static JsonNode canonicalAlgorithmCode(JsonNode data) {
            if (data == null || !data.isTextual()) {
                return data;
            }
            String code = data.asText();
            return SignatureAlgorithm
                    .lookupByCode(code)
                    .map(SignatureAlgorithm::getCode)
                    .or(() -> EncryptionAlgorithm.lookupByCode(code).map(EncryptionAlgorithm::getCode))
                    .<JsonNode>map(TextNode::valueOf)
                    .orElse(data);
        }

        /** The item's data as the JSON it travels as. */
        private static JsonNode toJson(Object content) throws JsonProcessingException {
            return COMPARISON_OBJECT_MAPPER.readTree(COMPARISON_OBJECT_MAPPER.writeValueAsString(content)).get("data");
        }

        private static boolean isTextOrNull(JsonNode data) {
            return data == null || data.isNull() || data.isTextual();
        }

        private boolean matches(ComparableValue other) {
            boolean contentTypesAgree = contentType == null || other.contentType == null
                    || contentType == other.contentType;
            return contentTypesAgree && Objects.equals(data, other.data);
        }
    }

    /**
     * Names the refused value unless it can be sensitive: an encrypted definition, a value that is not a scalar, or a
     * type that is never quoted declared by the definition, the request attribute or the content item. A request can
     * declare a type its definition does not have, and a v2 item drops the type it declares, so neither the definition
     * nor the item is enough.
     */
    private static ValidationError listMembershipViolation(AttributeContent value, String label,
            ProtectionLevel protectionLevel, AttributeContentType... declaredContentTypes) {
        boolean sensitive = protectionLevel == ProtectionLevel.ENCRYPTED || !isScalar(value.getData())
                || Stream
                        .concat(Stream.of(declaredContentTypes), Stream.of(value.getContentType()))
                        .filter(Objects::nonNull)
                        .anyMatch(UNQUOTED_CONTENT_TYPES::contains);
        if (sensitive) {
            return ValidationError.create("Value of attribute {} is not one of the offered options.", label);
        }
        return ValidationError
                .create("Value {} of attribute {} is not one of the offered options.",
                        Objects.toString(value.getData()), label);
    }

    private static boolean isScalar(Object data) {
        return data instanceof CharSequence || data instanceof Number || data instanceof Boolean
                || data instanceof TemporalAccessor;
    }

    private record ListProperties(boolean list, boolean extensibleList, ProtectionLevel protectionLevel,
            AttributeContentType contentType) {

        private static ListProperties of(BaseAttribute definition) {
            if (definition instanceof DataAttribute dataAttribute && dataAttribute.getProperties() != null) {
                DataAttributeProperties properties = dataAttribute.getProperties();
                return new ListProperties(properties.isList(), properties.isExtensibleList(),
                        properties.getProtectionLevel(), dataAttribute.getContentType());
            }
            if (definition instanceof CustomAttribute customAttribute && customAttribute.getProperties() != null) {
                CustomAttributeProperties properties = customAttribute.getProperties();
                return new ListProperties(properties.isList(), properties.isExtensibleList(),
                        properties.getProtectionLevel(), customAttribute.getContentType());
            }
            return null;
        }
    }

    private static Object getAttributeContent(int version, Object attributeContent, RequestAttribute attribute,
            AttributeContentType contentType) {
        if (version == 2) {
            attributeContent = ATTRIBUTES_OBJECT_MAPPER
                    .convertValue(attribute.getContent(),
                            ATTRIBUTES_OBJECT_MAPPER
                                    .getTypeFactory()
                                    .constructCollectionType(List.class, contentType.getContentV2Class()));
        }
        if (version == 3) {
            attributeContent = ATTRIBUTES_OBJECT_MAPPER
                    .convertValue(attribute.getContent(),
                            ATTRIBUTES_OBJECT_MAPPER
                                    .getTypeFactory()
                                    .constructCollectionType(List.class, contentType.getContentV3Class()));
        }
        return attributeContent;
    }

    private static void validateReadOnly(BaseAttribute definition, List<ValidationError> errors,
            Object attributeContent, String label) {
        Object definitionContent = definition.getContent();
        if (definitionContent == null || !definitionContent.equals(attributeContent)) {
            errors
                    .add(ValidationError
                            .create("Wrong value of read only attribute {}. Definition value = {} and attribute value = {}.",
                                    label, definitionContent, attributeContent));
        }
    }

    public static boolean containsRequestAttributes(String name, List<RequestAttribute> attributes) {
        RequestAttributeDto definition = getRequestAttributes(name, attributes);
        return definition != null;
    }

    public static List<ValidationError> validateConstraints(BaseAttribute attribute,
            List<? extends AttributeContent> contents) {
        List<BaseAttributeConstraint<?>> constraints;
        AttributeContentType contentType;
        String label = null;

        if (attribute.getType().equals(AttributeType.DATA)) {
            DataAttribute dataAttribute = (DataAttribute) attribute;
            constraints = dataAttribute.getConstraints();
            contentType = dataAttribute.getContentType();
            if (dataAttribute.getProperties() != null) {
                label = dataAttribute.getProperties().getLabel();
            }
        } else {
            return new ArrayList<>();
        }
        if (constraints == null) {
            return new ArrayList<>();
        }

        List<ValidationError> errors = new ArrayList<>();
        for (BaseAttributeConstraint<?> constraint : constraints) {
            switch (constraint.getType()) {
                case REGEXP -> validateRegexpConstraint(contents, constraint, contentType, errors, label);
                case RANGE -> validateRangeConstraint(contents, constraint, contentType, errors, label);
                case DATETIME -> validateDateTimeConstraint(contents, constraint, contentType, errors, label);
                case JSON_SCHEMA -> validateJsonSchemaConstraint(contents, constraint, contentType, errors, label);
            }
        }
        return withoutRepeatedDescriptions(errors);
    }

    /** A definition's own error message is the same for every refused value, so each description is reported once. */
    private static List<ValidationError> withoutRepeatedDescriptions(List<ValidationError> errors) {
        Map<String, ValidationError> byDescription = new LinkedHashMap<>();
        errors.forEach(error -> byDescription.putIfAbsent(error.getErrorDescription(), error));
        return new ArrayList<>(byDescription.values());
    }

    private static void validateJsonSchemaConstraint(List<? extends AttributeContent> contents,
            BaseAttributeConstraint<?> constraint, AttributeContentType contentType, List<ValidationError> errors,
            String label) {
        if (contents == null) {
            // A non-required attribute with no content reaches here with contents == null; validateAttributeContent
            // already recorded that, so there is nothing left for this constraint to validate against.
            return;
        }
        // Compared from the constants: contentType is nullable on the definition, and equals() on it would
        // throw where this should simply report an unsupported type.
        if (contentType != AttributeContentType.STRING && contentType != AttributeContentType.TEXT) {
            errors
                    .add(ValidationError
                            .create("Invalid Attribute Constraint Type and Attribute Content Type. JSON Schema can be validated only for STRING and TEXT"));
            return;
        }
        JsonSchema schema;
        try {
            JsonNode document = ATTRIBUTES_OBJECT_MAPPER
                    .reader()
                    .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .readTree((String) constraint.getData());
            requireSupportedDialect(document);
            rejectNonLocalRefs(document, documentId(document));
            requireWellFormedKeywords(document);
            schema = JSON_SCHEMA_FACTORY.getSchema(document);
        } catch (Exception e) {
            errors
                    .add(ValidationError
                            .create("JSON Schema constraint of attribute {} does not carry a valid JSON Schema document",
                                    label));
            return;
        }
        for (AttributeContent value : contents) {
            JsonNode document;
            try {
                document = ATTRIBUTES_OBJECT_MAPPER
                        .reader()
                        .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                        .readTree((String) value.getData());
            } catch (Exception e) {
                errors
                        .add(violation(constraint,
                                "Value of attribute {} violates the attribute's JSON Schema constraint: content is not well-formed JSON",
                                label));
                continue;
            }
            Set<ValidationMessage> violations;
            try {
                violations = schema.validate(document);
            } catch (RuntimeException e) {
                // A $ref is resolved on first use, so a schema that survived parsing can still fail here.
                errors
                        .add(ValidationError
                                .create("JSON Schema constraint of attribute {} does not carry a valid JSON Schema document",
                                        label));
                return;
            }
            errors.addAll(jsonSchemaRefusals(constraint, label, violations));
        }
    }

    // Draft 2020-12 keywords whose values are subschemas. Walking only these keeps the check off instance data
    // (const, enum, default, examples) and off unknown keywords, which the dialect permits as annotations — a
    // member named $ref inside either is a literal, not a reference. DisallowSchemaLoader remains the boundary
    // for anything this list does not reach.
    private static final Set<String> SUBSCHEMA_KEYWORDS = Set
            .of("additionalProperties", "items", "not", "if", "then", "else", "contains", "propertyNames",
                    "unevaluatedItems", "unevaluatedProperties");
    private static final Set<String> SUBSCHEMA_LIST_KEYWORDS = Set.of("allOf", "anyOf", "oneOf", "prefixItems");
    // "definitions" is deliberately absent: draft 2020-12 replaced it with $defs and treats it as an
    // annotation, so a $ref inside one is data.
    private static final Set<String> SUBSCHEMA_MAP_KEYWORDS = Set
            .of("properties", "patternProperties", "$defs", "dependentSchemas");

    /**
     * Validates a candidate schema document against the dialect's own metaschema. Classpath loading is permitted so the
     * library's bundled metaschema resolves; the network stays refused.
     */
    private static final JsonSchema CONSTRAINT_METASCHEMA = JsonSchemaFactory
            .getInstance(SpecVersion.VersionFlag.V202012,
                    builder -> builder
                            .schemaLoaders(loaders -> loaders
                                    .add(new ClasspathSchemaLoader())
                                    .add(DisallowSchemaLoader.getInstance())))
            .getSchema(SchemaLocation.of(SpecVersion.VersionFlag.V202012.getId()));

    /** The one dialect the constraint's documentation promises, in both the bare and fragment-suffixed spellings. */
    private static final Set<String> SUPPORTED_DIALECTS = Set
            .of("https://json-schema.org/draft/2020-12/schema", "https://json-schema.org/draft/2020-12/schema#");

    /**
     * Rejects a document whose keywords are malformed. {@code getSchema} compiles a schema without checking keyword
     * shapes, so {@code {"minItems": "x"}} would otherwise be accepted and then constrain nothing.
     */
    private static void requireWellFormedKeywords(JsonNode document) {
        if (!CONSTRAINT_METASCHEMA.validate(document).isEmpty()) {
            throw new IllegalArgumentException("schema keywords are malformed");
        }
    }

    /**
     * Rejects a declared {@code $schema} other than draft 2020-12. The factory's default applies only when the document
     * omits the keyword, so a declared older draft would silently be honoured — and under draft-04 a keyword such as
     * {@code prefixItems} is simply unknown, so the author's constraint would enforce nothing.
     */
    private static void requireSupportedDialect(JsonNode document) {
        if (document == null || !document.isObject() || !document.has("$schema")) {
            return;
        }
        JsonNode declared = document.get("$schema");
        if (!declared.isTextual() || !SUPPORTED_DIALECTS.contains(declared.textValue())) {
            throw new IllegalArgumentException("unsupported $schema dialect");
        }
    }

    /**
     * Rejects a {@code $ref} pointing outside the document. Such a target cannot be resolved without fetching it, which
     * the platform does not do, so accepting one would register a constraint that enforces nothing.
     */
    private static void rejectNonLocalRefs(JsonNode node, String documentId) {
        if (node == null || !node.isObject()) {
            return;
        }
        JsonNode ref = node.get("$ref");
        if (ref != null && ref.isTextual() && !resolvesWithinDocument(ref.textValue(), documentId)) {
            throw new IllegalArgumentException("$ref points outside the document");
        }
        for (Map.Entry<String, JsonNode> property : node.properties()) {
            subschemasOf(property.getKey(), property.getValue())
                    .forEach(child -> rejectNonLocalRefs(child, documentId));
        }
    }

    /** The document's own {@code $id}, against which an absolute self-reference resolves, or {@code null}. */
    private static String documentId(JsonNode document) {
        JsonNode id = document == null ? null : document.get("$id");
        return id != null && id.isTextual() ? id.textValue() : null;
    }

    /**
     * Whether a reference stays inside the document: empty (the root), a fragment, or absolute but matching the
     * document's own {@code $id}.
     *
     * <p>
     * A nested {@code $id} re-scopes the base URI, which this does not follow — a reference relying on one falls
     * through to the loader, which refuses it, so the failure surfaces later rather than being missed.
     */
    private static boolean resolvesWithinDocument(String ref, String documentId) {
        if (ref.isEmpty() || ref.startsWith("#")) {
            return true;
        }
        if (documentId == null) {
            return false;
        }
        int fragment = ref.indexOf('#');
        return documentId.equals(fragment < 0 ? ref : ref.substring(0, fragment));
    }

    /** The subschemas a keyword's value holds, or nothing when the keyword does not hold subschemas. */
    private static List<JsonNode> subschemasOf(String keyword, JsonNode value) {
        if (SUBSCHEMA_KEYWORDS.contains(keyword)) {
            return List.of(value);
        }
        List<JsonNode> children = new ArrayList<>();
        if (SUBSCHEMA_LIST_KEYWORDS.contains(keyword) && value.isArray()) {
            value.forEach(children::add);
        } else if (SUBSCHEMA_MAP_KEYWORDS.contains(keyword) && value.isObject()) {
            value.properties().forEach(entry -> children.add(entry.getValue()));
        }
        return children;
    }

    private static void validateRangeConstraint(List<? extends AttributeContent> contents,
            BaseAttributeConstraint<?> constraint, AttributeContentType contentType, List<ValidationError> errors,
            String label) {
        RangeAttributeConstraintData constraintData = (RangeAttributeConstraintData) constraint.getData();
        if (contentType.equals(AttributeContentType.INTEGER)) {
            validateIntegerRangeConstraint(contents, constraint, errors, label, constraintData);
        } else if (contentType.equals(AttributeContentType.FLOAT)) {
            validateFloatRangeConstraint(contents, constraint, errors, label, constraintData);
        } else {
            errors
                    .add(ValidationError
                            .create("Invalid Attribute Constraint Type and Attribute Content Type. Range can be validated only for INTEGER and FLOAT"));
        }
    }

    private static void validateFloatRangeConstraint(List<? extends AttributeContent> contents,
            BaseAttributeConstraint<?> constraint, List<ValidationError> errors, String label,
            RangeAttributeConstraintData constraintData) {
        if (hasNoBounds(constraintData)) {
            return;
        }
        Integer from = constraintData.getFrom();
        Integer to = constraintData.getTo();
        for (AttributeContent value : contents) {
            Float number = value.getData();
            if ((from != null && number < from) || (to != null && number > to)) {
                errors.add(rangeViolation(constraint, number, label, from, to));
            }
        }
    }

    private static void validateIntegerRangeConstraint(List<? extends AttributeContent> contents,
            BaseAttributeConstraint<?> constraint, List<ValidationError> errors, String label,
            RangeAttributeConstraintData constraintData) {
        if (hasNoBounds(constraintData)) {
            return;
        }
        Integer from = constraintData.getFrom();
        Integer to = constraintData.getTo();
        for (AttributeContent value : contents) {
            Integer number = value.getData();
            if ((from != null && number < from) || (to != null && number > to)) {
                errors.add(rangeViolation(constraint, number, label, from, to));
            }
        }
    }

    /** A range that states no bound restricts nothing, so the content is left unread and is never cast. */
    private static boolean hasNoBounds(RangeAttributeConstraintData constraintData) {
        return constraintData == null || (constraintData.getFrom() == null && constraintData.getTo() == null);
    }

    /** Words a refused value for the range's inclusive bounds, unless the definition sets its own error message. */
    private static ValidationError rangeViolation(BaseAttributeConstraint<?> constraint, Number value, String label,
            Integer from, Integer to) {
        if (from != null && to != null) {
            return violation(constraint, "Value {} of attribute {} must be between {} and {}", value, label, from, to);
        }
        return from != null
                ? violation(constraint, "Value {} of attribute {} must be at least {}", value, label, from)
                : violation(constraint, "Value {} of attribute {} must be at most {}", value, label, to);
    }

    private static void validateDateTimeConstraint(List<? extends AttributeContent> contents,
            BaseAttributeConstraint<?> constraint, AttributeContentType contentType, List<ValidationError> errors,
            String label) {
        if (!contentType.equals(AttributeContentType.DATETIME)) {
            errors
                    .add(ValidationError
                            .create("Invalid Attribute Constraint Type and Attribute Content Type. DateTime can be associated for DATETIME type only"));
        }
        try {
            DateTimeAttributeConstraintData constraintData = (DateTimeAttributeConstraintData) constraint.getData();
            for (AttributeContent value : contents) {
                ZonedDateTime data = value.getData();
                if (constraintData.getFrom() != null
                        && data.isBefore(constraintData.getFrom().atZone(ZoneId.systemDefault()))) {
                    errors
                            .add(violation(constraint, "Value {} of attribute {} should be after {}", data, label,
                                    constraintData.getFrom()));
                }

                if (constraintData.getTo() != null
                        && data.isAfter(constraintData.getTo().atZone(ZoneId.systemDefault()))) {
                    errors
                            .add(violation(constraint, "Value {} of attribute {} should be before {}", data, label,
                                    constraintData.getTo()));
                }

            }
        } catch (Exception e) {
            errors
                    .add(ValidationError
                            .create("Could not validate value of field {} due to error {}", label,
                                    ExceptionUtils.getRootCauseMessage(e)));
        }
    }

    /** The definition's own error message once, when it sets one, else one platform message per broken rule. */
    private static List<ValidationError> jsonSchemaRefusals(BaseAttributeConstraint<?> constraint, String label,
            Set<ValidationMessage> violations) {
        if (!violations.isEmpty() && setsErrorMessage(constraint)) {
            return List.of(ValidationError.create(constraint.getErrorMessage()));
        }
        return violations
                .stream()
                .map(violation -> ValidationError
                        .create("Value of attribute {} violates the attribute's JSON Schema constraint: {} (at {})",
                                label, violation.getMessage(), violation.getInstanceLocation()))
                .toList();
    }

    /** The definition's own error message, when it sets one, describes a refused value better than the platform can. */
    private static ValidationError violation(BaseAttributeConstraint<?> constraint, String template,
            Object... objects) {
        return setsErrorMessage(constraint)
                ? ValidationError.create(constraint.getErrorMessage())
                : ValidationError.create(template, objects);
    }

    /**
     * A blank message counts as unset, because a constraint migrated from a v1 validation regex carries an empty one.
     */
    private static boolean setsErrorMessage(BaseAttributeConstraint<?> constraint) {
        return StringUtils.isNotBlank(constraint.getErrorMessage());
    }

    private static void validateRegexpConstraint(List<? extends AttributeContent> contents,
            BaseAttributeConstraint<?> constraint, AttributeContentType contentType, List<ValidationError> errors,
            String label) {
        if (!contentType.equals(AttributeContentType.STRING)) {
            errors
                    .add(ValidationError
                            .create("Invalid Attribute Constraint Type and Attribute Content Type. Regexp can be associated for STRING type only"));
        }
        Pattern pattern;
        try {
            pattern = Pattern.compile((String) constraint.getData());
            for (AttributeContent value : contents) {
                Matcher matcher = pattern.matcher(value.getData());
                if (!matcher.matches()) {
                    errors
                            .add(violation(constraint, "Value {} of attribute {} doesn't match regex {}",
                                    value.getData(), label, constraint.getData()));
                }
            }

        } catch (Exception e) {
            errors
                    .add(ValidationError
                            .create("Could not validate value of field {} due to error {}", label,
                                    ExceptionUtils.getRootCauseMessage(e)));
        }
    }

    public static void validateAttributeContent(BaseAttribute definition, RequestAttribute attributeContent,
            List<ValidationError> errors) {

        if (definition.getType() == null) {
            errors.add(ValidationError.create("Type of attribute definition not set."));
        }

        // TODO: checking all items in the list for the type

        AttributeContentType contentType = definition.getType() == AttributeType.DATA
                ? ((DataAttribute) definition).getContentType()
                : ((CustomAttribute) definition).getContentType();
        String label = getLabel(definition);
        try {
            for (AttributeContent baseAttributeContent : (List<AttributeContent>) attributeContent.getContent()) {
                if (definition.getVersion() == 2) {
                    validateAttributeContentByContentType(baseAttributeContent, contentType.getContentV2Class(), label,
                            definition.getType(), errors);
                }
                if (definition.getVersion() == 3) {
                    validateAttributeContentByContentType(baseAttributeContent, contentType.getContentV3Class(), label,
                            definition.getType(), errors);
                }
            }
        } catch (Exception e) {
            errors.add(ValidationError.create("Attribute {} of type {} has wrong value.", label, definition.getType()));
        }
    }

    private static String getLabel(BaseAttribute definition) {
        String label = null;
        if (definition.getType().equals(AttributeType.DATA)) {
            DataAttribute dataAttribute = (DataAttribute) definition;
            if (dataAttribute.getProperties() != null) {
                label = dataAttribute.getProperties().getLabel();
            }
        } else {
            CustomAttribute customAttribute = (CustomAttribute) definition;
            if (customAttribute.getProperties() != null) {
                label = customAttribute.getProperties().getLabel();
            }
        }
        return label;
    }

    private static void validateAttributeContentByContentType(Object baseAttributeContent, Class<?> targetClass,
            String label, AttributeType type, List<ValidationError> errors) {
        AttributeContent content = (AttributeContent) ATTRIBUTES_OBJECT_MAPPER
                .convertValue(baseAttributeContent, targetClass);

        ValidationError wrongValueError = ValidationError.create("Wrong value of Attribute {} {}.", label, type);

        if (content.getData() == null) {
            errors.add(wrongValueError);
            return;
        }

        if (targetClass == FileAttributeContentV2.class || targetClass == FileAttributeContentV3.class) {
            try {
                Base64.getDecoder().decode(((FileAttributeContentData) (content.getData())).getContent());
            } catch (Exception e) {
                errors.add(wrongValueError);
            }
        }
    }

    public static void validateCallback(AttributeCallback callback, RequestAttributeCallback request,
            boolean isResourceObjectCallback) {
        List<ValidationError> errors = new ArrayList<>();

        validateContextAndMethod(callback, isResourceObjectCallback, errors);

        if (callback.getMappings() != null) {
            for (AttributeCallbackMapping mapping : callback.getMappings()) {
                validateCallbackMapping(request, mapping, errors);
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Attribute callback validation failed.", errors);
        }
    }

    private static void validateCallbackMapping(RequestAttributeCallback request, AttributeCallbackMapping mapping,
            List<ValidationError> errors) {
        if (StringUtils.isBlank(mapping.getFrom()) && mapping.getValue() == null) {
            errors.add(ValidationError.create("Callback mapping invalid - 'from' not set and value in null"));
        }

        if (StringUtils.isBlank(mapping.getTo())) {
            errors.add(ValidationError.create("Callback mapping invalid - 'to' not set"));
        }

        if (mapping.getTargets() == null || mapping.getTargets().isEmpty()) {
            errors.add(ValidationError.create("Callback mapping invalid - 'targets' not set"));
        }

        if (mapping.getTargets() != null) {
            for (AttributeValueTarget target : mapping.getTargets()) {
                validateAttributeTarget(request, mapping, target, errors);
            }
        }
    }

    private static void validateAttributeTarget(RequestAttributeCallback request, AttributeCallbackMapping mapping,
            AttributeValueTarget target, List<ValidationError> errors) {
        switch (target) {
            case PATH_VARIABLE -> validatePathVariableTarget(request, mapping, errors);
            case REQUEST_PARAMETER -> {
                if (request.getRequestParameter() == null || request.getRequestParameter().isEmpty()) {
                    errors
                            .add(ValidationError
                                    .create("Callback query parameters not set, but mapping require it {}", mapping));
                    break;
                }

                if (request.getRequestParameter().get(mapping.getTo()) == null) {
                    errors
                            .add(ValidationError
                                    .create("Callback query parameters {} not set, but mapping require it {}",
                                            mapping.getTo(), mapping));
                    break;
                }
                if (AttributeContentType.CREDENTIAL.equals(mapping.getAttributeContentType())) {
                    errors
                            .add(ValidationError
                                    .create("Callback mapping {} invalid. Type {} not allowed for query parameter",
                                            mapping, mapping.getAttributeType()));
                }
            }
            case BODY -> {
                if (request.getBody() == null || request.getBody().isEmpty()) {
                    errors
                            .add(ValidationError
                                    .create("Callback request body not set, but mapping require it {}", mapping));
                    break;
                }

                if (request.getBody().get(mapping.getTo()) == null) {
                    errors
                            .add(ValidationError
                                    .create("Callback request body key {} not set, but mapping require it {}",
                                            mapping.getTo(), mapping));
                }
            }
            default -> {
                // no validation for other types
            }
        }
    }

    private static void validatePathVariableTarget(RequestAttributeCallback request, AttributeCallbackMapping mapping,
            List<ValidationError> errors) {
        if (request.getPathVariable() == null || request.getPathVariable().isEmpty()) {
            errors.add(ValidationError.create("Callback path variables not set, but mapping require it {}", mapping));
            return;
        }

        if (request.getPathVariable().get(mapping.getTo()) == null) {
            errors
                    .add(ValidationError
                            .create("Callback path variable {} not set, but mapping require it {}", mapping.getTo(),
                                    mapping));
            return;
        }
        if (AttributeContentType.CREDENTIAL.equals(mapping.getAttributeContentType())) {
            errors
                    .add(ValidationError
                            .create("Callback mapping {} invalid. Type {} not allowed for path variable", mapping,
                                    mapping.getAttributeType()));
        }
    }

    private static void validateContextAndMethod(AttributeCallback callback, boolean isResourceObjectCallback,
            List<ValidationError> errors) {
        if (!isResourceObjectCallback) {
            if (StringUtils.isBlank(callback.getCallbackContext())) {
                errors.add(ValidationError.create("Callback context not set"));
            }

            if (StringUtils.isBlank(callback.getCallbackMethod())) {
                errors.add(ValidationError.create("Callback method not set"));
                return;
            }

            try {
                RequestMethod.valueOf(callback.getCallbackMethod());
            } catch (IllegalArgumentException e) {
                errors.add(ValidationError.create("Callback method invalid, because of {}", e.getMessage()));
            }
        }
    }

    public static List<BaseAttribute> clientAttributeConverter(List<RequestAttribute> attributes) {
        if (attributes == null) {
            return new ArrayList<>();
        }
        List<BaseAttribute> convertedDefinition = new ArrayList<>();
        for (RequestAttribute clt : attributes) {
            if (clt.getVersion() == AttributeVersion.V2) {
                DataAttributeV2 atr = new DataAttributeV2();
                atr.setContent(clt.getContent());
                atr.setName(clt.getName());
                atr.setUuid(String.valueOf(clt.getUuid()));
                convertedDefinition.add(atr);
            }
            if (clt.getVersion() == AttributeVersion.V3) {
                DataAttributeV3 atr = new DataAttributeV3();
                atr.setContent(clt.getContent());
                atr.setName(clt.getName());
                atr.setUuid(String.valueOf(clt.getUuid()));
                convertedDefinition.add(atr);
            }
        }
        return convertedDefinition;
    }

    public static List<RequestAttribute> getClientAttributes(List<?> attributes) {
        if (attributes == null || attributes.isEmpty()) {
            return new ArrayList<>();
        }
        List<RequestAttribute> convertedDefinition = new ArrayList<>();
        if (attributes.get(0) instanceof DataAttribute) {
            List<DataAttribute> dataAttributes = attributes
                    .stream()
                    .filter(DataAttribute.class::isInstance)
                    .map(DataAttribute.class::cast)
                    .toList();
            for (DataAttribute attribute : dataAttributes) {
                if (attribute.getVersion() == 2) {
                    convertBaseAttributesV2ToRequestAttributes((DataAttributeV2) attribute, convertedDefinition);
                }
                if (attribute.getVersion() == 3) {
                    convertBaseAttributesV3ToRequestAttributes((DataAttributeV3) attribute, convertedDefinition);
                }
            }
        } else if (attributes.get(0) instanceof ResponseAttribute) {
            List<ResponseAttribute> responseAttributes = attributes
                    .stream()
                    .filter(ResponseAttribute.class::isInstance)
                    .map(ResponseAttribute.class::cast)
                    .toList();
            convertedDefinition = convertResponseToRequestAttribute(responseAttributes);
        } else {
            throw new IllegalArgumentException("Invalid argument provided to get Attributes");
        }
        return convertedDefinition;
    }

    private static List<RequestAttribute> convertResponseToRequestAttribute(List<ResponseAttribute> attributes) {
        List<RequestAttribute> requestAttributes = new ArrayList<>();
        for (ResponseAttribute clt : attributes) {
            if (clt.getVersion() == AttributeVersion.V2) {
                requestAttributes.add(convertResponseAttributeV2ToRequestAttribute(clt));
            }
            if (clt.getVersion() == AttributeVersion.V3) {
                requestAttributes.add(convertResponseAttributeV3ToRequestAttribute(clt));
            }
        }
        return requestAttributes;
    }

    private static RequestAttribute convertResponseAttributeV3ToRequestAttribute(ResponseAttribute responseAttribute) {
        RequestAttributeV3 requestAttributeV3 = new RequestAttributeV3();
        requestAttributeV3.setName(responseAttribute.getName());
        requestAttributeV3.setUuid(responseAttribute.getUuid());
        requestAttributeV3.setContentType(responseAttribute.getContentType());
        requestAttributeV3.setContent(responseAttribute.getContent());
        return requestAttributeV3;
    }

    private static RequestAttributeV2 convertResponseAttributeV2ToRequestAttribute(ResponseAttribute clt) {
        RequestAttributeV2 atr = new RequestAttributeV2();
        atr.setName(clt.getName());
        atr.setUuid(clt.getUuid());
        atr.setContentType(clt.getContentType());
        atr.setContent(clt.getContent());
        return atr;
    }

    private static void convertBaseAttributesV3ToRequestAttributes(DataAttributeV3 dataAttribute,
            List<RequestAttribute> convertedDefinition) {
        if (dataAttribute.getType() != AttributeType.DATA) {
            return;
        }
        RequestAttributeV3 atr = new RequestAttributeV3();
        atr.setName(dataAttribute.getName());
        if (dataAttribute.getUuid() != null) {
            atr.setUuid(UUID.fromString(dataAttribute.getUuid()));
        }
        atr.setContent(dataAttribute.getContent());
        atr.setContentType(dataAttribute.getContentType());
        convertedDefinition.add(atr);
    }

    private static void convertBaseAttributesV2ToRequestAttributes(DataAttributeV2 dataAttributeV2,
            List<RequestAttribute> convertedDefinition) {
        if (dataAttributeV2.getType() != AttributeType.DATA) {
            return;
        }
        RequestAttributeV2 atr = new RequestAttributeV2();
        atr.setName(dataAttributeV2.getName());
        if (dataAttributeV2.getUuid() != null) {
            atr.setUuid(UUID.fromString(dataAttributeV2.getUuid()));
        }
        atr.setContent(dataAttributeV2.getContent());
        atr.setContentType(dataAttributeV2.getContentType());
        convertedDefinition.add(atr);
    }

    public static AttributeContentType deriveAttributeContentTypeFromContent(List<? extends AttributeContent> content) {
        if (content == null || content.isEmpty() || content.get(0).getData() instanceof LinkedHashMap) {
            return AttributeContentType.OBJECT;
        }
        try {
            return AttributeContentType.fromClass(content.get(0).getClass());
        } catch (IllegalArgumentException e) {
            logger.warn("Unable to calculate the content type for the content");
            return AttributeContentType.OBJECT;
        }
    }

    public static List<BaseAttributeContentV3<?>> convertContentItemsFromObject(Object object) {
        return ATTRIBUTES_OBJECT_MAPPER.convertValue(object, new TypeReference<>() {
        });
    }

    public static List<BaseAttributeContentV3<?>> createAttributeContentFromString(
            AttributeContentType attributeContentType, List<String> values) {
        if (!attributeContentType.isFilterByData()) {
            return null;
        }

        try {
            List<BaseAttributeContentV3<?>> contentItems = new ArrayList<>();
            switch (attributeContentType) {
                case STRING -> values.forEach(v -> contentItems.add(new StringAttributeContentV3(v)));
                case TEXT -> values.forEach(v -> contentItems.add(new TextAttributeContentV3(v)));
                case INTEGER ->
                    values.forEach(v -> contentItems.add(new IntegerAttributeContentV3(Integer.valueOf(v))));
                case FLOAT -> values.forEach(v -> contentItems.add(new FloatAttributeContentV3(Float.parseFloat(v))));
                case BOOLEAN ->
                    values.forEach(v -> contentItems.add(new BooleanAttributeContentV3(Boolean.valueOf(v))));
                case DATE -> values
                        .forEach(v -> contentItems
                                .add(new DateAttributeContentV3(
                                        LocalDate.parse(v, DateTimeFormatter.ofPattern("yyyy-MM-dd")))));
                case TIME -> values
                        .forEach(v -> contentItems
                                .add(new TimeAttributeContentV3(
                                        LocalTime.parse(v, DateTimeFormatter.ofPattern("HH:mm:ss")))));
                case DATETIME -> values
                        .forEach(v -> contentItems
                                .add(new DateTimeAttributeContentV3(ZonedDateTime
                                        .parse(v, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX")))));
                default -> throw new IllegalStateException(
                        "Unexpected content type to parse from string: " + attributeContentType);
            }

            return contentItems;
        } catch (Exception e) {
            logger
                    .debug("Cannot create content items of content type {} from string '{}'", attributeContentType,
                            String.join(", ", values));
            return null;
        }
    }

    public static <T> List<T> getAttributeContentValue(String attributeName, List<?> attributes, Class<T> clazz) {
        List<T> content = AttributeDefinitionUtils.getAttributeContent(attributeName, attributes, clazz);
        return content;
    }

    public static <T> T getSingleItemAttributeContentValue(String attributeName, List<?> attributes, Class<T> clazz) {
        List<T> content = AttributeDefinitionUtils.getAttributeContent(attributeName, attributes, clazz);
        if (content != null && !content.isEmpty()) {
            return content.get(0);
        }
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            return null;
        }
    }

    public static <T> List<T> getObjectAttributeContentData(String attributeName, List<?> attributes, Class<T> clazz) {
        List<ObjectAttributeContentV2> content = AttributeDefinitionUtils
                .getAttributeContent(attributeName, attributes, ObjectAttributeContentV2.class);
        List<T> response = new ArrayList<>();
        if (content != null) {
            for (ObjectAttributeContentV2 intContent : content) {
                response.add(ATTRIBUTES_OBJECT_MAPPER.convertValue(intContent.getData(), clazz));
            }
            return response;
        }
        return Collections.emptyList();
    }

    public static <T> List<T> getAttributeContentValueList(String attributeName, List<?> attributes, Class<?> clazz) {
        // TODO: validation that the attribute is multiSelect, if it make sense, because the request attribute can be
        // without this flag
        List<?> list = getAttributeContent(attributeName, attributes, false);
        if (list != null) {
            List<T> listContent = new ArrayList<>();
            for (Object item : list) {
                BaseAttributeContentV2<?> ac = (BaseAttributeContentV2<?>) ATTRIBUTES_OBJECT_MAPPER
                        .convertValue(item, clazz);
                listContent.add((T) ac.getData());
            }
            return listContent;
        }
        return null;
    }

    public static <T> List<T> getObjectAttributeContentDataList(String attributeName, List<?> attributes,
            Class<?> clazz) {
        // TODO: validation that the attribute is multiSelect, if it make sense, because the request attribute can be
        // without this flag
        List<?> list = getAttributeContent(attributeName, attributes, false);
        if (list != null) {
            List<T> listContent = new ArrayList<>();
            for (Object item : list) {
                ObjectAttributeContentV2 ac = ATTRIBUTES_OBJECT_MAPPER
                        .convertValue(item, ObjectAttributeContentV2.class);
                listContent.add((T) ATTRIBUTES_OBJECT_MAPPER.convertValue(ac.getData(), clazz));
            }
            return listContent;
        }
        return null;
    }

    /**
     * Function return true if the attributes are equal. And returns false if the attribute are not equal
     *
     * @param requestAttributes List of request attribute DTOs
     * @param attributes List of attribute definitions
     * @return True if attribute is equal and false if attribute is not equal
     */
    public static boolean checkAttributeEquality(List<RequestAttribute> requestAttributes,
            List<DataAttribute> attributes) {
        for (RequestAttributeDto requestAttribute : requestAttributes) {
            DataAttribute attribute = attributes
                    .stream()
                    .filter(x -> x.getName().equals(requestAttribute.getName()))
                    .findFirst()
                    .orElse(null);
            if (attribute == null) {
                return false;
            }
            if (requestAttribute.getVersion() == AttributeVersion.V2
                    && compareV2Equality(requestAttributes, attributes, requestAttribute, attribute)) {
                return false;
            }

            if (requestAttribute.getVersion() == AttributeVersion.V3
                    && compareV3Equality(requestAttributes, attributes, requestAttribute, attribute)) {
                return false;
            }

        }
        return true;
    }

    private static boolean compareV3Equality(List<RequestAttribute> requestAttributes, List<DataAttribute> attributes,
            RequestAttributeDto requestAttribute, DataAttribute attribute) {
        var attributeContent = getAttributeContent(requestAttribute.getName(), requestAttributes,
                attribute.getContentType().getContentV3Class());
        if (attributeContent == null) {
            return true;
        }
        return !attributeContent
                .equals(getAttributeContent(requestAttribute.getName(), attributes,
                        attribute.getContentType().getContentV3Class()));
    }

    private static boolean compareV2Equality(List<RequestAttribute> requestAttributes, List<DataAttribute> attributes,
            RequestAttributeDto requestAttribute, DataAttribute attribute) {
        var attributeContent = getAttributeContent(requestAttribute.getName(), requestAttributes,
                attribute.getContentType().getContentV2Class());
        if (attributeContent == null) {
            return true;
        }
        return !attributeContent
                .equals(getAttributeContent(requestAttribute.getName(), attributes,
                        attribute.getContentType().getContentV2Class()));
    }

}
