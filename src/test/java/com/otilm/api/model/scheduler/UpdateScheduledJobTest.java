package com.otilm.api.model.scheduler;

import com.otilm.api.testsupport.ValidatorFixture;
import io.swagger.v3.oas.models.media.Schema;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static com.otilm.api.testsupport.OpenApiSchemaTestSupport.openApi31Schemas;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UpdateScheduledJobTest {

    @AutoClose
    private static final ValidatorFixture VALIDATORS = new ValidatorFixture();
    private static final Validator VALIDATOR = VALIDATORS.validator();

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void rejectsRequest_whenCronExpressionIsMissing(String missingCron) {
        // given
        UpdateScheduledJob request = new UpdateScheduledJob();
        request.setCronExpression(missingCron);

        // when
        Set<ConstraintViolation<UpdateScheduledJob>> violations = VALIDATOR.validate(request);

        // then
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("cronExpression")),
                violations.toString());
    }

    @Test
    void acceptsRequest_whenCronExpressionIsGiven() {
        // given
        UpdateScheduledJob request = new UpdateScheduledJob();
        request.setCronExpression("0 0 * * * ?");

        // when
        Set<ConstraintViolation<UpdateScheduledJob>> violations = VALIDATOR.validate(request);

        // then
        assertTrue(violations.isEmpty(), violations.toString());
    }

    @Test
    void listsCronExpressionAsRequired_whenPublishingSchema() {
        // given — the annotations on UpdateScheduledJob

        // when
        Schema<?> schema = openApi31Schemas(UpdateScheduledJob.class).get("UpdateScheduledJob");

        // then
        assertTrue(schema.getRequired().contains("cronExpression"), String.valueOf(schema.getRequired()));
    }

    @Test
    void rejectsWhitespaceOnlyCron_whenPublishingSchema() {
        // given
        var whitespaceOnlyCron = "   ";

        // when
        Schema<?> schema = openApi31Schemas(UpdateScheduledJob.class).get("UpdateScheduledJob");

        // then
        Pattern cronPattern = Pattern.compile(schema.getProperties().get("cronExpression").getPattern());
        assertFalse(cronPattern.matcher(whitespaceOnlyCron).matches());
        assertTrue(cronPattern.matcher("0 0 * * * ?").matches());
    }
}
