package com.otilm.api.clients.signing.v2;

import com.otilm.api.interfaces.connector.signing.v2.ContentSigningController;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import java.lang.reflect.Method;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pins the routes both clients dial against the routes {@link ContentSigningController} declares. */
class ContentSigningPathsTest {

    @Test
    void theBasePathMatchesTheController() {
        RequestMapping mapping = ContentSigningController.class.getAnnotation(RequestMapping.class);
        assertNotNull(mapping, "missing @RequestMapping on ContentSigningController");
        assertEquals(mapping.value()[0], ContentSigningPaths.BASE);
    }

    /** Each controller method is named for the operation it serves, which is also that operation's wire code. */
    @Test
    void everyOperationRouteMatchesItsControllerMapping() {
        for (SignatureFormattingOperation operation : SignatureFormattingOperation.values()) {
            Method method = controllerMethod(operation.getCode());
            PostMapping mapping = method.getAnnotation(PostMapping.class);

            assertNotNull(mapping, "missing @PostMapping on " + method.getName());
            assertEquals(ContentSigningPaths.BASE + mapping.path()[0], ContentSigningPaths.operation(operation),
                    operation.name());
        }
    }

    @Test
    void routesUseTheWireCode() {
        assertEquals("/v2/signatureProvider/contentSigning/computeDtbs",
                ContentSigningPaths.operation(SignatureFormattingOperation.COMPUTE_DTBS));
    }

    @Test
    void theControllerDeclaresNoRouteTheEnumDoesNotName() {
        long postRoutes = Arrays
                .stream(ContentSigningController.class.getDeclaredMethods())
                .filter(m -> m.getAnnotation(PostMapping.class) != null)
                .count();

        assertEquals(SignatureFormattingOperation.values().length, postRoutes,
                "the controller posts to a route outside the enum codes");
        assertTrue(postRoutes > 0);
    }

    private static Method controllerMethod(String name) {
        return Arrays
                .stream(ContentSigningController.class.getDeclaredMethods())
                .filter(m -> m.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no controller method named " + name));
    }
}
