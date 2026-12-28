package com.otilm.util;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.client.attribute.RequestAttributeV2;
import com.otilm.api.model.client.attribute.RequestAttributeV3;
import com.otilm.api.model.client.attribute.ResponseAttributeV2;
import com.otilm.api.model.common.NameAndIdDto;
import com.otilm.api.model.common.NameAndUuidDto;
import com.otilm.api.model.common.attribute.common.AttributeContent;
import com.otilm.api.model.common.attribute.common.AttributeType;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import com.otilm.api.model.common.attribute.common.callback.AttributeCallback;
import com.otilm.api.model.common.attribute.common.callback.AttributeCallbackMapping;
import com.otilm.api.model.common.attribute.common.callback.AttributeValueTarget;
import com.otilm.api.model.common.attribute.common.callback.RequestAttributeCallback;
import com.otilm.api.model.common.attribute.common.constraint.AttributeConstraintType;
import com.otilm.api.model.common.attribute.common.constraint.BaseAttributeConstraint;
import com.otilm.api.model.common.attribute.common.constraint.DateTimeAttributeConstraint;
import com.otilm.api.model.common.attribute.common.constraint.JsonSchemaAttributeConstraint;
import com.otilm.api.model.common.attribute.common.constraint.RangeAttributeConstraint;
import com.otilm.api.model.common.attribute.common.constraint.RegexpAttributeConstraint;
import com.otilm.api.model.common.attribute.common.constraint.data.DateTimeAttributeConstraintData;
import com.otilm.api.model.common.attribute.common.constraint.data.RangeAttributeConstraintData;
import com.otilm.api.model.common.attribute.common.content.AttributeContentType;
import com.otilm.api.model.common.attribute.common.content.data.CodeBlockAttributeContentData;
import com.otilm.api.model.common.attribute.common.content.data.CredentialAttributeContentData;
import com.otilm.api.model.common.attribute.common.content.data.FileAttributeContentData;
import com.otilm.api.model.common.attribute.common.content.data.ProgrammingLanguageEnum;
import com.otilm.api.model.common.attribute.common.content.data.ProtectionLevel;
import com.otilm.api.model.common.attribute.common.content.data.SecretAttributeContentData;
import com.otilm.api.model.common.attribute.common.properties.CustomAttributeProperties;
import com.otilm.api.model.common.attribute.common.properties.DataAttributeProperties;
import com.otilm.api.model.common.attribute.v2.CustomAttributeV2;
import com.otilm.api.model.common.attribute.v2.DataAttributeV2;
import com.otilm.api.model.common.attribute.v2.content.BaseAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.BooleanAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.CodeBlockAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.CredentialAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.DateAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.DateTimeAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.FileAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.FloatAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.IntegerAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.ObjectAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.SecretAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.StringAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.TimeAttributeContentV2;
import com.otilm.api.model.common.attribute.v3.CustomAttributeV3;
import com.otilm.api.model.common.attribute.v3.DataAttributeV3;
import com.otilm.api.model.common.attribute.v3.content.BaseAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.DateTimeAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.FileAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.ObjectAttributeContentV3;
import com.otilm.api.model.common.attribute.v3.content.StringAttributeContentV3;
import com.otilm.api.model.common.enums.cryptography.EncryptionAlgorithm;
import com.otilm.api.model.common.enums.cryptography.SignatureAlgorithm;
import com.otilm.api.model.connector.cryptography.v2.operations.EncryptionAlgorithmAttribute;
import com.otilm.api.model.connector.cryptography.v2.operations.SignatureAlgorithmAttribute;
import com.otilm.core.util.AttributeDefinitionUtils;
import com.otilm.core.util.ProtectedDefinitionValuesDecryptor;
import com.sun.net.httpserver.HttpServer;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.LoggerFactory;

import static com.otilm.core.util.AttributeDefinitionUtils.containsAttributeDefinition;
import static com.otilm.core.util.AttributeDefinitionUtils.containsRequestAttributes;
import static com.otilm.core.util.AttributeDefinitionUtils.deserialize;
import static com.otilm.core.util.AttributeDefinitionUtils.getAttributeContent;
import static com.otilm.core.util.AttributeDefinitionUtils.getAttributeContentValue;
import static com.otilm.core.util.AttributeDefinitionUtils.getAttributeContentValueList;
import static com.otilm.core.util.AttributeDefinitionUtils.getCredentialContent;
import static com.otilm.core.util.AttributeDefinitionUtils.getNameAndIdData;
import static com.otilm.core.util.AttributeDefinitionUtils.getNameAndUuidDataList;
import static com.otilm.core.util.AttributeDefinitionUtils.getObjectAttributeContentData;
import static com.otilm.core.util.AttributeDefinitionUtils.getObjectAttributeContentDataList;
import static com.otilm.core.util.AttributeDefinitionUtils.getRequestAttributes;
import static com.otilm.core.util.AttributeDefinitionUtils.serialize;
import static com.otilm.core.util.AttributeDefinitionUtils.validateAttributes;
import static com.otilm.core.util.AttributeDefinitionUtils.validateCallback;

class AttributeDefinitionUtilsTest {

    private static final ObjectMapper WIRE = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    void testGetAttribute() {
        String attributeName = "testAttribute";
        List<RequestAttribute> attributes = List
                .of(new RequestAttributeV2(UUID.randomUUID(), attributeName, AttributeContentType.INTEGER,
                        List.of(new IntegerAttributeContentV2(1234))));
        RequestAttributeV2 attribute = getRequestAttributes(attributeName, attributes);
        Assertions.assertNotNull(attribute);
        Assertions.assertTrue(containsRequestAttributes(attributeName, attributes));
        Assertions.assertEquals(attributes.get(0), attribute);
    }

    @Test
    void testGetAttributeContent() {
        String attribute1Name = "testAttribute1";
        String attribute2Name = "testAttribute2";

        DataAttributeV2 attribute1 = new DataAttributeV2();
        attribute1.setName(attribute1Name);
        attribute1.setContent(List.of(new IntegerAttributeContentV2(1234)));

        DataAttributeV2 attribute2 = new DataAttributeV2();
        attribute2.setName(attribute2Name);
        attribute2.setContent(List.of(new StringAttributeContentV2("value")));

        List<DataAttributeV2> attributes = List.of(attribute1, attribute2);

        Object value1 = AttributeDefinitionUtils.getAttributeContent(attribute1Name, attributes, false);
        Assertions.assertNotNull(value1);
        Assertions.assertTrue(containsAttributeDefinition(attribute1Name, attributes));
        Assertions.assertEquals(attribute1.getContent(), value1);

        Object value2 = AttributeDefinitionUtils.getAttributeContent(attribute2Name, attributes, false);
        Assertions.assertNotNull(value2);
        Assertions.assertTrue(containsAttributeDefinition(attribute2Name, attributes));
        Assertions.assertEquals(attribute2.getContent(), value2);

        Object value3 = AttributeDefinitionUtils.getAttributeContent("wrongName", attributes, false);
        Assertions.assertNull(value3);
        Assertions.assertFalse(containsAttributeDefinition("wrongName", attributes));
    }

    @Test
    void testGetAttributeNameAndUuidContent() {
        String attribute1Name = "testAttribute1";

        HashMap<String, Object> attribute1Value = new HashMap<>();
        attribute1Value.put("uuid", UUID.randomUUID().toString());
        attribute1Value.put("name", "testName");

        HashMap<String, Object> attribute2Value = new HashMap<>();
        attribute2Value.put("uuid", UUID.randomUUID().toString());
        attribute2Value.put("name", "testName2");
        List<RequestAttribute> attributes = List
                .of(new RequestAttributeV2(UUID.randomUUID(), attribute1Name, AttributeContentType.OBJECT,
                        List
                                .of(new ObjectAttributeContentV2(attribute1Name, attribute1Value),
                                        new ObjectAttributeContentV2(attribute1Name, attribute2Value))));
        List<NameAndUuidDto> dto2 = getNameAndUuidDataList(attribute1Name, attributes);

        Assertions.assertNotNull(dto2);
        Assertions.assertEquals(2, dto2.size());
        Assertions.assertEquals(attribute1Value.get("uuid"), dto2.get(0).getUuid());
        Assertions.assertEquals(attribute1Value.get("name"), dto2.get(0).getName());
        Assertions.assertEquals(attribute2Value.get("uuid"), dto2.get(1).getUuid());
        Assertions.assertEquals(attribute2Value.get("name"), dto2.get(1).getName());
    }

    @Test
    void testGetAttributeCredentialContent() {
        String attribute1Name = "testAttribute1";
        List<RequestAttribute> credentialAttributes = List
                .of(new RequestAttributeV2(UUID.randomUUID(), "credAttr", AttributeContentType.INTEGER,
                        List.of(new IntegerAttributeContentV2(987))));

        CredentialAttributeContentData credentialDto = new CredentialAttributeContentData();
        credentialDto.setUuid(UUID.randomUUID().toString());
        credentialDto.setName("testName");
        DataAttributeV2 atr = new DataAttributeV2();
        atr.setContent(credentialAttributes.get(0).getContent());
        atr.setName(credentialAttributes.get(0).getName());
        atr.setUuid(String.valueOf(credentialAttributes.get(0).getUuid()));
        credentialDto.setAttributes(List.of(atr));

        List<RequestAttribute> attributes = List
                .of(new RequestAttributeV2(UUID.randomUUID(), attribute1Name, AttributeContentType.CREDENTIAL,
                        List.of(new CredentialAttributeContentV2("testName", credentialDto))));
        CredentialAttributeContentData dto = getCredentialContent(attribute1Name, attributes);
        Assertions.assertNotNull(dto);
        Assertions.assertEquals(credentialDto.getUuid(), dto.getUuid());
        Assertions.assertEquals(credentialDto.getName(), dto.getName());
        Assertions.assertEquals(credentialAttributes.get(0).getName(), dto.getAttributes().get(0).getName());
    }

    @Test
    // @Disabled
    void testAttributeSerialization() {
        String attrData = """
                [
                   {
                     "name": "tokenType",
                     "content": [
                       {
                         "reference": "PEM",
                         "data": "PEM",
                         "contentType": "string"
                       }
                     ],
                     "type": "data",
                     "version": 3,
                     "contentType": "string"
                   },
                   {
                     "name": "description",
                     "content": [
                       {
                         "reference": "DEMO RA Profile",
                         "data": "DEMO RA Profile",
                         "contentType": "string"
                       }
                     ],
                     "contentType": "string",
                     "type": "data",
                     "version": 3
                   },
                   {
                     "name": "endEntityProfile",
                     "content": [
                       {
                         "reference": "DemoTLSServerEndEntityProfile",
                         "data": {
                           "id": 0,
                           "name": "DemoTLSServerEndEntityProfile"
                         },
                         "contentType": "object"
                       }
                     ],
                     "contentType": "object",
                     "type": "data",
                     "version": 3
                   },
                   {
                     "name": "certificateProfile",
                     "content": [
                       {
                         "reference": "DemoTLSServerEECertificateProfile",
                         "data": {
                           "id": 0,
                           "name": "DemoTLSServerEECertificateProfile"
                         },
                         "contentType": "object"
                       }
                     ],
                     "contentType": "object",
                     "type": "data",
                     "version": 3
                   },
                   {
                     "name": "certificationAuthority",
                     "content": [
                       {
                         "reference": "DemoServerSubCA",
                         "data": {
                           "id": 0,
                           "name": "DemoServerSubCA"
                         }
                       }
                     ],
                     "contentType": "object",
                     "type": "data",
                     "version": 2
                   },
                   {
                     "name": "sendNotifications",
                     "content": [
                       {
                         "reference": "",
                         "data": false,
                         "contentType": "boolean"
                       }
                     ],
                     "type": "data",
                     "version": 3,
                     "contentType": "boolean"
                   },
                   {
                     "name": "keyRecoverable",
                     "content": [
                       {
                         "reference": "",
                         "data": true,
                         "contentType": "boolean"
                       }
                     ],
                     "type": "data",
                     "version": 3,
                     "contentType": "boolean"
                   }
                 ]
                """;

        List<BaseAttribute> attrs = deserialize(attrData, BaseAttribute.class);
        Assertions.assertNotNull(attrs);
        Assertions.assertEquals(7, attrs.size());

        List<RequestAttribute> clientAttributes = AttributeDefinitionUtils.getClientAttributes(attrs);
        Assertions.assertEquals(7, clientAttributes.size());
        Assertions.assertTrue(clientAttributes.stream().allMatch(a -> a.getContentType() != null));

        NameAndIdDto endEntityProfile = getNameAndIdData("endEntityProfile",
                AttributeDefinitionUtils.getClientAttributes(attrs));
        Assertions.assertNotNull(endEntityProfile);
        Assertions.assertEquals(0, endEntityProfile.getId());
        Assertions.assertEquals("DemoTLSServerEndEntityProfile", endEntityProfile.getName());

        String serialized = serialize(attrs);
        Assertions.assertTrue(serialized.matches("^.*\"name\":\"tokenType\".*\"content\":.*\"data\":\"PEM\".*$"));
        Assertions.assertTrue(serialized.matches("^.*\"name\":\"keyRecoverable\".*\"data\":true.*$"));
    }

    @Test
    void testValidateAttributes_success() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";
        StringAttributeContentV2 attributeContent = new StringAttributeContentV2("1234");

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.STRING);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setUuid(UUID.fromString(attributeId));
        attribute.setContent(List.of(attributeContent));

        validateAttributes(List.of(definition), List.of(attribute));
    }

    @Test
    void testValidateAttributes_failNoAttribute() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.STRING);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validateAttributes(List.of(definition), List.of()));

        Assertions.assertEquals(1, exception.getErrors().size());
    }

    @Test
    void testValidateAttributes_failNoValue() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.STRING);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setUuid(UUID.fromString(attributeId));
        attribute.setContent(null); // cause or failure

        ValidationException exception = Assertions.assertThrows(ValidationException.class, () ->
        // tested method
        validateAttributes(List.of(definition), List.of(attribute)));

        Assertions.assertEquals(1, exception.getErrors().size());
    }

    @Test
    void testValidateAttributes_regex() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";
        StringAttributeContentV2 attributeContent = new StringAttributeContentV2("1234");
        String validationRegex = "^\\d{4}$";

        // TODO Validation

        Assertions.assertTrue(attributeContent.getData().matches(validationRegex));

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.STRING);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setUuid(UUID.fromString(attributeId));
        attribute.setContent(List.of(attributeContent));

        validateAttributes(List.of(definition), List.of(attribute));
    }

    @Test
    void testValidateAttributes_regexFail() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";
        StringAttributeContentV2 attributeContent = new StringAttributeContentV2("12345");
        String validationRegex = "^\\d{4}$";

        RegexpAttributeConstraint constraint = new RegexpAttributeConstraint();
        constraint.setData(validationRegex);

        Assertions.assertFalse(attributeContent.getData().matches(validationRegex));

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.STRING);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setUuid(UUID.fromString(attributeId));
        attribute.setContent(List.of(attributeContent));

        ValidationException exception = Assertions.assertThrows(ValidationException.class, () ->
        // tested method
        validateAttributes(List.of(definition), List.of(attribute)));

        Assertions.assertEquals(1, exception.getErrors().size());
    }

    @Test
    void testValidateAttributes_regexPass() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";
        StringAttributeContentV2 attributeContent = new StringAttributeContentV2("1234");
        String validationRegex = "^\\d{4}$";

        RegexpAttributeConstraint constraint = new RegexpAttributeConstraint();
        constraint.setData(validationRegex);

        Assertions.assertTrue(attributeContent.getData().matches(validationRegex));

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.STRING);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setUuid(UUID.fromString(attributeId));
        attribute.setContent(List.of(attributeContent));
        validateAttributes(List.of(definition), List.of(attribute));
    }

    @Test
    void regexViolationReportsTheDefinitionsErrorMessage() {
        // given
        DataAttributeV2 definition = constrainedDefinition(AttributeContentType.STRING,
                new RegexpAttributeConstraint(null, "Unicode version must be six digits", "^[0-9]{6}$"));

        // when
        List<ValidationError> errors = AttributeDefinitionUtils
                .validateConstraints(definition, List.of(new StringAttributeContentV2("abc")));

        // then
        Assertions
                .assertEquals(List.of("Unicode version must be six digits"),
                        errors.stream().map(ValidationError::getErrorDescription).toList());
    }

    @Test
    void regexViolationsReportTheDefinitionsErrorMessageOnce_whenTwoValuesBreakIt() {
        // given
        var definitionsMessage = "Unicode version must be six digits";
        DataAttributeV2 definition = constrainedDefinition(AttributeContentType.STRING,
                new RegexpAttributeConstraint(null, definitionsMessage, "^[0-9]{6}$"));

        // when
        List<ValidationError> errors = AttributeDefinitionUtils
                .validateConstraints(definition,
                        List.of(new StringAttributeContentV2("abc"), new StringAttributeContentV2("def")));

        // then
        Assertions
                .assertEquals(List.of(definitionsMessage),
                        errors.stream().map(ValidationError::getErrorDescription).toList());
    }

    @Test
    void regexViolationWithoutErrorMessageNamesTheRegex() {
        // given
        RegexpAttributeConstraint constraint = new RegexpAttributeConstraint();
        constraint.setData("^[0-9]{6}$");
        DataAttributeV2 definition = constrainedDefinition(AttributeContentType.STRING, constraint);

        // when
        List<ValidationError> errors = AttributeDefinitionUtils
                .validateConstraints(definition, List.of(new StringAttributeContentV2("abc")));

        // then
        Assertions
                .assertEquals(List.of("Value abc of attribute Constrained doesn't match regex ^[0-9]{6}$"),
                        errors.stream().map(ValidationError::getErrorDescription).toList());
    }

    @Test
    void regexViolationWithABlankErrorMessageNamesTheRegex() {
        // given — a constraint migrated from a v1 validation regex carries an empty error message
        DataAttributeV2 definition = constrainedDefinition(AttributeContentType.STRING,
                new RegexpAttributeConstraint("", "", "^[0-9]{6}$"));

        // when
        List<ValidationError> errors = AttributeDefinitionUtils
                .validateConstraints(definition, List.of(new StringAttributeContentV2("abc")));

        // then
        Assertions
                .assertEquals(List.of("Value abc of attribute Constrained doesn't match regex ^[0-9]{6}$"),
                        errors.stream().map(ValidationError::getErrorDescription).toList());
    }

    @Test
    void rangeViolationReportsTheDefinitionsErrorMessage() {
        // given
        RangeAttributeConstraintData range = new RangeAttributeConstraintData();
        range.setFrom(1);
        DataAttributeV2 definition = constrainedDefinition(AttributeContentType.INTEGER,
                new RangeAttributeConstraint(null, "Page must be 1 or more", range));

        // when
        List<ValidationError> errors = AttributeDefinitionUtils
                .validateConstraints(definition, List.of(new IntegerAttributeContentV2(0)));

        // then
        Assertions
                .assertEquals(List.of("Page must be 1 or more"),
                        errors.stream().map(ValidationError::getErrorDescription).toList());
    }

    @Test
    void dateTimeViolationReportsTheDefinitionsErrorMessage() {
        // given
        DateTimeAttributeConstraintData window = new DateTimeAttributeConstraintData();
        window.setFrom(LocalDateTime.now().plusMinutes(5));
        DataAttributeV2 definition = constrainedDefinition(AttributeContentType.DATETIME,
                new DateTimeAttributeConstraint(null, "Start must be in the future", window));

        // when
        List<ValidationError> errors = AttributeDefinitionUtils
                .validateConstraints(definition, List.of(new DateTimeAttributeContentV2(ZonedDateTime.now())));

        // then
        Assertions
                .assertEquals(List.of("Start must be in the future"),
                        errors.stream().map(ValidationError::getErrorDescription).toList());
    }

    @Test
    void testValidateAttributes_IntegerRange() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";
        IntegerAttributeContentV2 attributeContent = new IntegerAttributeContentV2(1234);

        RangeAttributeConstraint constraint = new RangeAttributeConstraint();

        RangeAttributeConstraintData data = new RangeAttributeConstraintData();
        data.setFrom(100);
        data.setTo(2000);
        constraint.setData(data);

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.INTEGER);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setUuid(UUID.fromString(attributeId));
        attribute.setContent(List.of(attributeContent));
        validateAttributes(List.of(definition), List.of(attribute));
    }

    @Test
    void testValidateAttributes_IntegerRangeFail() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";
        IntegerAttributeContentV2 attributeContent = new IntegerAttributeContentV2(2001);

        RangeAttributeConstraint constraint = new RangeAttributeConstraint();

        RangeAttributeConstraintData data = new RangeAttributeConstraintData();
        data.setFrom(100);
        data.setTo(2000);
        constraint.setData(data);

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.INTEGER);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setUuid(UUID.fromString(attributeId));
        attribute.setContent(List.of(attributeContent));
        ValidationException exception = Assertions.assertThrows(ValidationException.class, () ->
        // tested method
        validateAttributes(List.of(definition), List.of(attribute)));

        Assertions.assertEquals(1, exception.getErrors().size());
    }

    @Test
    void testValidateAttributes_IntegerRangeTypeFail() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";
        StringAttributeContentV2 attributeContent = new StringAttributeContentV2("2001");

        RangeAttributeConstraint constraint = new RangeAttributeConstraint();

        RangeAttributeConstraintData data = new RangeAttributeConstraintData();
        data.setFrom(100);
        data.setTo(2000);
        constraint.setData(data);

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.STRING);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setUuid(UUID.fromString(attributeId));
        attribute.setContent(List.of(attributeContent));
        ValidationException exception = Assertions.assertThrows(ValidationException.class, () ->
        // tested method
        validateAttributes(List.of(definition), List.of(attribute)));

        Assertions.assertEquals(1, exception.getErrors().size());
    }

    @Test
    void testValidateAttributes_FloatRange() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";
        FloatAttributeContentV2 attributeContent = new FloatAttributeContentV2(121.34f);

        RangeAttributeConstraint constraint = new RangeAttributeConstraint();

        RangeAttributeConstraintData data = new RangeAttributeConstraintData();
        data.setFrom(100);
        data.setTo(2000);
        constraint.setData(data);

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.FLOAT);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setUuid(UUID.fromString(attributeId));
        attribute.setContent(List.of(attributeContent));
        validateAttributes(List.of(definition), List.of(attribute));
    }

    @Test
    void testValidateAttributes_FloatRangeFail() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";
        FloatAttributeContentV2 attributeContent = new FloatAttributeContentV2(20.01f);

        RangeAttributeConstraint constraint = new RangeAttributeConstraint();

        RangeAttributeConstraintData data = new RangeAttributeConstraintData();
        data.setFrom(100);
        data.setTo(2000);
        constraint.setData(data);

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.FLOAT);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setUuid(UUID.fromString(attributeId));
        attribute.setContent(List.of(attributeContent));
        ValidationException exception = Assertions.assertThrows(ValidationException.class, () ->
        // tested method
        validateAttributes(List.of(definition), List.of(attribute)));

        Assertions.assertEquals(1, exception.getErrors().size());
    }

    private static List<String> rangeErrors(AttributeContentType contentType, Integer from, Integer to,
            String errorMessage, BaseAttributeContentV2<?> content) {
        RangeAttributeConstraintData data = new RangeAttributeConstraintData();
        data.setFrom(from);
        data.setTo(to);
        return rangeErrors(contentType, data, errorMessage, List.of(content));
    }

    private static List<String> rangeErrors(AttributeContentType contentType, RangeAttributeConstraintData data,
            String errorMessage, List<BaseAttributeContentV2<?>> contents) {
        RangeAttributeConstraint constraint = new RangeAttributeConstraint();
        constraint.setData(data);
        constraint.setErrorMessage(errorMessage);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setLabel("Parallel executions");
        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName("parallelExecutions");
        definition.setType(AttributeType.DATA);
        definition.setContentType(contentType);
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));

        return AttributeDefinitionUtils
                .validateConstraints(definition, contents)
                .stream()
                .map(ValidationError::getErrorDescription)
                .toList();
    }

    @ParameterizedTest
    @MethodSource("valuesOnABound")
    void acceptsValue_whenItEqualsABound(AttributeContentType contentType, BaseAttributeContentV2<?> valueOnABound) {
        // given — a range from 1 to 100

        // when
        List<String> errors = rangeErrors(contentType, 1, 100, null, valueOnABound);

        // then
        Assertions.assertEquals(List.of(), errors);
    }

    private static Stream<Arguments> valuesOnABound() {
        return Stream
                .of(Arguments.of(AttributeContentType.INTEGER, new IntegerAttributeContentV2(1)),
                        Arguments.of(AttributeContentType.INTEGER, new IntegerAttributeContentV2(100)),
                        Arguments.of(AttributeContentType.FLOAT, new FloatAttributeContentV2(1f)),
                        Arguments.of(AttributeContentType.FLOAT, new FloatAttributeContentV2(100f)));
    }

    @ParameterizedTest
    @MethodSource("valuesOutsideTheRange")
    void statesBothBounds_whenValueIsOutsideTheRange(AttributeContentType contentType,
            BaseAttributeContentV2<?> valueOutsideTheRange, String expectedMessage) {
        // given — a range from 1 to 100

        // when
        List<String> errors = rangeErrors(contentType, 1, 100, null, valueOutsideTheRange);

        // then
        Assertions.assertEquals(List.of(expectedMessage), errors);
    }

    private static Stream<Arguments> valuesOutsideTheRange() {
        return Stream
                .of(Arguments
                        .of(AttributeContentType.INTEGER, new IntegerAttributeContentV2(101),
                                "Value 101 of attribute Parallel executions must be between 1 and 100"),
                        Arguments
                                .of(AttributeContentType.INTEGER, new IntegerAttributeContentV2(0),
                                        "Value 0 of attribute Parallel executions must be between 1 and 100"),
                        Arguments
                                .of(AttributeContentType.FLOAT, new FloatAttributeContentV2(100.5f),
                                        "Value 100.5 of attribute Parallel executions must be between 1 and 100"));
    }

    @Test
    void statesLowerBound_whenRangeHasNoUpperBound() {
        // given
        IntegerAttributeContentV2 belowTheLowerBound = new IntegerAttributeContentV2(0);

        // when
        List<String> errors = rangeErrors(AttributeContentType.INTEGER, 1, null, null, belowTheLowerBound);

        // then
        Assertions.assertEquals(List.of("Value 0 of attribute Parallel executions must be at least 1"), errors);
    }

    @Test
    void statesUpperBound_whenRangeHasNoLowerBound() {
        // given
        IntegerAttributeContentV2 aboveTheUpperBound = new IntegerAttributeContentV2(101);

        // when
        List<String> errors = rangeErrors(AttributeContentType.INTEGER, null, 100, null, aboveTheUpperBound);

        // then
        Assertions.assertEquals(List.of("Value 101 of attribute Parallel executions must be at most 100"), errors);
    }

    @Test
    void statesBothBounds_whenErrorMessageIsBlank() {
        // given
        String blankErrorMessage = " ";

        // when
        List<String> errors = rangeErrors(AttributeContentType.INTEGER, 1, 100, blankErrorMessage,
                new IntegerAttributeContentV2(101));

        // then
        Assertions
                .assertEquals(List.of("Value 101 of attribute Parallel executions must be between 1 and 100"), errors);
    }

    @ParameterizedTest
    @EnumSource(value = AttributeContentType.class, names = {"INTEGER", "FLOAT"})
    void refusesNothing_whenRangeHasNoBounds(AttributeContentType contentType) {
        // given
        RangeAttributeConstraintData noBounds = new RangeAttributeConstraintData();
        List<BaseAttributeContentV2<?>> contentOfAnotherNumberType = List
                .of(new BaseAttributeContentV2<Double>(null, 1.5d));

        // when
        List<String> errors = rangeErrors(contentType, noBounds, null, contentOfAnotherNumberType);

        // then
        Assertions.assertEquals(List.of(), errors);
    }

    @ParameterizedTest
    @EnumSource(value = AttributeContentType.class, names = {"INTEGER", "FLOAT"})
    void refusesNothing_whenRangeHasNoDataAndNoContent(AttributeContentType contentType) {
        // given — a range constraint without data, and no content to check

        // when
        List<String> errors = rangeErrors(contentType, null, null, List.of());

        // then
        Assertions.assertEquals(List.of(), errors);
    }

    @Test
    void testValidateAttributes_DateTime() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";
        DateTimeAttributeContentV2 attributeContent = new DateTimeAttributeContentV2(ZonedDateTime.now());

        DateTimeAttributeConstraint constraint = new DateTimeAttributeConstraint();

        DateTimeAttributeConstraintData data = new DateTimeAttributeConstraintData();
        data.setFrom(LocalDateTime.now().minusMinutes(10));
        data.setTo(LocalDateTime.now().plusMinutes(10));
        constraint.setData(data);

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.DATETIME);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setUuid(UUID.fromString(attributeId));
        attribute.setContent(List.of(attributeContent));
        validateAttributes(List.of(definition), List.of(attribute));
    }

    @Test
    void testValidateAttributes_DateTimeFailure() {
        String attributeName = "testAttribute1";
        String attributeId = "9379ca2c-aa51-42c8-8afd-2a2d16c99c57";
        DateTimeAttributeContentV2 attributeContent = new DateTimeAttributeContentV2(ZonedDateTime.now());

        DateTimeAttributeConstraint constraint = new DateTimeAttributeConstraint();

        DateTimeAttributeConstraintData data = new DateTimeAttributeConstraintData();
        data.setFrom(LocalDateTime.now().plusMinutes(5));
        data.setTo(LocalDateTime.now().plusMinutes(10));
        constraint.setData(data);

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setUuid(attributeId);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.DATETIME);

        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setUuid(UUID.fromString(attributeId));
        attribute.setContent(List.of(attributeContent));
        ValidationException exception = Assertions.assertThrows(ValidationException.class, () ->
        // tested method
        validateAttributes(List.of(definition), List.of(attribute)));

        Assertions.assertEquals(1, exception.getErrors().size());
    }

    @Test
    void testValidateAttributes_credentialMap() {
        String attributeName = "testAttribute1";

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.CREDENTIAL);

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);

        CredentialAttributeContentData credential = new CredentialAttributeContentData();
        credential.setName("testName");
        credential.setUuid("testUuid");

        CredentialAttributeContentV2 credentialContent = new CredentialAttributeContentV2("Test Credential",
                credential);

        attribute.setContent(List.of(credentialContent));

        validateAttributes(List.of(definition), List.of(attribute));
    }

    @Test
    void testValidateAttributes_credentialDto() {
        String attributeName = "testAttribute1";

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.CREDENTIAL);

        CredentialAttributeContentV2 credentialContent = new CredentialAttributeContentV2(attributeName,
                new CredentialAttributeContentData());

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setContent(List.of(credentialContent));

        validateAttributes(List.of(definition), List.of(attribute));
    }

    @Test
    void testValidateAttributes_credentialWithNestedProviderAttributes() {
        // Mirrors what core injects before forwarding to a connector: the credential content
        // carries the full credential, including its provider attributes as nested DataAttributeV2.
        String attributeName = "credential";

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.CREDENTIAL);

        DataAttributeV2 keyStoreType = new DataAttributeV2();
        keyStoreType.setName("keyStoreType");
        keyStoreType.setType(AttributeType.DATA);
        keyStoreType.setContentType(AttributeContentType.STRING);
        keyStoreType.setContent(List.of(new StringAttributeContentV2("PKCS12")));

        DataAttributeV2 keyStorePassword = new DataAttributeV2();
        keyStorePassword.setName("keyStorePassword");
        keyStorePassword.setType(AttributeType.DATA);
        keyStorePassword.setContentType(AttributeContentType.SECRET);
        SecretAttributeContentData secret = new SecretAttributeContentData();
        secret.setSecret("s3cr3t");
        keyStorePassword.setContent(List.of(new SecretAttributeContentV2("pwd", secret)));

        CredentialAttributeContentData credential = new CredentialAttributeContentData();
        credential.setUuid("3ca21efc-75cc-42f0-b250-47fc722ec3f7");
        credential.setName("ewgwefe");
        credential.setKind("SoftKeyStore");
        credential.setAttributes(List.of(keyStoreType, keyStorePassword));

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setContent(List.of(new CredentialAttributeContentV2("ewgwefe", credential)));

        validateAttributes(List.of(definition), List.of(attribute));
    }

    @Test
    void testValidateAttributes_credentialFail() {
        String attributeName = "testAttribute1";

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.CREDENTIAL);

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(attributeName);
        attribute.setContent(List.of(new IntegerAttributeContentV2(123))); // cause or failure
        ValidationException exception = Assertions.assertThrows(ValidationException.class, () ->
        // tested method
        validateAttributes(List.of(definition), List.of(attribute)));

        Assertions.assertEquals(1, exception.getErrors().size());
    }

    @Test
    void testValidateAttributes_unknownAttribute() {
        String attributeName = "testAttribute1";

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName(attributeName);
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.STRING);

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName("unknown-attribute"); // cause or failure
        attribute.setContent(List.of(new StringAttributeContentV2("123")));

        Assertions.assertDoesNotThrow(() -> validateAttributes(List.of(definition), List.of(attribute)));
    }

    @Test
    void testValidateAttributeCallback_success() {
        Set<AttributeCallbackMapping> mappings = new HashSet<>();
        mappings
                .add(new AttributeCallbackMapping("credentialKind", AttributeValueTarget.PATH_VARIABLE,
                        "softKeyStore"));

        AttributeCallback callback = new AttributeCallback();
        callback.setCallbackContext("v1/test");
        callback.setCallbackMethod("GET");
        callback.setMappings(mappings);

        RequestAttributeCallback callbackRequest = new RequestAttributeCallback();
        callbackRequest.setPathVariable(Map.ofEntries(Map.entry("credentialKind", "softKeyStore")));

        validateCallback(callback, callbackRequest, false); // should not throw exception

        callback.setCallbackContext(null);
        callback.setCallbackMethod(null);

        Assertions.assertThrows(ValidationException.class, () -> validateCallback(callback, callbackRequest, false));
        validateCallback(callback, callbackRequest, true);
    }

    @Test
    void testValidateAttributeCallback_fail() {
        Set<AttributeCallbackMapping> mappings = new HashSet<>();
        mappings
                .add(new AttributeCallbackMapping("credentialKind", AttributeValueTarget.PATH_VARIABLE,
                        "softKeyStore"));
        mappings
                .add(new AttributeCallbackMapping("fromAttribute", AttributeType.DATA, AttributeContentType.CREDENTIAL,
                        "toQueryParam", Collections.singleton(AttributeValueTarget.REQUEST_PARAMETER)));
        mappings.add(new AttributeCallbackMapping("fromAttribute", "toBodyKey", AttributeValueTarget.BODY));

        AttributeCallback callback = new AttributeCallback();
        callback.setCallbackContext("core/getCredentials");
        callback.setCallbackMethod("GET");
        callback.setMappings(mappings);

        RequestAttributeCallback callbackRequest = new RequestAttributeCallback();
        callbackRequest.setPathVariable(Map.ofEntries(Map.entry("credentialKind", "softKeyStore")));
        callbackRequest.setRequestParameter(Map.ofEntries(Map.entry("toQueryParam", 1234)));

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validateCallback(callback, callbackRequest, false));

        Assertions.assertNotNull(exception.getErrors());
        Assertions.assertFalse(exception.getErrors().isEmpty());
        Assertions.assertEquals(2, exception.getErrors().size());
    }

    @Test
    void testGetAttributeJsonContent_success() {
        String attrData = """
                [
                  {
                    "name": "testJsonAttribute",
                    "content": [
                      {
                        "reference": "Item",
                        "data": {
                          "customField": 1234,
                          "exists": true,
                          "name": "testingName"
                        },
                        "contentType": "object"
                      }
                    ],
                    "type": "data",
                    "version": 2
                  }
                ]
                """;

        List<BaseAttribute> attrs = deserialize(attrData, BaseAttribute.class);

        ObjectAttributeContentV2 data = getAttributeContent("testJsonAttribute", attrs, ObjectAttributeContentV2.class)
                .get(0);

        Assertions.assertEquals("Item", data.getReference());
    }

    @Test
    void testGetAttributeStringContent_success() {
        String attrData = """
                [
                  {
                    "name": "testJsonAttribute",
                    "content": [
                      {
                        "data": "Item",
                        "contentType": "string"
                      }
                    ],
                    "type": "data",
                    "version": 2
                  }
                ]
                """;

        List<BaseAttribute> attrs = deserialize(attrData, BaseAttribute.class);

        StringAttributeContentV2 data = getAttributeContent("testJsonAttribute", attrs, StringAttributeContentV2.class)
                .get(0);

        Assertions.assertEquals("Item", data.getData());
    }

    @Test
    void testGetAttributeIntegerContent_success() {
        String attrData = """
                [
                  {
                    "name": "testJsonAttribute",
                    "content": [{
                      "data": 1234,
                      "contentType": "integer"
                    }],
                     "type": "data",
                    "version": 2
                  }
                ]
                """;

        List<BaseAttribute> attrs = deserialize(attrData, BaseAttribute.class);

        IntegerAttributeContentV2 data = getAttributeContent("testJsonAttribute", attrs,
                IntegerAttributeContentV2.class).get(0);

        Assertions.assertEquals(1234, data.getData());
    }

    @Test
    void testGetAttributeDateTimeContent_success() {
        String attrData = """
                [
                  {
                    "name": "testJsonAttribute",
                    "content": [{
                      "data": "2011-12-03T10:15:30+01:00",
                      "contentType": "datetime"
                    }],
                     "type": "data",
                    "version": 2
                  }
                ]
                """;

        List<BaseAttribute> attrs = deserialize(attrData, BaseAttribute.class);

        DateTimeAttributeContentV2 data = getAttributeContent("testJsonAttribute", attrs,
                DateTimeAttributeContentV2.class).get(0);

        String dateInString = "2011-12-03T10:15:30+01:00";
        ZonedDateTime date = ZonedDateTime.parse(dateInString, DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        Assertions.assertEquals(date, data.getData());
    }

    @Test
    void testGetAttributeDateContent_success() {
        String attrData = """
                [
                  {
                    "name": "testJsonAttribute",
                    "content": [{
                      "data": "2001-07-04",
                      "contentType": "date"
                    }],
                     "type": "data",
                    "version": 2
                  }
                ]
                """;

        List<BaseAttribute> attrs = deserialize(attrData, BaseAttribute.class);

        DateAttributeContentV2 data = getAttributeContent("testJsonAttribute", attrs, DateAttributeContentV2.class)
                .get(0);

        String dateInString = "2001-07-04";
        LocalDate localDate = LocalDate.parse(dateInString);

        Assertions.assertEquals(localDate, data.getData());
    }

    @Test
    void testGetAttributeTimeContent_success() {
        String attrData = """
                [
                  {
                    "name": "testJsonAttribute",
                    "content": [{
                      "data": "12:14:25",
                      "contentType": "time"
                    }],
                    "type": "data",
                    "version": 2
                  }
                ]
                """;

        List<BaseAttribute> attrs = deserialize(attrData, BaseAttribute.class);

        TimeAttributeContentV2 data = getAttributeContent("testJsonAttribute", attrs, TimeAttributeContentV2.class)
                .get(0);

        String dateInString = "12:14:25";
        LocalTime localTime = LocalTime.parse(dateInString);

        Assertions.assertEquals(localTime, data.getData());
    }

    @Test
    void testGetStringAttributeContentValue_success() {
        String attrData = """
                [
                  {
                    "name": "testStringAttribute",
                    "content": [{
                      "data": "Test String Value",
                      "contentType": "string"
                    }],
                     "type": "data",
                    "version": 2
                  }
                ]
                """;

        List<BaseAttribute> attrs = deserialize(attrData, BaseAttribute.class);

        String value = getAttributeContentValue("testStringAttribute", attrs, StringAttributeContentV2.class)
                .get(0)
                .getData();

        Assertions.assertNotNull(value);
        Assertions.assertEquals("Test String Value", value);
    }

    @Test
    void testGetFileAttributeContentValue_success() {
        String attrData = """
                [
                  {
                    "name": "testFileAttribute",
                    "content": [{
                      "data": {"content":"Test File Value"},
                      "contentType": "file"
                    }],
                     "type": "data",
                    "version": 2
                  }
                ]
                """;

        List<BaseAttribute> attrs = deserialize(attrData, BaseAttribute.class);

        String value = getAttributeContentValue("testFileAttribute", attrs, FileAttributeContentV2.class)
                .get(0)
                .getData()
                .getContent();

        Assertions.assertNotNull(value);
        Assertions.assertEquals("Test File Value", value);
    }

    @Test
    void testGetCredentialAttributeContent_success() {
        String attrData = """
                [
                  {
                    "name": "testCredentialAttribute",
                    "content": [
                      {
                        "reference": "Test Credential Value",
                        "data": {
                          "uuid": "9379ca2c-aa51-42c8-8afd-2a2d16c99c57",
                          "name": "Test Credential"
                        },
                        "contentType": "object"
                      }
                    ],
                    "type": "data",
                    "version": 2
                  }
                ]
                """;

        List<BaseAttribute> attrs = deserialize(attrData, BaseAttribute.class);

        NameAndUuidDto data = getObjectAttributeContentData("testCredentialAttribute", attrs, NameAndUuidDto.class)
                .get(0);

        Assertions.assertNotNull(data);
        Assertions.assertEquals(data.getClass(), NameAndUuidDto.class);
    }

    @Test
    void testGetAttributeContentAsListOfString_success() {
        String attrData = """
                [
                  {
                    "name": "testAttributeListString",
                    "type": "data",
                    "version": 2,
                    "content": [
                      {
                        "data": "string1",
                        "contentType": "string"
                      },
                      {
                        "data": "string2",
                        "contentType": "string"
                      },
                      {
                        "data": "string3",
                        "contentType": "string"
                      }
                    ]
                  }
                ]
                """;

        List<BaseAttribute> attrs = deserialize(attrData, BaseAttribute.class);

        List<String> listString = getAttributeContentValueList("testAttributeListString", attrs,
                BaseAttributeContentV2.class);

        Assertions.assertNotNull(listString);
        Assertions.assertEquals(3, listString.size());
    }

    @Test
    void testGetJsonAttributeContentAsListOfUuidAndName_success() {
        String attrData = """
                 [
                   {
                     "name": "testCredentialAttribute",
                     "content": [
                       {
                         "reference": "Test Credential Value 1",
                         "data": {
                           "uuid": "9379ca2c-aa51-42c8-8afd-2a2d16c99c57",
                           "name": "Test Credential 1"
                         },
                         "contentType": "object"
                       },
                       {
                         "reference": "Test Credential Value 2",
                         "data": {
                           "uuid": "696a354f-55d2-4507-b454-a5a7475a7932",
                           "name": "Test Credential 2"
                         },
                        "contentType": "object"
                       }
                     ],
                      "type": "data",
                    "version": 2
                   }
                 ]
                """;

        List<BaseAttribute> attrs = deserialize(attrData, BaseAttribute.class);

        List<String> listData = getObjectAttributeContentDataList("testCredentialAttribute", attrs,
                NameAndUuidDto.class);

        Assertions.assertNotNull(listData);
        Assertions.assertEquals(2, listData.size());
    }

    @Test
    void testGetJsonAttributeConstraints_success() {
        String regExp = "^((([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])\\\\.){3}([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])|(([a-zA-Z0-9]|[a-zA-Z0-9][a-zA-Z0-9\\\\-]*[a-zA-Z0-9])\\\\.)*([A-Za-z0-9]|[A-Za-z0-9][A-Za-z0-9\\\\-]*[A-Za-z0-9]))$";

        String attrData = """
                [
                  {
                    "uuid": "93ca0ba2-3863-4ffa-a469-fd14ab3992bf",
                    "name": "address",
                    "type": "data",
                    "contentType": "string",
                    "properties": {
                       "label": "Test Credential Value 1",
                       "visible": true,
                       "required": true
                    },
                    "constraints": [
                      {
                       "type": "regExp",
                       "data": "%s"
                      }
                    ],
                    "content": [
                      {
                        "reference": "Test Credential Value 1",
                        "data": {
                          "uuid": "9379ca2c-aa51-42c8-8afd-2a2d16c99c57",
                          "name": "Test Credential 1"
                        },
                        "contentType": "object"
                      },
                      {
                        "reference": "Test Credential Value 2",
                        "data": {
                          "uuid": "696a354f-55d2-4507-b454-a5a7475a7932",
                          "name": "Test Credential 2"
                        },
                        "contentType": "object"
                      }
                    ]
                  }
                ]
                """.formatted(regExp);

        List<DataAttributeV2> attrs = deserialize(attrData, DataAttributeV2.class);
        Assertions.assertEquals(1, attrs.size());
        Assertions.assertEquals(1, attrs.get(0).getConstraints().size());
        Assertions.assertEquals(AttributeConstraintType.REGEXP, attrs.get(0).getConstraints().get(0).getType());
    }

    @Test
    void testGetClientAttributes_responseAttributeV2_returnsConvertedRequestAttributes() {
        UUID uuid = UUID.randomUUID();
        ResponseAttributeV2 attr = new ResponseAttributeV2();
        attr.setUuid(uuid);
        attr.setName("username");
        attr.setContentType(AttributeContentType.STRING);
        attr.setContent(List.of(new StringAttributeContentV2("admin")));

        List<RequestAttribute> result = AttributeDefinitionUtils.getClientAttributes(List.of(attr));

        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("username", result.get(0).getName());
        Assertions.assertEquals(uuid, result.get(0).getUuid());
    }

    @Test
    void testGetClientAttributes_multipleResponseAttributes_allConverted() {
        ResponseAttributeV2 attr1 = new ResponseAttributeV2();
        attr1.setUuid(UUID.randomUUID());
        attr1.setName("username");
        attr1.setContentType(AttributeContentType.STRING);
        attr1.setContent(List.of(new StringAttributeContentV2("admin")));

        ResponseAttributeV2 attr2 = new ResponseAttributeV2();
        attr2.setUuid(UUID.randomUUID());
        attr2.setName("password");
        attr2.setContentType(AttributeContentType.SECRET);
        attr2.setContent(List.of(new SecretAttributeContentV2(null, new SecretAttributeContentData("secret"))));

        List<RequestAttribute> result = AttributeDefinitionUtils.getClientAttributes(List.of(attr1, attr2));

        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("username", result.get(0).getName());
        Assertions.assertEquals("password", result.get(1).getName());
    }

    @Test
    void testGetClientAttributes_emptyList_returnsEmpty() {
        List<RequestAttribute> result = AttributeDefinitionUtils.getClientAttributes(List.of());

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void testValidateAttributes_jsonSchemaPass() {
        DataAttributeV2 definition = jsonSchemaDefinition("{\"type\":\"object\",\"required\":[\"sequence\"]}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"sequence\":[{\"boolean\":true}]}");

        validateAttributes(List.of(definition), List.of(attribute));
    }

    @Test
    void testValidateAttributes_jsonSchemaFail_namesThePath() {
        DataAttributeV2 definition = jsonSchemaDefinition(
                "{\"type\":\"object\",\"properties\":{\"sequence\":{\"type\":\"array\",\"minItems\":2}},\"required\":[\"sequence\"]}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"sequence\":[{\"boolean\":true}]}");

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        Assertions.assertEquals(1, exception.getErrors().size());
        String message = exception.getErrors().get(0).getErrorDescription();
        Assertions.assertTrue(message.contains("JSON Schema constraint"), message);
        Assertions.assertTrue(message.contains("$.sequence"), message);
    }

    @Test
    void testValidateAttributes_jsonSchemaFail_reportsOnlyTheAuthorsErrorMessage() {
        // given — the value breaks two rules of the schema
        DataAttributeV2 definition = jsonSchemaDefinition("{\"type\":\"object\",\"required\":[\"a\",\"b\"]}");
        ((JsonSchemaAttributeConstraint) definition.getConstraints().get(0))
                .setErrorMessage("workers only on this profile");
        RequestAttributeV2 attribute = stringAttribute(definition, "{}");

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        // then
        Assertions
                .assertEquals(List.of("workers only on this profile"),
                        exception.getErrors().stream().map(ValidationError::getErrorDescription).toList());
    }

    @Test
    void testValidateAttributes_jsonSchemaPass_withTheAuthorsErrorMessage() {
        // given
        DataAttributeV2 definition = jsonSchemaDefinition("{\"type\":\"object\",\"required\":[\"a\"]}");
        ((JsonSchemaAttributeConstraint) definition.getConstraints().get(0))
                .setErrorMessage("workers only on this profile");
        var conformingValue = "{\"a\":1}";

        // when
        List<ValidationError> errors = AttributeDefinitionUtils
                .validateConstraints(definition, List.of(new StringAttributeContentV2(conformingValue)));

        // then
        Assertions.assertEquals(List.of(), errors);
    }

    @Test
    void testValidateAttributes_jsonSchemaRejectsNonJsonContent_withTheAuthorsErrorMessage() {
        // given
        DataAttributeV2 definition = jsonSchemaDefinition("{\"type\":\"object\"}");
        var authorsMessage = "workers only on this profile";
        ((JsonSchemaAttributeConstraint) definition.getConstraints().get(0)).setErrorMessage(authorsMessage);
        RequestAttributeV2 attribute = stringAttribute(definition, "MAYBAf8CAQA=");

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        // then
        Assertions
                .assertEquals(List.of(authorsMessage),
                        exception.getErrors().stream().map(ValidationError::getErrorDescription).toList());
    }

    @Test
    void testValidateAttributes_jsonSchemaRejectsNonJsonContent() {
        DataAttributeV2 definition = jsonSchemaDefinition("{\"type\":\"object\"}");
        RequestAttributeV2 attribute = stringAttribute(definition, "MAYBAf8CAQA=");

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        Assertions.assertTrue(exception.getErrors().get(0).getErrorDescription().contains("not well-formed JSON"));
    }

    @Test
    void testValidateAttributes_jsonSchemaRejectsMismatchedContentType() {
        DataAttributeV2 definition = jsonSchemaDefinition("{\"type\":\"object\"}");
        definition.setContentType(AttributeContentType.INTEGER);
        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(definition.getName());
        attribute.setUuid(UUID.fromString(definition.getUuid()));
        attribute.setContent(List.of(new IntegerAttributeContentV2(4)));

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        Assertions.assertTrue(exception.getErrors().get(0).getErrorDescription().contains("STRING and TEXT"));
    }

    @Test
    void testValidateAttributes_jsonSchemaWithBrokenSchemaDocumentDegradesToError() {
        DataAttributeV2 definition = jsonSchemaDefinition("this is not json");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        Assertions
                .assertTrue(exception.getErrors().get(0).getErrorDescription().contains("valid JSON Schema document"));
    }

    @Test
    void testValidateAttributes_jsonSchemaWithARemoteRefIsRejectedWithoutFetchingIt() {
        // A $ref target is fetched on first use; validating against one would let a constraint author make the
        // server issue a request of their choosing.
        DataAttributeV2 definition = jsonSchemaDefinition("{\"$ref\":\"http://169.254.169.254/latest/meta-data/\"}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        List<DataAttributeV2> definitions = List.of(definition);
        List<RequestAttribute> attributes = List.of(attribute);
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validateAttributes(definitions, attributes));

        Assertions
                .assertTrue(exception.getErrors().get(0).getErrorDescription().contains("valid JSON Schema document"));
    }

    @Test
    void testValidateAttributes_jsonSchemaWithALocalRefIsStillAccepted() {
        DataAttributeV2 definition = jsonSchemaDefinition(
                "{\"$defs\":{\"node\":{\"type\":\"object\"}},\"$ref\":\"#/$defs/node\"}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        Assertions.assertDoesNotThrow(() -> validateAttributes(List.of(definition), List.of(attribute)));
    }

    @Test
    void testValidateAttributes_jsonSchemaRejectsADeclaredOlderDialect() {
        // The factory default applies only when $schema is absent, so a declared draft-04 would be honoured — and
        // there prefixItems is an unknown keyword, so the author's constraint would silently enforce nothing.
        DataAttributeV2 definition = jsonSchemaDefinition(
                "{\"$schema\":\"http://json-schema.org/draft-04/schema#\"," + "\"type\":\"object\"}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        Assertions
                .assertTrue(exception.getErrors().get(0).getErrorDescription().contains("valid JSON Schema document"));
    }

    @Test
    void testValidateAttributes_jsonSchemaAcceptsTheDeclaredSupportedDialect() {
        DataAttributeV2 definition = jsonSchemaDefinition(
                "{\"$schema\":\"https://json-schema.org/draft/2020-12/schema\",\"type\":\"object\"}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        Assertions.assertDoesNotThrow(() -> validateAttributes(List.of(definition), List.of(attribute)));
    }

    @Test
    void testValidateAttributes_jsonSchemaRejectsTrailingContent() {
        // readTree stops at the first complete value, so trailing text would be silently discarded.
        DataAttributeV2 definition = jsonSchemaDefinition("{\"type\":\"object\"} and then some");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        Assertions
                .assertTrue(exception.getErrors().get(0).getErrorDescription().contains("valid JSON Schema document"));
    }

    @Test
    void testValidateAttributes_jsonSchemaRejectsTrailingContentInValue() {
        // Mirrors testValidateAttributes_jsonSchemaRejectsTrailingContent, but for the value being validated rather
        // than the schema document: readTree stops at the first complete value, so a schema-valid prefix followed by
        // trailing content would otherwise pass on the prefix alone while the full string reaches the connector.
        DataAttributeV2 definition = jsonSchemaDefinition("{\"type\":\"object\"}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1} and then some");

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        Assertions.assertTrue(exception.getErrors().get(0).getErrorDescription().contains("not well-formed JSON"));
    }

    @Test
    void testValidateAttributes_jsonSchemaOnNonRequiredAttributeWithNoContentDoesNotThrowNpe() {
        // A non-required attribute with no content reaches the constraint as contents == null. Content validation
        // already rejects it with a clean ValidationException; the constraint must not additionally NPE on top of
        // that by iterating a null list.
        JsonSchemaAttributeConstraint constraint = new JsonSchemaAttributeConstraint();
        constraint.setData("{\"type\":\"object\"}");
        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName("jsonAttribute");
        definition.setUuid("2f6c1b10-0000-4000-8000-000000000042");
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.STRING);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(false);
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));

        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(definition.getName());
        attribute.setUuid(UUID.fromString(definition.getUuid()));
        attribute.setContent(null);

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        Assertions.assertTrue(exception.getErrors().get(0).getErrorDescription().contains("wrong value"));
    }

    @Test
    void testValidateAttributes_jsonSchemaRejectsMalformedKeywords() {
        // getSchema compiles these without complaint, so the constraint would enforce nothing.
        DataAttributeV2 definition = jsonSchemaDefinition("{\"minItems\":\"x\"}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        Assertions
                .assertTrue(exception.getErrors().get(0).getErrorDescription().contains("valid JSON Schema document"));
    }

    @Test
    void testValidateAttributes_jsonSchemaAcceptsARefInsideInstanceData() {
        // const holds a literal value, so a member named $ref there is data and not a reference.
        DataAttributeV2 definition = jsonSchemaDefinition(
                "{\"properties\":{\"a\":{\"const\":{\"$ref\":\"https://example.invalid/x\"}}}}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        // The schema itself is accepted; the value simply does not match the const.
        Assertions
                .assertTrue(exception.getErrors().get(0).getErrorDescription().contains("violates"),
                        exception.getErrors().get(0).getErrorDescription());
    }

    @Test
    void testValidateAttributes_jsonSchemaNeverFetchesARemoteRef() throws Exception {
        // Asserting on elapsed time only infers that no fetch happened. Stand up a loopback endpoint, point a
        // $ref at it, and assert it is never contacted.
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        AtomicInteger hits = new AtomicInteger();
        server.createContext("/schema", exchange -> {
            hits.incrementAndGet();
            byte[] body = "{\"type\":\"object\"}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        try {
            String ref = "http://%s:%d/schema"
                    .formatted(server.getAddress().getAddress().getHostAddress(), server.getAddress().getPort());
            DataAttributeV2 definition = jsonSchemaDefinition("{\"$ref\":\"" + ref + "\"}");
            RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

            ValidationException exception = Assertions
                    .assertThrows(ValidationException.class,
                            () -> validateAttributes(List.of(definition), List.of(attribute)));

            Assertions
                    .assertTrue(
                            exception.getErrors().get(0).getErrorDescription().contains("valid JSON Schema document"));
            Assertions.assertEquals(0, hits.get(), "the referenced endpoint must never be contacted");
        } finally {
            server.stop(0);
        }
    }

    @Test
    void testValidateAttributes_jsonSchemaAcceptsARefUnderAnUnknownKeyword() {
        // Draft 2020-12 permits unknown keywords as annotations, so a member named $ref inside one is a
        // literal. Only subschema-valued keywords are walked.
        DataAttributeV2 definition = jsonSchemaDefinition(
                "{\"type\":\"object\",\"x-ui\":{\"$ref\":\"https://example.invalid/x\"}}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        Assertions.assertDoesNotThrow(() -> validateAttributes(List.of(definition), List.of(attribute)));
    }

    @Test
    void testValidateAttributes_jsonSchemaStillRejectsARemoteRefInsideASubschema() {
        DataAttributeV2 definition = jsonSchemaDefinition(
                "{\"properties\":{\"a\":{\"$ref\":\"https://example.invalid/x\"}}}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        Assertions
                .assertTrue(exception.getErrors().get(0).getErrorDescription().contains("valid JSON Schema document"));
    }

    @Test
    void testValidateConstraints_jsonSchemaReportsUnsupportedTypeWhenContentTypeIsNull() {
        // contentType is nullable on the definition and validateConstraints is public, so equals() on it threw
        // where this should report an unsupported type. (Through validateAttributes a null content type is
        // already fatal further upstream, for reasons unrelated to this constraint.)
        DataAttributeV2 definition = jsonSchemaDefinition("{\"type\":\"object\"}");
        definition.setContentType(null);

        List<ValidationError> errors = AttributeDefinitionUtils
                .validateConstraints(definition, List.of(new StringAttributeContentV2("{\"a\":1}")));

        Assertions.assertEquals(1, errors.size());
        Assertions.assertTrue(errors.get(0).getErrorDescription().contains("STRING and TEXT"));
    }

    @Test
    void testValidateAttributes_jsonSchemaAcceptsARefUnderTheDefinitionsAnnotation() {
        // Draft 2020-12 replaced definitions with $defs and treats it as an annotation, so a $ref inside one
        // is data rather than a reference.
        DataAttributeV2 definition = jsonSchemaDefinition(
                "{\"type\":\"object\",\"definitions\":{\"x\":{\"$ref\":\"https://example.invalid/x\"}}}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        Assertions.assertDoesNotThrow(() -> validateAttributes(List.of(definition), List.of(attribute)));
    }

    @Test
    void testValidateAttributes_jsonSchemaStillRejectsARemoteRefUnderDefs() {
        DataAttributeV2 definition = jsonSchemaDefinition(
                "{\"$defs\":{\"x\":{\"$ref\":\"https://example.invalid/x\"}}}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        Assertions
                .assertTrue(exception.getErrors().get(0).getErrorDescription().contains("valid JSON Schema document"));
    }

    @Test
    void testValidateAttributes_jsonSchemaAcceptsAnEmptyRefAndAnAbsoluteSelfReference() {
        // Draft 2020-12: "" is the document root, and an absolute reference matching the document's own $id
        // resolves inside it. Neither needs an external load.
        DataAttributeV2 emptyRef = jsonSchemaDefinition("{\"$defs\":{\"n\":{\"$ref\":\"\"}},\"type\":\"object\"}");
        Assertions
                .assertDoesNotThrow(
                        () -> validateAttributes(List.of(emptyRef), List.of(stringAttribute(emptyRef, "{\"a\":1}"))));

        DataAttributeV2 selfRef = jsonSchemaDefinition("{\"$id\":\"https://example.test/s\","
                + "\"$defs\":{\"n\":{\"type\":\"object\"}},\"$ref\":\"https://example.test/s#/$defs/n\"}");
        Assertions
                .assertDoesNotThrow(
                        () -> validateAttributes(List.of(selfRef), List.of(stringAttribute(selfRef, "{\"a\":1}"))));
    }

    @Test
    void testValidateAttributes_jsonSchemaStillRejectsAnAbsoluteRefToAnotherDocument() {
        DataAttributeV2 definition = jsonSchemaDefinition(
                "{\"$id\":\"https://example.test/s\",\"$ref\":\"https://elsewhere.invalid/other#/x\"}");
        RequestAttributeV2 attribute = stringAttribute(definition, "{\"a\":1}");

        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(List.of(definition), List.of(attribute)));

        Assertions
                .assertTrue(exception.getErrors().get(0).getErrorDescription().contains("valid JSON Schema document"));
    }

    @Test
    void validateAttributes_refusesAValueTheNonExtensibleListDoesNotOffer() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "A", "B", "C");
        RequestAttributeV2 attribute = stringAttribute(definition, "D");

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value D of attribute Closed list is not one of the offered options."),
                        exception.getErrors().stream().map(ValidationError::getErrorDescription).toList());
    }

    @Test
    void validateAttributes_acceptsAValueTheNonExtensibleListOffers() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "A", "B", "C");
        RequestAttributeV2 attribute = stringAttribute(definition, "B");

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_acceptsAnOfferedValueWithoutAReference() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING);
        definition.setContent(List.of(new StringAttributeContentV2("Revision", "revision")));
        RequestAttributeV2 attribute = attributeWithContent(definition,
                List.of(new StringAttributeContentV2(null, "revision")));

        // when
        List<String> logged = loggedWhile(() -> Assertions.assertDoesNotThrow(() -> validate(definition, attribute)));

        // then
        Assertions.assertEquals(List.of(), logged);
    }

    @Test
    void validateAttributes_acceptsAnOfferedValueUnderAnotherReferenceAndLogsOnlyTheAttribute() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING);
        definition.setContent(List.of(new StringAttributeContentV2("Revision", "revision")));
        RequestAttributeV2 attribute = attributeWithContent(definition,
                List.of(new StringAttributeContentV2("Old label", "revision")));

        // when
        List<String> logged = loggedWhile(() -> Assertions.assertDoesNotThrow(() -> validate(definition, attribute)));

        // then
        Assertions
                .assertEquals(List.of("Attribute 'closedList' carries an offered value under another reference"),
                        logged);
    }

    @Test
    void validateAttributes_refusesAValueThatOnlyBorrowsAnOfferedReference() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING);
        definition.setContent(List.of(new StringAttributeContentV2("Revision", "revision")));
        RequestAttributeV2 attribute = attributeWithContent(definition,
                List.of(new StringAttributeContentV2("Revision", "D")));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value D of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_refusesEachMultiSelectValueTheListDoesNotOffer() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "A", "B", "C");
        definition.getProperties().setMultiSelect(true);
        RequestAttributeV2 attribute = stringAttribute(definition, "A");
        attribute
                .setContent(List
                        .of(new StringAttributeContentV2("A"), new StringAttributeContentV2("D"),
                                new StringAttributeContentV2("E"), new StringAttributeContentV2("B")));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(
                        List
                                .of("Value D of attribute Closed list is not one of the offered options.",
                                        "Value E of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_reportsAMalformedValueInsteadOfComparingItsList() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "A", "B", "C");
        RequestAttributeV2 attribute = attributeWithContent(definition,
                List.of(new StringAttributeContentV2(null, null), new StringAttributeContentV2("D")));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions.assertEquals(List.of("Wrong value of Attribute Closed list DATA."), errorDescriptions(exception));
    }

    @Test
    void validateAttributes_skipsAListACallbackFills() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING);
        definition.setContent(null);
        RequestAttributeV2 attribute = stringAttribute(definition, "D");

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_acceptsAnyValueOfAnExtensibleList() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "A", "B", "C");
        definition.getProperties().setExtensibleList(true);
        RequestAttributeV2 attribute = stringAttribute(definition, "D");

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_treatsTheContentOfANonListAsADefaultValue() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "A");
        definition.getProperties().setList(false);
        RequestAttributeV2 attribute = stringAttribute(definition, "D");

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_refusesAV3ValueTheNonExtensibleListDoesNotOffer() {
        // given
        DataAttributeV3 definition = closedListDefinitionV3("A", "B");
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(definition.getUuid()),
                definition.getName(), AttributeContentType.STRING, List.of(new StringAttributeContentV3("D")));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value D of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_refusesAV3ValueWhenTheDefinitionValueNamesAnotherContentType() {
        // given
        DataAttributeV3 definition = closedListDefinitionV3();
        StringAttributeContentV3 definitionValue = new StringAttributeContentV3("B");
        definitionValue.setContentType(AttributeContentType.TEXT);
        definition.setContent(List.of(definitionValue));
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(definition.getUuid()),
                definition.getName(), AttributeContentType.STRING, List.of(new StringAttributeContentV3("B")));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value B of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_acceptsAV3ValueTheNonExtensibleListOffers() {
        // given
        DataAttributeV3 definition = closedListDefinitionV3("A", "B");
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(definition.getUuid()),
                definition.getName(), AttributeContentType.STRING, List.of(new StringAttributeContentV3("B")));

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_acceptsAV3ValueOfferedByAV2Definition() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "A", "B");
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(definition.getUuid()),
                definition.getName(), AttributeContentType.STRING, List.of(new StringAttributeContentV3("B")));

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_refusesAV3ValueAV2DefinitionDoesNotOffer() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "A", "B");
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(definition.getUuid()),
                definition.getName(), AttributeContentType.STRING, List.of(new StringAttributeContentV3("D")));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value D of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_refusesACustomAttributeValueTheNonExtensibleListDoesNotOffer() {
        // given
        CustomAttributeV3 definition = closedListCustomDefinition("A");
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(definition.getUuid()),
                definition.getName(), AttributeContentType.STRING, List.of(new StringAttributeContentV3("D")));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value D of attribute Custom list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_acceptsACustomAttributeValueTheNonExtensibleListOffers() {
        // given
        CustomAttributeV3 definition = closedListCustomDefinition("A");
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(definition.getUuid()),
                definition.getName(), AttributeContentType.STRING, List.of(new StringAttributeContentV3("A")));

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_refusesAV2CustomAttributeValueTheNonExtensibleListDoesNotOffer() {
        // given
        CustomAttributeV2 definition = closedListCustomDefinitionV2("A");
        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(definition.getName());
        attribute.setUuid(UUID.fromString(definition.getUuid()));
        attribute.setContent(List.of(new StringAttributeContentV2("D")));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value D of attribute Custom list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_acceptsAV2CustomAttributeValueTheNonExtensibleListOffers() {
        // given
        CustomAttributeV2 definition = closedListCustomDefinitionV2("A");
        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(definition.getName());
        attribute.setUuid(UUID.fromString(definition.getUuid()));
        attribute.setContent(List.of(new StringAttributeContentV2("A")));

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_reportsADefinitionValueThatCannotBeComparedWithoutTheCause() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.OBJECT);
        definition.setContent(List.of(new ObjectAttributeContentV2("first", new UnreadableValue())));
        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(definition.getName());
        attribute.setUuid(UUID.fromString(definition.getUuid()));
        attribute.setContent(List.of(new ObjectAttributeContentV2("first", new HashMap<>(Map.of("id", 1)))));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Values of attribute Closed list cannot be compared with the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_matchesAnObjectOptionBuiltAsAJavaObjectToTheSameValueSentAsJson() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.OBJECT);
        definition.setContent(List.of(new ObjectAttributeContentV2("first", new NameAndIdDto(1, "first"))));
        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(definition.getName());
        attribute.setUuid(UUID.fromString(definition.getUuid()));
        attribute
                .setContent(List
                        .of(new ObjectAttributeContentV2("first", new HashMap<>(Map.of("id", 1, "name", "first")))));

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_refusesAnObjectValueThatDiffersInOneField() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.OBJECT);
        definition.setContent(List.of(new ObjectAttributeContentV2("first", new NameAndIdDto(1, "first"))));
        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(definition.getName());
        attribute.setUuid(UUID.fromString(definition.getUuid()));
        attribute
                .setContent(List
                        .of(new ObjectAttributeContentV2("first", new HashMap<>(Map.of("id", 2, "name", "first")))));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_skipsAnEmptyListACallbackFills() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING);
        RequestAttributeV2 attribute = stringAttribute(definition, "D");

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_refusesADefinitionWithAnEmptyItemAmongItsValues() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING);
        definition.setContent(Arrays.asList(new StringAttributeContentV2("A"), null));
        RequestAttributeV2 attribute = stringAttribute(definition, "A");

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Values offered for attribute Closed list contain an empty item."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_skipsEncryptedOptionsWithoutADecryptor() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "masked");
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        RequestAttributeV2 attribute = stringAttribute(definition, "D");

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_refusesAValueOutsideTheDecryptedOptionsWithoutQuotingIt() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "masked");
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        RequestAttributeV2 attribute = stringAttribute(definition, "D");
        ProtectedDefinitionValuesDecryptor decryptor = d -> List.of(new StringAttributeContentV2("A"));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute, decryptor));

        // then
        Assertions
                .assertEquals(List.of("Value of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @ParameterizedTest
    @MethodSource("decryptedValuesThatOfferNothing")
    void validateAttributes_refusesAnEncryptedListWhoseValuesTheDecryptorLoses(List<AttributeContent> decryptedValues) {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "masked");
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        RequestAttributeV2 attribute = stringAttribute(definition, "D");
        ProtectedDefinitionValuesDecryptor decryptor = d -> decryptedValues;

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute, decryptor));

        // then
        Assertions
                .assertEquals(List.of("Options of attribute Closed list could not be decrypted."),
                        errorDescriptions(exception));
    }

    private static Stream<Arguments> decryptedValuesThatOfferNothing() {
        return Stream.of(Arguments.of((Object) null), Arguments.of(List.of()));
    }

    @Test
    void validateAttributes_refusesDecryptedValuesWithAnEmptyItem() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "masked");
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        RequestAttributeV2 attribute = stringAttribute(definition, "A");
        ProtectedDefinitionValuesDecryptor decryptor = d -> Arrays.asList(new StringAttributeContentV2("A"), null);

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute, decryptor));

        // then
        Assertions
                .assertEquals(List.of("Values offered for attribute Closed list contain an empty item."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_acceptsAValueAmongTheDecryptedOptions() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "masked");
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        RequestAttributeV2 attribute = stringAttribute(definition, "A");
        ProtectedDefinitionValuesDecryptor decryptor = d -> List.of(new StringAttributeContentV2("A"));

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute, decryptor));
    }

    @Test
    void validateAttributes_skipsAnEncryptedListACallbackFillsWithoutDecrypting() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING);
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        RequestAttributeV2 attribute = stringAttribute(definition, "D");
        ProtectedDefinitionValuesDecryptor decryptor = d -> {
            throw new AssertionError("a list a callback fills has nothing to decrypt");
        };

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute, decryptor));
    }

    @Test
    void validateAttributes_refusesAnEncryptedDefinitionWithAnEmptyItemEvenWhenItsDecryptedValuesHaveNone() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING);
        definition.setContent(Arrays.asList(new StringAttributeContentV2("masked"), null));
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        RequestAttributeV2 attribute = stringAttribute(definition, "A");
        ProtectedDefinitionValuesDecryptor decryptor = d -> List.of(new StringAttributeContentV2("A"));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute, decryptor));

        // then
        Assertions
                .assertEquals(List.of("Values offered for attribute Closed list contain an empty item."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_reportsOptionsThatCannotBeDecryptedWithoutTheCause() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "masked");
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        RequestAttributeV2 attribute = stringAttribute(definition, "A");
        ProtectedDefinitionValuesDecryptor decryptor = d -> {
            throw new IllegalStateException("bad key alias secret-kek-1");
        };

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute, decryptor));

        // then
        Assertions
                .assertEquals(List.of("Options of attribute Closed list could not be decrypted."),
                        exception.getErrors().stream().map(ValidationError::getErrorDescription).toList());
    }

    @Test
    void validateAttributes_doesNotQuoteARefusedSecret() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.SECRET);
        definition.setContent(List.of(new SecretAttributeContentV2("a", new SecretAttributeContentData("offered"))));
        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(definition.getName());
        attribute.setUuid(UUID.fromString(definition.getUuid()));
        attribute.setContent(List.of(new SecretAttributeContentV2("a", new SecretAttributeContentData("hunter2"))));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value of attribute Closed list is not one of the offered options."),
                        exception.getErrors().stream().map(ValidationError::getErrorDescription).toList());
    }

    @ParameterizedTest
    @MethodSource("definitionValuesThatChangeJavaTypeOnTheWire")
    void validateAttributes_acceptsADefinitionValueSentBackOverTheWire(AttributeContentType contentType,
            BaseAttributeContentV2<?> definitionValue) throws Exception {
        // given
        DataAttributeV2 definition = closedListDefinition(contentType);
        definition.setContent(List.of(definitionValue));
        RequestAttributeV2 attribute = sentBackOverTheWire(definition);

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    private static Stream<Arguments> definitionValuesThatChangeJavaTypeOnTheWire() {
        return Stream
                .of(Arguments.of(AttributeContentType.FLOAT, new FloatAttributeContentV2(1.1f)),
                        Arguments
                                .of(AttributeContentType.OBJECT,
                                        new ObjectAttributeContentV2("first", new HashMap<>(Map.of("id", 1L)))),
                        Arguments
                                .of(AttributeContentType.DATETIME, new DateTimeAttributeContentV2("noon",
                                        ZonedDateTime.parse("2024-01-01T12:00:00Z"))));
    }

    @Test
    void validateAttributes_refusesAValueSentOverTheWireThatTheListDoesNotOffer() throws Exception {
        // given
        DataAttributeV2 offered = closedListDefinition(AttributeContentType.FLOAT);
        offered.setContent(List.of(new FloatAttributeContentV2(1.2f)));
        RequestAttributeV2 attribute = sentBackOverTheWire(offered);
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.FLOAT);
        definition.setContent(List.of(new FloatAttributeContentV2("1.2", 1.1f)));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value 1.2 of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @ParameterizedTest
    @MethodSource("requestObjectsThatNestSensitiveData")
    void validateAttributes_doesNotQuoteARefusedObject(String requestItem) throws Exception {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.OBJECT);
        definition.setContent(List.of(new ObjectAttributeContentV2("first", new NameAndIdDto(1, "first"))));
        RequestAttribute attribute = requestFromJson(definition, "v2", requestItem);

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    private static Stream<Arguments> requestObjectsThatNestSensitiveData() {
        return Stream
                .of(Arguments.of("{\"data\":{\"secret\":\"hunter2\"}}"), Arguments
                        .of("{\"contentType\":\"file\",\"data\":{\"content\":\"c2VjcmV0\",\"fileName\":\"k.p12\"}}"));
    }

    @ParameterizedTest
    @MethodSource("requestObjectsThatNestSensitiveData")
    void validateAttributes_doesNotQuoteARefusedCodeBlock(String requestItem) throws Exception {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.CODEBLOCK);
        definition
                .setContent(List
                        .of(new CodeBlockAttributeContentV2("a",
                                new CodeBlockAttributeContentData(ProgrammingLanguageEnum.JSON, "b2ZmZXJlZA=="))));
        RequestAttribute attribute = requestFromJson(definition, "v2", requestItem);

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @ParameterizedTest
    @MethodSource("valuesOfAnotherJsonType")
    void validateAttributes_refusesAValueOfAnotherJsonType(BaseAttributeContentV2<?> offered,
            AttributeContentType contentType, String sentData, String reportedValue) throws Exception {
        // given
        DataAttributeV2 definition = closedListDefinition(contentType);
        definition.setContent(List.of(offered));
        RequestAttribute attribute = requestFromJson(definition, "v2", "{\"data\":" + sentData + "}");

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List
                        .of("Value " + reportedValue + " of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    private static Stream<Arguments> valuesOfAnotherJsonType() {
        BooleanAttributeContentV2 offeredTrue = new BooleanAttributeContentV2("yes", true);
        IntegerAttributeContentV2 offeredOne = new IntegerAttributeContentV2("one", 1);
        FloatAttributeContentV2 offeredFloat = new FloatAttributeContentV2(1.5f);
        StringAttributeContentV2 offeredText = new StringAttributeContentV2("42");
        return Stream
                .of(Arguments.of(offeredTrue, AttributeContentType.BOOLEAN, "2", "2"),
                        Arguments.of(offeredTrue, AttributeContentType.BOOLEAN, "\"true\"", "true"),
                        Arguments.of(offeredOne, AttributeContentType.INTEGER, "\"01\"", "01"),
                        Arguments.of(offeredFloat, AttributeContentType.FLOAT, "\"1.5\"", "1.5"),
                        Arguments.of(offeredText, AttributeContentType.STRING, "42", "42"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1.1", "1.10000001"})
    void validateAttributes_matchesAFloatAtFloatPrecision(String sentData) throws Exception {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.FLOAT);
        definition.setContent(List.of(new FloatAttributeContentV2(1.1f)));
        RequestAttribute attribute = requestFromJson(definition, "v2", "{\"data\":" + sentData + "}");

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_reportsOnlyTheListRefusal_whenARefusedNumberAlsoHasARange() throws Exception {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.INTEGER);
        definition.setContent(List.of(new IntegerAttributeContentV2("one", 1)));
        definition.setConstraints(List.of(rangeFromZeroTo(2)));
        RequestAttribute attribute = requestFromJson(definition, "v2", "{\"data\":1.9}");

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value 1.9 of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_checksTheRangeOfAnOfferedFloatReadFromJson() throws Exception {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.FLOAT);
        definition.setContent(List.of(new FloatAttributeContentV2(1.5f), new FloatAttributeContentV2(2.5f)));
        definition.setConstraints(List.of(rangeFromZeroTo(2)));
        RequestAttribute withinTheRange = requestFromJson(definition, "v2", "{\"data\":1.5}");
        RequestAttribute outsideTheRange = requestFromJson(definition, "v2", "{\"data\":2.5}");

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, outsideTheRange));

        // then
        Assertions.assertEquals(1, exception.getErrors().size());
        Assertions.assertTrue(errorDescriptions(exception).get(0).contains("2.5"));
        Assertions.assertDoesNotThrow(() -> validate(definition, withinTheRange));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void validateAttributes_namesTheAttribute_whenItsDefinitionHasNoLabel(String label) {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "PEM");
        definition.getProperties().setLabel(label);
        RequestAttributeV2 attribute = stringAttribute(definition, "bogus");

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value bogus of attribute closedList is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_doesNotQuoteARefusedEncryptedValueInAConstraintError() {
        // given
        DataAttributeV2 definition = encryptedListWithRegexp();
        RequestAttributeV2 attribute = stringAttribute(definition, "plain-secret");
        ProtectedDefinitionValuesDecryptor decryptor = d -> List.of(new StringAttributeContentV2("A"));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute, decryptor));

        // then
        Assertions
                .assertEquals(List.of("Value of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_doesNotQuoteAnEncryptedValueInAConstraintError_whenDecryptionFails() {
        // given
        DataAttributeV2 definition = encryptedListWithRegexp();
        RequestAttributeV2 attribute = stringAttribute(definition, "plain-secret");
        ProtectedDefinitionValuesDecryptor decryptor = d -> {
            throw new IllegalStateException("no key");
        };

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute, decryptor));

        // then
        Assertions
                .assertEquals(List.of("Options of attribute Closed list could not be decrypted."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_decryptsEachEncryptedDefinitionSeparately() {
        // given
        DataAttributeV2 first = closedListDefinition(AttributeContentType.STRING, "masked");
        first.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        DataAttributeV2 second = closedListDefinition(AttributeContentType.STRING, "masked");
        second.setName("secondList");
        second.getProperties().setLabel("Second list");
        second.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        Map<String, List<AttributeContent>> plaintext = Map
                .of("closedList", List.of(new StringAttributeContentV2("A")), "secondList",
                        List.of(new StringAttributeContentV2("B")));
        List<BaseAttribute> definitions = List.of(first, second);
        List<RequestAttribute> attributes = List.of(stringAttribute(first, "A"), stringAttribute(second, "A"));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class,
                        () -> validateAttributes(definitions, attributes, d -> plaintext.get(d.getName())));

        // then
        Assertions
                .assertEquals(List.of("Value of attribute Second list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_reportsAV3DefinitionValueThatCannotBeCompared_evenWhenAnotherMatches() {
        // given
        DataAttributeV3 definition = closedListDefinitionV3();
        definition.setContentType(AttributeContentType.OBJECT);
        definition
                .setContent(List
                        .of(new ObjectAttributeContentV3("first", new NameAndIdDto(1, "first")),
                                new ObjectAttributeContentV3("second", new UnreadableValue())));
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(definition.getUuid()),
                definition.getName(), AttributeContentType.OBJECT,
                List.of(new ObjectAttributeContentV3("first", new NameAndIdDto(1, "first"))));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Values of attribute Closed list cannot be compared with the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_acceptsAnyValueOfACustomAttributeThatIsNoClosedList() {
        // given
        CustomAttributeV3 plain = closedListCustomDefinition("A");
        plain.getProperties().setList(false);
        CustomAttributeV3 extensible = closedListCustomDefinition("A");
        extensible.getProperties().setExtensibleList(true);
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(plain.getUuid()), plain.getName(),
                AttributeContentType.STRING, List.of(new StringAttributeContentV3("D")));

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(plain, attribute));
        Assertions.assertDoesNotThrow(() -> validate(extensible, attribute));
    }

    @Test
    void validateAttributes_doesNotQuoteARefusedValueOfAnEncryptedCustomAttribute() {
        // given
        CustomAttributeV3 definition = closedListCustomDefinition("masked");
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(definition.getUuid()),
                definition.getName(), AttributeContentType.STRING, List.of(new StringAttributeContentV3("D")));
        ProtectedDefinitionValuesDecryptor decryptor = d -> List.of(new StringAttributeContentV3("A"));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute, decryptor));

        // then
        Assertions
                .assertEquals(List.of("Value of attribute Custom list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_doesNotQuoteARefusedValueWhoseItemAloneDeclaresAFile() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.CODEBLOCK);
        definition
                .setContent(List
                        .of(new CodeBlockAttributeContentV2("a",
                                new CodeBlockAttributeContentData(ProgrammingLanguageEnum.JSON, "b2ZmZXJlZA=="))));
        FileAttributeContentV3 fileItem = new FileAttributeContentV3("keystore", file("c2VjcmV0"));
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(definition.getUuid()),
                definition.getName(), AttributeContentType.CODEBLOCK, List.of(fileItem));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_doesNotQuoteARefusedFile() throws Exception {
        // given
        DataAttributeV2 offered = closedListDefinition(AttributeContentType.FILE);
        offered.setContent(List.of(new FileAttributeContentV2("keystore", file("c2VjcmV0LWtleXN0b3Jl"))));
        RequestAttributeV2 attribute = sentBackOverTheWire(offered);
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.FILE);
        definition.setContent(List.of(new FileAttributeContentV2("keystore", file("b2ZmZXJlZA=="))));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_refusesAFractionAgainstAnOfferedInteger() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.INTEGER);
        definition.setContent(List.of(new IntegerAttributeContentV2("one", 1)));
        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(definition.getName());
        attribute.setUuid(UUID.fromString(definition.getUuid()));
        attribute.setContent(List.of(new BaseAttributeContentV2<>("one", 1.9)));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value 1.9 of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_doesNotQuoteARefusedValueTheRequestDeclaresSecret() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "A");
        RequestAttributeV2 attribute = stringAttribute(definition, "hunter2");
        attribute.setContentType(AttributeContentType.SECRET);

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_doesNotDecryptForAnEmptyRequest() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "masked");
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        RequestAttributeV2 attribute = attributeWithContent(definition, List.of());

        // when / then
        Assertions
                .assertDoesNotThrow(() -> validate(definition, attribute,
                        AttributeDefinitionUtilsTest::decryptorThatMustNotBeCalled));
    }

    @Test
    void validateAttributes_doesNotDecryptForARequestWithoutContent() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "masked");
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        RequestAttributeV2 attribute = attributeWithContent(definition, null);

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute,
                        AttributeDefinitionUtilsTest::decryptorThatMustNotBeCalled));

        // then
        Assertions
                .assertEquals(List.of("Attribute Closed list of type DATA has wrong value."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_checksTheListOfAnAttributeAfterAnotherAttributeIsMalformed() {
        // given
        DataAttributeV2 malformedDefinition = closedListDefinition(AttributeContentType.STRING, "A");
        RequestAttributeV2 malformed = stringAttribute(malformedDefinition, "A");
        malformed.setContent(List.of(new StringAttributeContentV2(null, null)));
        DataAttributeV2 otherDefinition = closedListDefinition(AttributeContentType.STRING, "A");
        otherDefinition.setName("otherList");
        otherDefinition.setUuid("9379ca2c-aa51-42c8-8afd-2a2d16c99c59");
        otherDefinition.getProperties().setLabel("Other list");
        RequestAttributeV2 unoffered = stringAttribute(otherDefinition, "D");

        List<BaseAttribute> definitions = List.of(malformedDefinition, otherDefinition);
        List<RequestAttribute> attributes = List.of(malformed, unoffered);

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definitions, attributes));

        // then
        Assertions
                .assertEquals(
                        List
                                .of("Wrong value of Attribute Closed list DATA.",
                                        "Value D of attribute Other list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_doesNotQuoteARefusedCredential() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.CREDENTIAL);
        definition.setContent(List.of(new CredentialAttributeContentV2("a", credential("offered"))));
        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(definition.getName());
        attribute.setUuid(UUID.fromString(definition.getUuid()));
        attribute.setContent(List.of(new CredentialAttributeContentV2("a", credential("refused-credential"))));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List.of("Value of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @ParameterizedTest
    @MethodSource("dateAndTimeValuesThatAreNotText")
    void validateAttributes_refusesADateOrTimeValueThatIsNotText(AttributeContentType contentType,
            BaseAttributeContentV2<?> offered, Serializable sentData, String expectedError) {
        // given
        DataAttributeV2 definition = closedListDefinition(contentType);
        definition.setContent(List.of(offered));
        RequestAttributeV2 attribute = attributeWithContent(definition,
                List.of(new BaseAttributeContentV2<Serializable>(null, sentData)));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions.assertEquals(List.of(expectedError), errorDescriptions(exception));
    }

    @Test
    void validateAttributes_acceptsAnOfferedDateSentAsText() {
        // given
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.DATE);
        definition.setContent(List.of(new DateAttributeContentV2(LocalDate.of(2026, 2, 28))));
        RequestAttributeV2 attribute = attributeWithContent(definition,
                List.of(new BaseAttributeContentV2<String>(null, "2026-02-28")));

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_acceptsASignatureAlgorithmPublishedInAnotherCase() {
        // given
        DataAttributeV3 definition = SignatureAlgorithmAttribute
                .definition(List.of(SignatureAlgorithm.SHA256_WITH_RSA));
        definition.setContent(List.of(new StringAttributeContentV3("sha256withrsa")));
        RequestAttributeV3 attribute = SignatureAlgorithmAttribute.request(SignatureAlgorithm.SHA256_WITH_RSA);

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_acceptsAnEncryptionAlgorithmPublishedInAnotherCase() {
        // given
        DataAttributeV3 definition = EncryptionAlgorithmAttribute
                .definition(List.of(EncryptionAlgorithm.RSA_OAEP_SHA256));
        definition.setContent(List.of(new StringAttributeContentV3("rsa/ecb/oaepwithsha-256andmgf1padding")));
        RequestAttributeV3 attribute = EncryptionAlgorithmAttribute.request(EncryptionAlgorithm.RSA_OAEP_SHA256);

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute));
    }

    @Test
    void validateAttributes_refusesASignatureAlgorithmTheSelectorDoesNotOffer() {
        // given
        DataAttributeV3 definition = SignatureAlgorithmAttribute
                .definition(List.of(SignatureAlgorithm.SHA256_WITH_RSA));
        RequestAttributeV3 attribute = SignatureAlgorithmAttribute.request(SignatureAlgorithm.SHA256_WITH_RSA_PSS);

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(List
                        .of("Value SHA256withRSAandMGF1 of attribute Signature Algorithm is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_refusesAValueInAnotherCase_whenTheListIsNoAlgorithmSelector() {
        // given
        DataAttributeV3 definition = closedListDefinitionV3("sha256withrsa");
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(definition.getUuid()),
                definition.getName(), AttributeContentType.STRING,
                List.of(new StringAttributeContentV3("SHA256withRSA")));

        // when
        ValidationException exception = Assertions
                .assertThrows(ValidationException.class, () -> validate(definition, attribute));

        // then
        Assertions
                .assertEquals(
                        List.of("Value SHA256withRSA of attribute Closed list is not one of the offered options."),
                        errorDescriptions(exception));
    }

    @Test
    void validateAttributes_acceptsAnOfferedDateTime_whenTheDecryptorReturnsGenericV3Content() {
        // given
        ZonedDateTime offeredInstant = ZonedDateTime.parse("2026-02-28T12:00:00Z");
        DataAttributeV3 definition = closedListDefinitionV3("masked");
        definition.setContentType(AttributeContentType.DATETIME);
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        BaseAttributeContentV3<ZonedDateTime> decryptedOption = new BaseAttributeContentV3<>(null, offeredInstant);
        decryptedOption.setContentType(AttributeContentType.DATETIME);
        ProtectedDefinitionValuesDecryptor decryptor = d -> List.of(decryptedOption);
        RequestAttributeV3 attribute = new RequestAttributeV3(UUID.fromString(definition.getUuid()),
                definition.getName(), AttributeContentType.DATETIME,
                List.of(new DateTimeAttributeContentV3(offeredInstant)));

        // when / then
        Assertions.assertDoesNotThrow(() -> validate(definition, attribute, decryptor));
    }

    private static CredentialAttributeContentData credential(String name) {
        CredentialAttributeContentData credential = new CredentialAttributeContentData();
        credential.setName(name);
        credential.setUuid("2f6c1b10-0000-4000-8000-0000000000c1");
        return credential;
    }

    private static List<AttributeContent> decryptorThatMustNotBeCalled(BaseAttribute definition) {
        throw new AssertionError("a request without values has nothing to compare");
    }

    private static void validate(BaseAttribute definition, RequestAttribute attribute) throws ValidationException {
        validateAttributes(List.of(definition), List.of(attribute));
    }

    private static void validate(BaseAttribute definition, RequestAttribute attribute,
            ProtectedDefinitionValuesDecryptor decryptor) throws ValidationException {
        validateAttributes(List.of(definition), List.of(attribute), decryptor);
    }

    private static void validate(List<BaseAttribute> definitions, List<RequestAttribute> attributes)
            throws ValidationException {
        validateAttributes(definitions, attributes);
    }

    private static RequestAttributeV2 sentBackOverTheWire(DataAttributeV2 definition) throws Exception {
        String json = WIRE.writeValueAsString(Map.of("name", definition.getName(), "content", definition.getContent()));
        return WIRE.readValue(json, RequestAttributeV2.class);
    }

    private static FileAttributeContentData file(String base64Content) {
        FileAttributeContentData file = new FileAttributeContentData();
        file.setContent(base64Content);
        file.setFileName("keystore.p12");
        file.setMimeType("application/x-pkcs12");
        return file;
    }

    private static RequestAttribute requestFromJson(BaseAttribute definition, String version, String item)
            throws Exception {
        String json = "{\"version\":\"%s\",\"name\":\"%s\",\"content\":[%s]}"
                .formatted(version, definition.getName(), item);
        return WIRE.readValue(json, RequestAttribute.class);
    }

    private static RangeAttributeConstraint rangeFromZeroTo(int to) {
        RangeAttributeConstraintData bounds = new RangeAttributeConstraintData();
        bounds.setFrom(0);
        bounds.setTo(to);
        RangeAttributeConstraint constraint = new RangeAttributeConstraint();
        constraint.setData(bounds);
        return constraint;
    }

    private static DataAttributeV2 encryptedListWithRegexp() {
        DataAttributeV2 definition = closedListDefinition(AttributeContentType.STRING, "masked");
        definition.getProperties().setProtectionLevel(ProtectionLevel.ENCRYPTED);
        definition.setConstraints(List.of(new RegexpAttributeConstraint(null, null, "^[A-Z]$")));
        return definition;
    }

    private static List<String> loggedWhile(Runnable action) {
        Logger logger = (Logger) LoggerFactory.getLogger(AttributeDefinitionUtils.class);
        Level previousLevel = logger.getLevel();
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.setLevel(Level.DEBUG);
        logger.addAppender(appender);
        try {
            action.run();
            return appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
        } finally {
            logger.detachAppender(appender);
            logger.setLevel(previousLevel);
        }
    }

    private static List<String> errorDescriptions(ValidationException exception) {
        return exception.getErrors().stream().map(ValidationError::getErrorDescription).toList();
    }

    private static CustomAttributeV3 closedListCustomDefinition(String... values) {
        CustomAttributeV3 definition = new CustomAttributeV3();
        definition.setName("customList");
        definition.setUuid("9379ca2c-aa51-42c8-8afd-2a2d16c99c58");
        definition.setType(AttributeType.CUSTOM);
        definition.setContentType(AttributeContentType.STRING);
        CustomAttributeProperties properties = new CustomAttributeProperties();
        properties.setLabel("Custom list");
        properties.setList(true);
        definition.setProperties(properties);
        definition.setContent(Stream.of(values).map(StringAttributeContentV3::new).toList());
        return definition;
    }

    private static CustomAttributeV2 closedListCustomDefinitionV2(String... values) {
        CustomAttributeV2 definition = new CustomAttributeV2();
        definition.setName("customList");
        definition.setUuid("9379ca2c-aa51-42c8-8afd-2a2d16c99c58");
        definition.setType(AttributeType.CUSTOM);
        definition.setContentType(AttributeContentType.STRING);
        CustomAttributeProperties properties = new CustomAttributeProperties();
        properties.setLabel("Custom list");
        properties.setList(true);
        definition.setProperties(properties);
        definition.setContent(Stream.of(values).map(StringAttributeContentV2::new).toList());
        return definition;
    }

    /** A value Jackson cannot write, as a connector might build by mistake. */
    private static final class UnreadableValue implements Serializable {

        public String getValue() {
            throw new IllegalStateException("unreadable");
        }
    }

    private static DataAttributeV2 closedListDefinition(AttributeContentType contentType, String... options) {
        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName("closedList");
        definition.setUuid("9379ca2c-aa51-42c8-8afd-2a2d16c99c57");
        definition.setType(AttributeType.DATA);
        definition.setContentType(contentType);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setLabel("Closed list");
        properties.setList(true);
        definition.setProperties(properties);
        definition.setContent(Stream.of(options).map(StringAttributeContentV2::new).toList());
        return definition;
    }

    private static DataAttributeV3 closedListDefinitionV3(String... options) {
        DataAttributeV3 definition = new DataAttributeV3();
        definition.setName("closedList");
        definition.setUuid("9379ca2c-aa51-42c8-8afd-2a2d16c99c57");
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.STRING);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setLabel("Closed list");
        properties.setList(true);
        definition.setProperties(properties);
        definition.setContent(Stream.of(options).map(StringAttributeContentV3::new).toList());
        return definition;
    }

    private static Stream<Arguments> dateAndTimeValuesThatAreNotText() {
        DateAttributeContentV2 offeredDate = new DateAttributeContentV2(LocalDate.of(2026, 2, 28));
        TimeAttributeContentV2 offeredTime = new TimeAttributeContentV2(LocalTime.of(12, 30));
        String quoted = "Value 20512 of attribute Closed list is not one of the offered options.";
        String unquoted = "Value of attribute Closed list is not one of the offered options.";
        return Stream
                .of(Arguments.of(AttributeContentType.DATE, offeredDate, 20512, quoted), Arguments
                        .of(AttributeContentType.DATE, offeredDate, new ArrayList<>(List.of(2026, 2, 28)), unquoted),
                        Arguments
                                .of(AttributeContentType.TIME, offeredTime, new ArrayList<>(List.of(12, 30)),
                                        unquoted));
    }

    private static DataAttributeV2 jsonSchemaDefinition(String schemaDocument) {
        JsonSchemaAttributeConstraint constraint = new JsonSchemaAttributeConstraint();
        constraint.setData(schemaDocument);

        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName("jsonAttribute");
        definition.setUuid("2f6c1b10-0000-4000-8000-000000000042");
        definition.setType(AttributeType.DATA);
        definition.setContentType(AttributeContentType.STRING);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setRequired(true);
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));
        return definition;
    }

    private static RequestAttributeV2 attributeWithContent(DataAttributeV2 definition,
            List<BaseAttributeContentV2<?>> content) {
        return new RequestAttributeV2(UUID.fromString(definition.getUuid()), definition.getName(), null, content);
    }

    private static RequestAttributeV2 stringAttribute(DataAttributeV2 definition, String value) {
        RequestAttributeV2 attribute = new RequestAttributeV2();
        attribute.setName(definition.getName());
        attribute.setUuid(UUID.fromString(definition.getUuid()));
        attribute.setContent(List.of(new StringAttributeContentV2(value)));
        return attribute;
    }

    private static DataAttributeV2 constrainedDefinition(AttributeContentType contentType,
            BaseAttributeConstraint<?> constraint) {
        DataAttributeV2 definition = new DataAttributeV2();
        definition.setName("constrained");
        definition.setUuid("9379ca2c-aa51-42c8-8afd-2a2d16c99c57");
        definition.setType(AttributeType.DATA);
        definition.setContentType(contentType);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setLabel("Constrained");
        definition.setProperties(properties);
        definition.setConstraints(List.of(constraint));
        return definition;
    }
}
