package com.otilm.api.model.client.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.model.core.notification.NotificationDataCategory;
import com.otilm.api.model.core.notification.RecipientType;
import com.otilm.api.testsupport.ValidatorFixture;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotificationProfileUpdateRequestDtoTest {

    private static final String FREQUENCY_NOT_POSITIVE = "Frequency must be positive";

    @AutoClose
    private static final ValidatorFixture VALIDATORS = new ValidatorFixture();
    private static final Validator VALIDATOR = VALIDATORS.validator();

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void absentCategoriesDeserializeAsNull() throws Exception {
        NotificationProfileUpdateRequestDto dto = mapper.readValue("{}", NotificationProfileUpdateRequestDto.class);
        assertNull(dto.getEventDataCategories());
    }

    @Test
    void emptyCategoriesDeserializeAsEmptyList() throws Exception {
        NotificationProfileUpdateRequestDto dto = mapper
                .readValue("{\"eventDataCategories\":[]}", NotificationProfileUpdateRequestDto.class);
        assertNotNull(dto.getEventDataCategories());
        assertTrue(dto.getEventDataCategories().isEmpty());
    }

    @Test
    void categoriesRideWireCodes() throws Exception {
        NotificationProfileUpdateRequestDto dto = new NotificationProfileUpdateRequestDto();
        dto
                .setEventDataCategories(
                        List.of(NotificationDataCategory.CUSTOM_ATTRIBUTES, NotificationDataCategory.OBJECT_CONTENT));
        String json = mapper.writeValueAsString(dto);
        assertTrue(json.contains("\"eventDataCategories\":[\"customAttributes\",\"objectContent\"]"), json);
    }

    @Test
    void createRequestInheritsCategories() throws Exception {
        NotificationProfileRequestDto dto = mapper
                .readValue("{\"name\":\"profile\",\"eventDataCategories\":[\"metadata\"]}",
                        NotificationProfileRequestDto.class);
        assertNotNull(dto.getEventDataCategories());
        assertTrue(dto.getEventDataCategories().contains(NotificationDataCategory.METADATA));
    }

    @ParameterizedTest
    @ValueSource(strings = {"PT0S", "-PT5H", "-P1D"})
    void zeroOrNegativeFrequencyIsRefused(String frequency) {
        assertEquals(Set.of(FREQUENCY_NOT_POSITIVE), frequencyViolations(updateRequest(Duration.parse(frequency))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"PT1H", "P1D", "P1DT12H"})
    void frequencyInWholeHoursOrDaysIsAccepted(String frequency) {
        assertTrue(frequencyViolations(updateRequest(Duration.parse(frequency))).isEmpty());
    }

    @Test
    void absentFrequencyIsAccepted() {
        assertTrue(frequencyViolations(updateRequest(null)).isEmpty());
    }

    @Test
    void frequencyWithMinutesIsStillRefused() {
        assertEquals(Set.of("Frequency can only contain days and hours."),
                frequencyViolations(updateRequest(Duration.ofMinutes(30))));
    }

    @Test
    void createRequestRefusesZeroFrequency() {
        NotificationProfileRequestDto dto = new NotificationProfileRequestDto();
        dto.setName("profile");
        dto.setRecipientType(RecipientType.OWNER);
        dto.setFrequency(Duration.ZERO);
        assertEquals(Set.of(FREQUENCY_NOT_POSITIVE), frequencyViolations(dto));
    }

    private static NotificationProfileUpdateRequestDto updateRequest(Duration frequency) {
        NotificationProfileUpdateRequestDto dto = new NotificationProfileUpdateRequestDto();
        dto.setRecipientType(RecipientType.OWNER);
        dto.setFrequency(frequency);
        return dto;
    }

    private static Set<String> frequencyViolations(NotificationProfileUpdateRequestDto dto) {
        return VALIDATOR
                .validateProperty(dto, "frequency")
                .stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet());
    }
}
