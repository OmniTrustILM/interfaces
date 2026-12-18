package com.otilm.api.model.core.scheduler;

import com.otilm.api.model.client.discovery.DiscoveryDto;
import com.otilm.api.model.client.discovery.DiscoveryWindowDto;
import com.otilm.api.model.client.discovery.DiscoveryWindowMode;
import com.otilm.api.testsupport.ValidatorFixture;
import io.swagger.v3.oas.models.media.Schema;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.time.Duration;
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

class ScheduleDiscoveryDtoTest {

    @AutoClose
    private static final ValidatorFixture VALIDATORS = new ValidatorFixture();
    private static final Validator VALIDATOR = VALIDATORS.validator();

    @Test
    void validatesTheDiscoveryWindowOfTheScheduledRequest() {
        Set<ConstraintViolation<ScheduleDiscoveryDto>> violations = VALIDATOR.validate(scheduled(lookbackWindow(null)));

        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().startsWith("request.window")),
                violations.toString());
    }

    @Test
    void acceptsAScheduledRequestWithAValidWindow() {
        assertTrue(VALIDATOR.validate(scheduled(lookbackWindow(Duration.ofDays(1)))).isEmpty());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void rejectsRequest_whenCronExpressionIsMissing(String missingCron) {
        // given
        ScheduleDiscoveryDto dto = scheduled(lookbackWindow(Duration.ofDays(1)));
        dto.setCronExpression(missingCron);

        // when
        Set<ConstraintViolation<ScheduleDiscoveryDto>> violations = VALIDATOR.validate(dto);

        // then
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("cronExpression")),
                violations.toString());
    }

    @Test
    void listsCronExpressionAsRequired_whenPublishingSchema() {
        // given — the annotations on ScheduleDiscoveryDto

        // when
        Schema<?> schema = openApi31Schemas(ScheduleDiscoveryDto.class).get("ScheduleDiscoveryDto");

        // then
        assertTrue(schema.getRequired().contains("cronExpression"), String.valueOf(schema.getRequired()));
    }

    @Test
    void rejectsWhitespaceOnlyCron_whenPublishingSchema() {
        // given
        var whitespaceOnlyCron = "   ";

        // when
        Schema<?> schema = openApi31Schemas(ScheduleDiscoveryDto.class).get("ScheduleDiscoveryDto");

        // then
        Pattern cronPattern = Pattern.compile(schema.getProperties().get("cronExpression").getPattern());
        assertFalse(cronPattern.matcher(whitespaceOnlyCron).matches());
        assertTrue(cronPattern.matcher("0 0 * * * ?").matches());
    }

    private static ScheduleDiscoveryDto scheduled(DiscoveryWindowDto window) {
        DiscoveryDto request = new DiscoveryDto();
        request.setName("nightly-scan");
        request.setConnectorUuid("c2f685d4-6a3e-11ec-90d6-0242ac120003");
        request.setKind("IP-HostName");
        request.setWindow(window);
        ScheduleDiscoveryDto dto = new ScheduleDiscoveryDto();
        dto.setJobName("nightly");
        dto.setCronExpression("0 0 * * * ?");
        dto.setRequest(request);
        return dto;
    }

    private static DiscoveryWindowDto lookbackWindow(Duration lookback) {
        DiscoveryWindowDto window = new DiscoveryWindowDto();
        window.setMode(DiscoveryWindowMode.LOOKBACK);
        window.setLookback(lookback);
        return window;
    }
}
