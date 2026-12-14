package com.otilm.api.model.scheduler;

import com.otilm.api.testsupport.ValidatorFixture;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

class UpdateScheduledJobTest {

    @AutoClose
    private static final ValidatorFixture VALIDATORS = new ValidatorFixture();
    private static final Validator VALIDATOR = VALIDATORS.validator();

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void refusesAMissingCronExpression(String cronExpression) {
        UpdateScheduledJob request = new UpdateScheduledJob();
        request.setCronExpression(cronExpression);

        Set<ConstraintViolation<UpdateScheduledJob>> violations = VALIDATOR.validate(request);

        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("cronExpression")),
                violations.toString());
    }

    @Test
    void acceptsACronExpression() {
        UpdateScheduledJob request = new UpdateScheduledJob();
        request.setCronExpression("0 0 * * * ?");

        assertTrue(VALIDATOR.validate(request).isEmpty());
    }
}
