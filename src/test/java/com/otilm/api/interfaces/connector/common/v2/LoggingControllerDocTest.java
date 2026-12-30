package com.otilm.api.interfaces.connector.common.v2;

import com.otilm.api.model.client.connector.v2.LoggingLevelRequestDto;
import com.otilm.api.model.common.error.ProblemDetailExtended;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RequestBody;

import static com.otilm.api.testsupport.OpenApiProseAssertions.assertLanguageNeutral;
import static com.otilm.api.testsupport.OpenApiProseAssertions.assertNoJargon;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoggingControllerDocTest {

    @Test
    void documentsEveryOperation() {
        // given — LoggingController declares the logging endpoints

        // when
        Method[] methods = LoggingController.class.getDeclaredMethods();

        // then
        assertTrue(methods.length >= 3, "expected at least 3 endpoints, found " + methods.length);
        for (Method m : methods) {
            Operation op = m.getAnnotation(Operation.class);
            assertNotNull(op, "missing @Operation on " + m.getName());
            assertFalse(op.summary().isBlank(), "blank @Operation summary on " + m.getName());
            assertFalse(op.description().isBlank(), "blank @Operation description on " + m.getName());

            ApiResponses responses = m.getAnnotation(ApiResponses.class);
            assertNotNull(responses, "missing @ApiResponses on " + m.getName());
            boolean hasSuccess = Arrays.stream(responses.value()).anyMatch(r -> r.responseCode().startsWith("2"));
            assertTrue(hasSuccess, "no 2xx response documented on " + m.getName());
            for (ApiResponse r : responses.value()) {
                assertFalse(r.description().isBlank(), "blank response description on " + m.getName());
            }

            assertNoJargon(m.getName(), op.summary());
            assertNoJargon(m.getName(), op.description());
            assertLanguageNeutral(m.getName(), op.summary());
            assertLanguageNeutral(m.getName(), op.description());
        }
    }

    @Test
    void extendsCommonV2AuthBase() {
        // given — LoggingController inherits its authentication operations

        // when
        List<String> supers = Arrays.stream(LoggingController.class.getInterfaces()).map(Class::getName).toList();

        // then
        assertTrue(supers.contains("com.otilm.api.interfaces.connector.common.v2.AuthProtectedConnectorController"),
                "LoggingController must extend the common.v2 auth base, not the legacy one; found " + supers);
    }

    @Test
    void declaresRequestRefusalsOnlyOnTheChange() throws NoSuchMethodException {
        // given
        Method read = LoggingController.class.getMethod("getLoggingState");
        Method change = LoggingController.class.getMethod("setLoggingLevel", LoggingLevelRequestDto.class);
        Method reset = LoggingController.class.getMethod("resetLoggingLevel");

        // when
        List<String> readCodes = codes(read);
        List<String> changeCodes = codes(change);
        List<String> resetCodes = codes(reset);

        // then
        assertEquals(List.of("200"), readCodes);
        assertEquals(List.of("200", "400", "422"), changeCodes);
        assertEquals(List.of("200"), resetCodes);
    }

    @Test
    void describesRefusalsAsProblemDetails() throws NoSuchMethodException {
        // given
        Method change = LoggingController.class.getMethod("setLoggingLevel", LoggingLevelRequestDto.class);

        // when
        ApiResponse[] responses = change.getAnnotation(ApiResponses.class).value();

        // then
        for (ApiResponse response : responses) {
            if (!response.responseCode().equals("200")) {
                assertEquals("application/problem+json", response.content()[0].mediaType());
                assertEquals(ProblemDetailExtended.class, response.content()[0].schema().implementation());
            }
        }
    }

    @Test
    void validatesTheBodyOfTheChange() throws NoSuchMethodException {
        // given
        Method change = LoggingController.class.getMethod("setLoggingLevel", LoggingLevelRequestDto.class);

        // when
        Parameter body = change.getParameters()[0];

        // then
        assertNotNull(body.getAnnotation(Valid.class));
        assertNotNull(body.getAnnotation(RequestBody.class));
    }

    private static List<String> codes(Method method) {
        return Arrays.stream(method.getAnnotation(ApiResponses.class).value()).map(ApiResponse::responseCode).toList();
    }
}
