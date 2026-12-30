package com.otilm.api.interfaces.core.web;

import com.otilm.api.model.core.certificate.Asn1NodeDto;
import com.otilm.api.model.core.certificate.CertificateAsn1Dto;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.models.media.Schema;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import static com.otilm.api.testsupport.OpenApiSchemaTestSupport.openApi31Schemas;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class CertificateAsn1ContractTest {

    private static Method operation(Class<?> controller, String name) {
        return Arrays.stream(controller.getMethods()).filter(m -> m.getName().equals(name)).findFirst().orElseThrow();
    }

    @Test
    void theAsn1ViewIsReadPerCertificate() {
        Method operation = operation(CertificateController.class, "getCertificateAsn1");

        RequestMapping mapping = AnnotatedElementUtils.findMergedAnnotation(operation, RequestMapping.class);
        assertArrayEquals(new RequestMethod[]{RequestMethod.GET}, mapping.method());
        assertArrayEquals(new String[]{"/{uuid}/asn1"}, mapping.path());
        assertEquals(CertificateAsn1Dto.class, operation.getReturnType());
    }

    @Test
    void bothStructuresAreOptional() {
        Schema<?> schema = openApi31Schemas(CertificateAsn1Dto.class).get("CertificateAsn1Dto");

        assertNull(schema.getRequired());
        assertEquals(Set.of("certificate", "certificateRequest"), schema.getProperties().keySet());
    }

    @Test
    void anElementNeedsOnlyItsType_andHoldsElementsOfTheSameKind() {
        Schema<?> schema = openApi31Schemas(CertificateAsn1Dto.class).get("Asn1NodeDto");

        assertEquals(List.of("type"), schema.getRequired());
        assertEquals(Set.of("type", "name", "value", "hex", "children"), schema.getProperties().keySet());
        Schema<?> children = schema.getProperties().get("children");
        assertEquals("#/components/schemas/Asn1NodeDto", children.getItems().get$ref());
    }

    @Test
    void theContentStaysOutOfToString() {
        Asn1NodeDto node = new Asn1NodeDto();
        node.setValue("value-marker");
        CertificateAsn1Dto dto = new CertificateAsn1Dto();
        dto.setCertificate(node);

        assertFalse(node.toString().contains("value-marker"));
        assertFalse(dto.toString().contains("value-marker"));
    }

    @Test
    void anUnreadableCertificateIsAnsweredWithMessages() {
        ApiResponses responses = operation(CertificateController.class, "getCertificateAsn1")
                .getAnnotation(ApiResponses.class);

        ApiResponse refused = Arrays
                .stream(responses.value())
                .filter(r -> r.responseCode().equals("422"))
                .findFirst()
                .orElseThrow();
        assertEquals(String.class, refused.content()[0].array().schema().implementation());
    }
}
