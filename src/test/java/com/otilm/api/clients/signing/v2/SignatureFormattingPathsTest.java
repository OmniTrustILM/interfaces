package com.otilm.api.clients.signing.v2;

import com.otilm.api.interfaces.connector.signing.v2.SignatureFormattingController;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignatureFormattingPathsTest {

    @Test
    void theBasePathMatchesTheController() {
        RequestMapping mapping = SignatureFormattingController.class.getAnnotation(RequestMapping.class);
        assertNotNull(mapping, "missing @RequestMapping on SignatureFormattingController");
        assertEquals(mapping.value()[0], SignatureFormattingPaths.BASE);
    }

    @Test
    void theDeclarationRouteMatchesTheController() {
        GetMapping mapping = controllerMethod("getFormattingDeclaration").getAnnotation(GetMapping.class);
        assertNotNull(mapping, "missing @GetMapping on getFormattingDeclaration");

        assertEquals(SignatureFormattingPaths.BASE + mapping.path()[0], SignatureFormattingPaths.DECLARATION);
    }

    @Test
    void everyAttributeRouteMatchesTheControllerTemplate() {
        GetMapping mapping = controllerMethod("listFormattingAttributes").getAnnotation(GetMapping.class);
        assertNotNull(mapping, "missing @GetMapping on listFormattingAttributes");

        for (SignatureFormattingOperation operation : SignatureFormattingOperation.values()) {
            String expected = SignatureFormattingPaths.BASE
                    + mapping.path()[0].replace("{operation}", operation.getCode());

            assertEquals(expected, SignatureFormattingPaths.attributesPath(operation), operation.name());
            assertEquals(expected + "?family=pades", SignatureFormattingPaths.attributes(operation, "pades"),
                    operation.name());
        }
    }

    @Test
    void theAttributeRouteRequiresTheFamilyQueryParameter() {
        RequestParam family = Arrays
                .stream(controllerMethod("listFormattingAttributes").getParameters())
                .map(p -> p.getAnnotation(RequestParam.class))
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow(() -> new AssertionError("listFormattingAttributes takes no query parameter"));

        assertEquals(SignatureFormattingPaths.FAMILY_PARAMETER, family.name());
        assertTrue(family.required());
    }

    @Test
    void routesUseTheWireCode() {
        assertEquals("/v2/signatureProvider/formatting/embedSignatureTimestamp/attributes?family=xades",
                SignatureFormattingPaths.attributes(SignatureFormattingOperation.EMBED_SIGNATURE_TIMESTAMP, "xades"));
    }

    @Test
    void theProfileRouteMatchesTheController() {
        PostMapping mapping = controllerMethod("validateFormattingProfile").getAnnotation(PostMapping.class);
        assertNotNull(mapping, "missing @PostMapping on validateFormattingProfile");

        assertEquals(SignatureFormattingPaths.BASE + "/validateProfile", SignatureFormattingPaths.VALIDATE_PROFILE);
        assertEquals(SignatureFormattingPaths.BASE + mapping.path()[0], SignatureFormattingPaths.VALIDATE_PROFILE);
    }

    private static Method controllerMethod(String name) {
        return Arrays
                .stream(SignatureFormattingController.class.getDeclaredMethods())
                .filter(m -> m.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no controller method named " + name));
    }
}
