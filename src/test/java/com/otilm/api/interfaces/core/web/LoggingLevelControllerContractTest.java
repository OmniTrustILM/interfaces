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

import static com.otilm.api.testsupport.OpenApiProseAssertions.assertLanguageNeutral;
import static com.otilm.api.testsupport.OpenApiProseAssertions.assertNoJargon;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoggingLevelControllerContractTest {

    @Test
    void mapsThePathsTheConsoleCalls() {
        // given — LoggingLevelController maps its operations with Spring annotations

        // when
        String[] basePath = LoggingLevelController.class.getAnnotation(RequestMapping.class).value();
        String[] listPath = method("listLoggingLevels").getAnnotation(GetMapping.class).path();
        String[] setPath = method("setLoggingLevel").getAnnotation(PutMapping.class).path();
        String[] resetPath = method("resetLoggingLevel").getAnnotation(DeleteMapping.class).path();
        String[] setAllPath = method("setAllLoggingLevels").getAnnotation(PutMapping.class).path();
        String[] resetAllPath = method("resetAllLoggingLevels").getAnnotation(DeleteMapping.class).path();

        // then
        assertArrayEquals(new String[]{"/v1/settings/logging/levels"}, basePath);
        assertArrayEquals(new String[]{}, listPath);
        assertArrayEquals(new String[]{"/{componentId}"}, setPath);
        assertArrayEquals(new String[]{"/{componentId}"}, resetPath);
        assertArrayEquals(new String[]{}, setAllPath);
        assertArrayEquals(new String[]{}, resetAllPath);
    }

    @Test
    void declaresTheAnswersOfEveryOperation() {
        // given — every operation lists its answers in @ApiResponses

        // when
        List<String> listCodes = codes(method("listLoggingLevels"));
        List<String> setCodes = codes(method("setLoggingLevel"));
        List<String> resetCodes = codes(method("resetLoggingLevel"));
        List<String> setAllCodes = codes(method("setAllLoggingLevels"));
        List<String> resetAllCodes = codes(method("resetAllLoggingLevels"));

        // then
        assertEquals(List.of("200"), listCodes);
        assertEquals(List.of("200", "404", "422"), setCodes);
        assertEquals(List.of("200", "404", "422"), resetCodes);
        assertEquals(List.of("200", "422"), setAllCodes);
        assertEquals(List.of("200"), resetAllCodes);
    }

    @ParameterizedTest
    @ValueSource(strings = {"setLoggingLevel", "setAllLoggingLevels"})
    void validatesTheBodyOfAChange(String name) {
        // given
        Method change = method(name);

        // when
        Parameter body = Arrays
                .stream(change.getParameters())
                .filter(p -> p.getType().equals(LoggingLevelRequestDto.class))
                .findFirst()
                .orElseThrow();

        // then
        assertNotNull(body.getAnnotation(RequestBody.class));
        assertNotNull(body.getAnnotation(Valid.class));
    }

    @Test
    void statesTheAuthorizationOfEveryOperation() {
        // given — every operation carries an @Operation description

        // when
        Method[] methods = LoggingLevelController.class.getDeclaredMethods();

        // then
        for (Method m : methods) {
            String description = m.getAnnotation(Operation.class).description();
            String action = m.getName().equals("listLoggingLevels") ? "`LIST`" : "`UPDATE`";
            assertTrue(description.contains("**Authorization:** gated by " + action), m.getName());
            assertNoJargon(m.getName(), description);
            assertLanguageNeutral(m.getName(), description);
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
