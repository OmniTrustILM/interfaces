package com.otilm.api.interfaces.core.web;

import com.otilm.api.model.scheduler.UpdateScheduledJob;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchedulerControllerContractTest {

    @Test
    void validatesRequestBody_whenUpdatingScheduledJob() throws NoSuchMethodException {
        // given — the updateScheduledJob declaration

        // when
        Parameter request = findUpdateMethod().getParameters()[1];

        // then
        assertNotNull(request.getAnnotation(Valid.class),
                "updateScheduledJob's request body must carry @Valid — the DTO's constraints are inert without it");
    }

    @Test
    void documentsValidationRefusal_whenUpdatingScheduledJob() throws NoSuchMethodException {
        // given — the updateScheduledJob declaration

        // when
        Optional<ApiResponse> refusal = findResponse(findUpdateMethod(), "422");

        // then
        assertTrue(refusal.isPresent(),
                "a request without a cron expression is refused with 422; the contract must say so");
    }

    @Test
    void describesRefusalAsArrayOfMessages_whenUpdatingScheduledJob() throws NoSuchMethodException {
        // given — the updateScheduledJob declaration

        // when
        ApiResponse refusal = findResponse(findUpdateMethod(), "422").orElseThrow();

        // then
        Content content = refusal.content()[0];
        assertEquals(String.class, content.array().schema().implementation(),
                "Core answers a validation refusal with a JSON array of messages; the contract must say so");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static Method findUpdateMethod() throws NoSuchMethodException {
        return SchedulerController.class.getMethod("updateScheduledJob", String.class, UpdateScheduledJob.class);
    }

    private static Optional<ApiResponse> findResponse(Method method, String responseCode) {
        ApiResponses responses = method.getAnnotation(ApiResponses.class);
        return Arrays.stream(responses.value()).filter(r -> responseCode.equals(r.responseCode())).findFirst();
    }
}
