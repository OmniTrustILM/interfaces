package com.otilm.api.model.common.error;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.otilm.api.testsupport.ValidatorFixture;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProblemDtoTest {

    @AutoClose
    private static final ValidatorFixture VALIDATORS = new ValidatorFixture();
    private static final Validator VALIDATOR = VALIDATORS.validator();

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void absentMembersStayOffTheWire() throws Exception {
        // given
        ProblemDto problem = problemOf(new ProblemCauseDto(null, "The Signing Profile is disabled."));

        // when
        String json = mapper.writeValueAsString(problem);

        // then
        assertEquals("{\"detail\":\"The request was refused.\","
                + "\"causes\":[{\"reason\":\"The Signing Profile is disabled.\"}]}", json);
    }

    @Test
    void everyMemberOfACauseReachesTheWire() throws Exception {
        // given
        ProblemCauseDto gap = new ProblemCauseDto("visibleSignature", "no placement mode is set");
        gap.setRule("required");
        gap.setFillableBy("visible_signature_placement");
        ProblemDto problem = problemOf(gap);
        problem.setItemIdentifier("contract-17.pdf");

        // when
        String json = mapper.writeValueAsString(problem);

        // then
        assertEquals("{\"detail\":\"The request was refused.\",\"itemIdentifier\":\"contract-17.pdf\","
                + "\"causes\":[{\"name\":\"visibleSignature\",\"reason\":\"no placement mode is set\","
                + "\"rule\":\"required\",\"fillableBy\":\"visible_signature_placement\"}]}", json);
    }

    @Test
    void aCopyKeepsEveryMemberItDoesNotReplace() {
        // given
        ProblemCauseDto gap = ProblemCauseDto
                .builder()
                .name("visibleSignature")
                .reason(" ")
                .rule("required")
                .fillableBy("visible_signature_placement")
                .build();
        var coreReason = "The connector gave no reason.";

        // when
        ProblemCauseDto copy = gap.toBuilder().reason(coreReason).build();

        // then
        ProblemCauseDto expected = new ProblemCauseDto(gap.getName(), coreReason);
        expected.setRule(gap.getRule());
        expected.setFillableBy(gap.getFillableBy());
        assertEquals(expected, copy);
    }

    @Test
    void aProblemGivesADetail() {
        // given
        ProblemDto problem = problemOf(new ProblemCauseDto("font", "The font file cannot be parsed"));
        problem.setDetail(" ");

        // when
        Set<String> paths = paths(VALIDATOR.validate(problem));

        // then
        assertEquals(Set.of("detail"), paths);
    }

    @Test
    void membersOfALaterVersionAreIgnored() throws Exception {
        // given
        String json = "{\"type\":\"https://docs.otilm.com/problems/common/VALIDATION_FAILED\",\"status\":422,"
                + "\"errorCode\":\"VALIDATION_FAILED\",\"detail\":\"The request was refused.\","
                + "\"causes\":[{\"reason\":\"items is required\",\"name\":\"items\",\"severity\":\"error\"}]}";

        // when
        ProblemDto read = mapper.readValue(json, ProblemDto.class);

        // then
        assertEquals(List.of(new ProblemCauseDto("items", "items is required")), read.getCauses());
    }

    @Test
    void aProblemNamesAtLeastOneCause() {
        // given
        ProblemDto problem = problemOf();

        // when
        Set<String> paths = paths(VALIDATOR.validate(problem));

        // then
        assertEquals(Set.of("causes"), paths);
    }

    @Test
    void aMissingCauseIsRefused() {
        // given
        ProblemDto problem = problemOf();
        problem.setCauses(Arrays.asList((ProblemCauseDto) null));

        // when
        Set<String> paths = paths(VALIDATOR.validate(problem));

        // then
        assertEquals(Set.of("causes[0].<list element>"), paths);
    }

    @Test
    void everyCauseGivesAReason() {
        // given
        ProblemDto problem = problemOf(new ProblemCauseDto("font", " "));

        // when
        Set<String> paths = paths(VALIDATOR.validate(problem));

        // then
        assertEquals(Set.of("causes[0].reason"), paths);
    }

    private static ProblemDto problemOf(ProblemCauseDto... causes) {
        ProblemDto problem = new ProblemDto();
        problem.setDetail("The request was refused.");
        problem.setCauses(List.of(causes));
        return problem;
    }

    private static Set<String> paths(Set<? extends ConstraintViolation<?>> violations) {
        return violations.stream().map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet());
    }
}
