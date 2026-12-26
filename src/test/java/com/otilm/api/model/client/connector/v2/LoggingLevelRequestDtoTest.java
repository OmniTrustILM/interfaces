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
    void acceptsADurationUpToThirtyDays(String expiresIn) {
        assertNoViolations(violations(LoggingLevel.DEBUG, Duration.parse(expiresIn)));
    }

    @Test
    void acceptsNoDuration() {
        assertNoViolations(violations(LoggingLevel.DEBUG, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"PT0S", "PT-1S"})
    void refusesADurationThatIsNotPositive(String expiresIn) {
        assertHasViolation(violations(LoggingLevel.DEBUG, Duration.parse(expiresIn)), "expiresIn",
                "Duration must be positive (greater than zero)");
    }

    @Test
    void refusesADurationAboveThirtyDays() {
        assertHasViolation(violations(LoggingLevel.DEBUG, Duration.ofDays(30).plusNanos(1)), "expiresIn",
                "Duration must be at most 30 days");
    }

    @Test
    void refusesAMissingLevel() {
        assertHasViolation(violations(null, null), "level", "level is required");
    }

    private static Set<ConstraintViolation<LoggingLevelRequestDto>> violations(LoggingLevel level, Duration expiresIn) {
        LoggingLevelRequestDto request = new LoggingLevelRequestDto();
        request.setLevel(level);
        request.setExpiresIn(expiresIn);
        return VALIDATORS.validator().validate(request);
    }
}
