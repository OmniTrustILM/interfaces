package com.otilm.api.config.jackson3;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.otilm.api.model.client.connector.v2.LoggingLevelRequestDto;
import com.otilm.api.model.client.connector.v2.LoggingStateDto;
import com.otilm.api.model.core.settings.logging.LoggingComponentDto;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.DatabindException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoggingJsonTest {

    private static final String TIMED_STATE = """
            {"level":"DEBUG","defaultLevel":"INFO","expiresAt":"2026-12-25T10:15:30Z","instance":"connector-7d9f-abcde"}""";

    private static final String STATE_WITHOUT_REVERT = """
            {"level":"INFO","defaultLevel":"INFO","expiresAt":null,"instance":"connector-7d9f-abcde"}""";

    @ParameterizedTest
    @ValueSource(strings = {TIMED_STATE, STATE_WITHOUT_REVERT})
    void keepsItsJson_whenStateIsReadAndWritten(String json) throws IOException {
        // given — Jackson 2 and Jackson 3 both read and write the state

        // when / then
        assertKeepsJson(json, json, LoggingStateDto.class);
    }

    @ParameterizedTest
    @CsvSource({"PT15M, PT15M", "P1D, PT24H", "P30D, PT720H"})
    void writesDurationInHoursMinutesAndSeconds_whenRequestIsReadAndWritten(String sent, String written)
            throws IOException {
        // given
        String json = "{\"level\":\"DEBUG\",\"expiresIn\":\"%s\"}";

        // when / then
        assertKeepsJson(json.formatted(sent), json.formatted(written), LoggingLevelRequestDto.class);
    }

    @Test
    void readsDurationAsAbsent_whenItIsNull() throws IOException {
        // given — a request whose duration is an explicit null

        // when / then
        assertKeepsJson("{\"level\":\"WARN\",\"expiresIn\":null}", "{\"level\":\"WARN\"}",
                LoggingLevelRequestDto.class);
    }

    @Test
    void leavesOutDuration_whenRequestHasNone() throws IOException {
        // given — a request without a duration

        // when / then
        assertKeepsJson("{\"level\":\"WARN\"}", "{\"level\":\"WARN\"}", LoggingLevelRequestDto.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"level\":\"debug\"}",
            "{\"level\":\"OFF\"}",
            "{\"level\":\"DEBUG\",\"expiresIn\":\"15 minutes\"}",
            "{\"level\":\"DEBUG\",\"expiresIn\":\"P1M\"}",
            "{\"level\":\"DEBUG\",\"expiresIn\":\"\"}",
            "{\"level\":\"DEBUG\",\"expiresIn\":\" \"}",
            "{\"level\":\"DEBUG\",\"expiresIn\":900}",
            "{\"level\":\"DEBUG\",\"expiresIn\":1.5}"})
    void failsWhileReading_whenRequestIsUnreadable(String json) {
        // given — Jackson 2 and Jackson 3 both read the request

        // when
        Executable readWithJackson2 = () -> Jackson2Mvc.read(json, LoggingLevelRequestDto.class);
        Executable readWithJackson3 = () -> Jackson3Mvc.read(json, LoggingLevelRequestDto.class);

        // then
        assertThrows(JsonMappingException.class, readWithJackson2);
        assertThrows(DatabindException.class, readWithJackson3);
    }

    @ParameterizedTest
    @ValueSource(strings = {"""
            {"id":"core","name":"Core","type":"core","supported":true,"sharedAddress":false,
             "desired":{"level":"DEBUG","expiresAt":"2026-12-25T10:15:30Z"},
             "instances":[{"instance":"core-0","level":"DEBUG","defaultLevel":"INFO","expiresAt":"2026-12-25T10:15:30Z",
                           "observedAt":"2026-12-25T10:00:30Z"},
                          {"instance":"10.0.0.7",
                           "observedAt":"2026-12-25T10:00:30Z","error":"unreachable"}]}""", """
            {"id":"11111111-1111-1111-1111-111111111111","name":"Old connector","type":"connector","supported":false,
             "unsupportedReason":"v1Connector","sharedAddress":true,"instances":[]}"""})
    void keepsItsJson_whenComponentIsReadAndWritten(String json) throws IOException {
        // given — Jackson 2 and Jackson 3 both read and write the component

        // when / then
        assertKeepsJson(json, json, LoggingComponentDto.class);
    }

    private static void assertKeepsJson(String sent, String written, Class<?> type) throws IOException {
        assertEquals(Jackson2Mvc.tree(written),
                Jackson2Mvc.tree(Jackson2Mvc.write(Jackson2Mvc.read(sent, type), type)));
        assertEquals(Jackson2Mvc.tree(written),
                Jackson2Mvc.tree(Jackson3Mvc.write(Jackson3Mvc.read(sent, type), type)));
    }
}
