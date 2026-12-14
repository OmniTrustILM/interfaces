package com.otilm.api.interfaces.core.web;

import com.otilm.api.model.scheduler.UpdateScheduledJob;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchedulerControllerContractTest {

    @Test
    void updateRequestBodyIsBeanValidated() throws NoSuchMethodException {
        Parameter request = updateMethod().getParameters()[1];
        assertNotNull(request.getAnnotation(Valid.class),
                "updateScheduledJob's request body must carry @Valid — the DTO's constraints are inert without it");
    }

    @Test
    void updateDocumentsTheValidationRefusal() throws NoSuchMethodException {
        ApiResponses responses = updateMethod().getAnnotation(ApiResponses.class);
        assertNotNull(responses);
        assertTrue(Arrays.stream(responses.value()).map(ApiResponse::responseCode).anyMatch("422"::equals),
                "a request without a cron expression is refused with 422; the contract must say so");
    }

    private static Method updateMethod() throws NoSuchMethodException {
        return SchedulerController.class.getMethod("updateScheduledJob", String.class, UpdateScheduledJob.class);
    }
}
