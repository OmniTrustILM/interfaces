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

/**
 * Pins the routes both clients dial against the routes {@link ContentSigningController} declares. Several operations
 * share a Java signature, so a client addressing the wrong one would satisfy any test that only checked the response.
 */
class ContentSigningPathsTest {

    /** {@code /extendToLevel/status} and {@code /extendToLevel/cancel}, which carry no operation code of their own. */
    private static final int ENVELOPE_COMPANION_ROUTES = 2;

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

    /**
     * The extension's status and cancel routes are envelope companions rather than ladder operations, so they have no
     * enum code — but they are still routes both clients dial, so they are pinned here.
     */
    @Test
    void theEnvelopeCompanionsExtendTheExtensionRoute() {
        String extendToLevel = ContentSigningPaths.operation(SignatureFormattingOperation.EXTEND_TO_LEVEL);

        assertEquals(extendToLevel + "/status", ContentSigningPaths.EXTEND_TO_LEVEL_STATUS);
        assertEquals(extendToLevel + "/cancel", ContentSigningPaths.EXTEND_TO_LEVEL_CANCEL);

        assertEquals(ContentSigningPaths.EXTEND_TO_LEVEL_STATUS, companionRoute("getExtendToLevelStatus"));
        assertEquals(ContentSigningPaths.EXTEND_TO_LEVEL_CANCEL, companionRoute("cancelExtendToLevel"));
    }

    private static String companionRoute(String methodName) {
        PostMapping mapping = controllerMethod(methodName).getAnnotation(PostMapping.class);

        assertNotNull(mapping, "missing @PostMapping on " + methodName);
        return ContentSigningPaths.BASE + mapping.path()[0];
    }

    @Test
    void theControllerDeclaresNoRouteTheEnumDoesNotName() {
        long postRoutes = Arrays
                .stream(ContentSigningController.class.getDeclaredMethods())
                .filter(m -> m.getAnnotation(PostMapping.class) != null)
                .count();

        assertEquals(SignatureFormattingOperation.values().length + ENVELOPE_COMPANION_ROUTES, postRoutes,
                "the controller posts to a route outside the enum codes and the envelope companions");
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
