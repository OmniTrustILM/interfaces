package com.otilm.api.interfaces.core.web;

import com.otilm.api.model.client.connector.v2.LoggingLevelRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import static com.otilm.api.testsupport.OpenApiProseAssertions.assertNoJargon;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoggingLevelControllerContractTest {

    @Test
    void pathsAreTheOnesTheConsoleCalls() {
        assertArrayEquals(new String[]{"/v1/settings/logging/levels"},
                LoggingLevelController.class.getAnnotation(RequestMapping.class).value());
        assertArrayEquals(new String[]{}, method("listLoggingLevels").getAnnotation(GetMapping.class).path());
        assertArrayEquals(new String[]{"/{componentId}"},
                method("setLoggingLevel").getAnnotation(PutMapping.class).path());
        assertArrayEquals(new String[]{"/{componentId}"},
                method("resetLoggingLevel").getAnnotation(DeleteMapping.class).path());
        assertArrayEquals(new String[]{}, method("setAllLoggingLevels").getAnnotation(PutMapping.class).path());
        assertArrayEquals(new String[]{}, method("resetAllLoggingLevels").getAnnotation(DeleteMapping.class).path());
    }

    @Test
    void everyOperationDeclaresItsAnswers() {
        assertEquals(List.of("200"), codes(method("listLoggingLevels")));
        assertEquals(List.of("200", "404", "422"), codes(method("setLoggingLevel")));
        assertEquals(List.of("200", "404", "422"), codes(method("resetLoggingLevel")));
        assertEquals(List.of("200", "422"), codes(method("setAllLoggingLevels")));
        assertEquals(List.of("200"), codes(method("resetAllLoggingLevels")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"setLoggingLevel", "setAllLoggingLevels"})
    void changesValidateTheirBody(String name) {
        Parameter body = Arrays
                .stream(method(name).getParameters())
                .filter(p -> p.getType().equals(LoggingLevelRequestDto.class))
                .findFirst()
                .orElseThrow();

        assertNotNull(body.getAnnotation(RequestBody.class));
        assertNotNull(body.getAnnotation(Valid.class));
    }

    @Test
    void everyOperationStatesItsAuthorization() {
        for (Method m : LoggingLevelController.class.getDeclaredMethods()) {
            String description = m.getAnnotation(Operation.class).description();
            String action = m.getName().equals("listLoggingLevels") ? "`LIST`" : "`UPDATE`";
            assertTrue(description.contains("**Authorization:** gated by " + action), m.getName());
            assertNoJargon(m.getName(), description);
        }
    }

    private Method method(String name) {
        return Arrays
                .stream(LoggingLevelController.class.getDeclaredMethods())
                .filter(m -> m.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("LoggingLevelController declares no method named " + name));
    }

    private static List<String> codes(Method method) {
        return Arrays.stream(method.getAnnotation(ApiResponses.class).value()).map(ApiResponse::responseCode).toList();
    }
}
