package com.otilm.api.model.client.connector.v2;

import com.otilm.api.testsupport.ValidatorFixture;
import jakarta.validation.ConstraintViolation;
import java.time.Duration;
import java.util.Set;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.otilm.api.testsupport.ConstraintViolationAssertions.assertHasViolation;
import static com.otilm.api.testsupport.ConstraintViolationAssertions.assertNoViolations;

class LoggingLevelRequestDtoTest {

    @AutoClose
    private static final ValidatorFixture VALIDATORS = new ValidatorFixture();

    @ParameterizedTest
    @ValueSource(strings = {"PT0.001S", "PT15M", "P30D"})
    void acceptsDuration_whenItIsPositiveAndAtMostThirtyDays(String expiresIn) {
        // given
        Duration withinLimit = Duration.parse(expiresIn);

        // when
        Set<ConstraintViolation<LoggingLevelRequestDto>> violations = violations(LoggingLevel.DEBUG, withinLimit);

        // then
        assertNoViolations(violations);
    }

    @Test
    void acceptsRequest_whenItHasNoDuration() {
        // given — the duration is optional

        // when
        Set<ConstraintViolation<LoggingLevelRequestDto>> violations = violations(LoggingLevel.DEBUG, null);

        // then
        assertNoViolations(violations);
    }

    @ParameterizedTest
    @ValueSource(strings = {"PT0S", "PT-1S"})
    void refusesDuration_whenItIsNotPositive(String expiresIn) {
        // given
        Duration notPositive = Duration.parse(expiresIn);

        // when
        Set<ConstraintViolation<LoggingLevelRequestDto>> violations = violations(LoggingLevel.DEBUG, notPositive);

        // then
        assertHasViolation(violations, "expiresIn", "Duration must be positive (greater than zero)");
    }

    @Test
    void refusesDuration_whenItIsAboveThirtyDays() {
        // given
        Duration aboveLimit = Duration.ofDays(30).plusNanos(1);

        // when
        Set<ConstraintViolation<LoggingLevelRequestDto>> violations = violations(LoggingLevel.DEBUG, aboveLimit);

        // then
        assertHasViolation(violations, "expiresIn", "Duration must be at most 30 days");
    }

    @Test
    void refusesRequest_whenLevelIsMissing() {
        // given — the level is mandatory

        // when
        Set<ConstraintViolation<LoggingLevelRequestDto>> violations = violations(null, null);

        // then
        assertHasViolation(violations, "level", "level is required");
    }

    private static Set<ConstraintViolation<LoggingLevelRequestDto>> violations(LoggingLevel level, Duration expiresIn) {
        LoggingLevelRequestDto request = new LoggingLevelRequestDto();
        request.setLevel(level);
        request.setExpiresIn(expiresIn);
        return VALIDATORS.validator().validate(request);
    }
}
