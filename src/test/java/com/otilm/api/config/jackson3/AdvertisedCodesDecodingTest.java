package com.otilm.api.config.jackson3;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.otilm.api.config.serializer.AdvertisedCodes;
import com.otilm.api.model.client.connector.v2.ConnectorInterface;
import com.otilm.api.model.client.connector.v2.ConnectorInterfaceInfo;
import com.otilm.api.model.client.connector.v2.FeatureFlag;
import com.otilm.api.model.client.connector.v2.InfoResponse;
import com.otilm.api.model.connector.discovery.v2.DiscoveryDeliveryMode;
import com.otilm.api.model.connector.discovery.v2.DiscoveryInitiateResponseDto;
import com.otilm.api.model.connector.discovery.v2.DiscoveryRunRequestDto;
import com.otilm.api.model.connector.discovery.v2.DiscoveryStatusResponseDto;
import com.otilm.api.model.connector.discovery.v2.DiscoverySupportedResourceDto;
import com.otilm.api.model.connector.discovery.v2.DiscoverySupportedResources;
import com.otilm.api.model.core.auth.Resource;
import com.otilm.api.testsupport.WarningRecorder;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.DatabindException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What a connector advertises may name codes newer than this version, whichever Jackson reads it. */
class AdvertisedCodesDecodingTest {

    private WarningRecorder warnings;

    @BeforeEach
    void recordWarnings() {
        warnings = new WarningRecorder(AdvertisedCodes.class);
    }

    @AfterEach
    void stopRecording() {
        warnings.close();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void skipsAnUnknownFeatureFlagAndNamesIt(boolean jackson3) throws IOException {
        ConnectorInterfaceInfo info = read("""
                {"code":"discovery","version":"v2","features":["stateless","someFutureFlag"]}
                """, ConnectorInterfaceInfo.class, jackson3);

        assertEquals(ConnectorInterface.DISCOVERY, info.getCode());
        assertEquals(List.of(FeatureFlag.STATELESS), info.getFeatures());
        assertEquals(List.of("Skipped FeatureFlag codes this version does not know: [someFutureFlag]"),
                warnings.messages());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void readsKnownFeatureFlagsWithoutAWarning(boolean jackson3) throws IOException {
        ConnectorInterfaceInfo info = read("""
                {"code":"discovery","version":"v2","features":["stateless"]}
                """, ConnectorInterfaceInfo.class, jackson3);

        assertEquals(List.of(FeatureFlag.STATELESS), info.getFeatures());
        assertEquals(List.of(), warnings.messages());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void keepsAnAbsentOrNullFeatureListNull(boolean jackson3) throws IOException {
        assertNull(read("""
                {"code":"discovery","version":"v2"}
                """, ConnectorInterfaceInfo.class, jackson3).getFeatures());
        assertNull(read("""
                {"code":"discovery","version":"v2","features":null}
                """, ConnectorInterfaceInfo.class, jackson3).getFeatures());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void refusesAFeatureListThatIsNotAnArray(boolean jackson3) {
        assertRefused("""
                {"code":"discovery","version":"v2","features":"stateless"}
                """, ConnectorInterfaceInfo.class, "features", jackson3);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void namesASkippedDeliveryMode(boolean jackson3) throws IOException {
        DiscoveryRunRequestDto request = read("""
                {"runId":"11111111-1111-1111-1111-111111111111","resources":["certificates"],
                 "deliveryModes":["streamed","checkpointed"]}
                """, DiscoveryRunRequestDto.class, jackson3);

        assertEquals(List.of(DiscoveryDeliveryMode.CHECKPOINTED), request.getDeliveryModes());
        assertEquals(List.of("Skipped DiscoveryDeliveryMode codes this version does not know: [streamed]"),
                warnings.messages());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void dropsAnInterfaceWithAnUnknownCodeAndNamesIt(boolean jackson3) throws IOException {
        InfoResponse response = read("""
                {"interfaces":[{"code":"info","version":"v2"},{"code":"someFutureInterface","version":"v1"},
                               {"code":"discovery","version":"v2"}]}
                """, InfoResponse.class, jackson3);

        assertEquals(List.of(ConnectorInterface.INFO, ConnectorInterface.DISCOVERY),
                response.getInterfaces().stream().map(ConnectorInterfaceInfo::getCode).toList());
        assertEquals(List.of("Skipped ConnectorInterface codes this version does not know: [someFutureInterface]"),
                warnings.messages());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void keepsAnInterfaceWithoutACode(boolean jackson3) throws IOException {
        List<ConnectorInterfaceInfo> interfaces = read("""
                {"interfaces":[{"version":"v1"},{"code":null,"version":"v2"}]}
                """, InfoResponse.class, jackson3).getInterfaces();

        assertEquals(List.of("v1", "v2"), interfaces.stream().map(ConnectorInterfaceInfo::getVersion).toList());
        assertNull(interfaces.getFirst().getCode());
        assertNull(interfaces.getLast().getCode());
        assertEquals(List.of(), warnings.messages());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void refusesAnInterfaceThatIsNotAnObject(boolean jackson3) {
        assertRefused("{\"interfaces\":[null]}", InfoResponse.class, "interfaces", jackson3);
        assertRefused("{\"interfaces\":[\"info\"]}", InfoResponse.class, "interfaces", jackson3);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void refusesAKnownInterfaceWithAnotherFieldBroken(boolean jackson3) {
        assertRefused("{\"interfaces\":[{\"code\":\"info\",\"version\":{}}]}", InfoResponse.class, "version", jackson3);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void dropsASupportedResourceWithAnUnknownCodeAndNamesIt(boolean jackson3) throws IOException {
        DiscoverySupportedResources resources = read("""
                [{"resource":"certificates"},{"resource":"someFutureResource"}]
                """, DiscoverySupportedResources.class, jackson3);

        assertEquals(List.of(Resource.CERTIFICATE),
                resources.stream().map(DiscoverySupportedResourceDto::getResource).toList());
        assertEquals(List.of("Skipped Resource codes this version does not know: [someFutureResource]"),
                warnings.messages());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void refusesAnUnknownChosenDeliveryMode(boolean jackson3) {
        assertRefused("{\"deliveryMode\":\"someFutureMode\"}", DiscoveryInitiateResponseDto.class, "deliveryMode",
                jackson3);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void refusesAnUnknownRunState(boolean jackson3) {
        assertRefused("{\"state\":\"someFutureState\"}", DiscoveryStatusResponseDto.class, "state", jackson3);
    }

    private static void assertRefused(String json, Class<?> type, String refusedProperty, boolean jackson3) {
        Class<? extends Exception> refusal = jackson3 ? DatabindException.class : JsonMappingException.class;
        String message = assertThrows(refusal, () -> read(json, type, jackson3)).getMessage();
        assertTrue(message.contains("[\"" + refusedProperty + "\"]"), message);
    }

    private static <T> T read(String json, Class<T> type, boolean jackson3) throws IOException {
        return type.cast(jackson3 ? Jackson3Mvc.read(json, type) : Jackson2Mvc.read(json, type));
    }
}
