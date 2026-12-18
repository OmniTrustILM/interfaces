package com.otilm.api.model.client.connector.v2;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FeatureFlagTest {

    @Test
    void certificateRegistrationFlagExists() {
        FeatureFlag flag = FeatureFlag.CERTIFICATE_REGISTRATION;
        assertEquals("certificateRegistration", flag.getCode());
        assertEquals(List.of(ConnectorInterface.AUTHORITY), flag.getApplicableInterfaces());
    }

    @Test
    void certificateRenewalInfoFlagExists() {
        FeatureFlag flag = FeatureFlag.findByCode("certificateRenewalInfo");
        assertEquals(FeatureFlag.CERTIFICATE_RENEWAL_INFO, flag);
        assertEquals(FeatureFlag.FeatureFlagBehavior.ENFORCED, flag.getBehavior());
        assertEquals(List.of(ConnectorInterface.AUTHORITY), flag.getApplicableInterfaces());
    }

    @Test
    void certificateStatusPollingFlagExists() {
        FeatureFlag flag = FeatureFlag.CERTIFICATE_STATUS_POLLING;
        assertEquals("certificateStatusPolling", flag.getCode());
        assertEquals(List.of(ConnectorInterface.AUTHORITY), flag.getApplicableInterfaces());
    }

    @Test
    void contentSigningFlag_selectsASignatureFormattingWorkflow() {
        // when
        FeatureFlag flag = FeatureFlag.findByCode("contentSigning");

        // then
        assertEquals(FeatureFlag.CONTENT_SIGNING, flag);
        assertEquals(FeatureFlag.FeatureFlagBehavior.ENFORCED, flag.getBehavior());
        assertEquals(List.of(ConnectorInterface.SIGNATURE_FORMATTING), flag.getApplicableInterfaces());
    }

    @Test
    void asynchronousFlag_declaresCryptographyCapability() {
        // given
        var asynchronousCode = "asynchronous";

        // when
        FeatureFlag flag = FeatureFlag.findByCode(asynchronousCode);

        // then
        assertEquals(FeatureFlag.ASYNCHRONOUS, flag);
        assertEquals("Asynchronous", flag.getLabel());
        assertEquals("Supports asynchronous operations", flag.getDescription());
        assertEquals(FeatureFlag.FeatureFlagBehavior.ENFORCED, flag.getBehavior());
        assertEquals(List.of(ConnectorInterface.CRYPTOGRAPHY), flag.getApplicableInterfaces());
    }

    @Test
    void keyImportFlag_declaresCryptographyCapability() {
        // given
        var keyImportCode = "keyImport";

        // when
        FeatureFlag flag = FeatureFlag.findByCode(keyImportCode);

        // then
        assertEquals(FeatureFlag.KEY_IMPORT, flag);
        assertEquals("Key Import", flag.getLabel());
        assertEquals(FeatureFlag.FeatureFlagBehavior.ENFORCED, flag.getBehavior());
        assertEquals(List.of(ConnectorInterface.CRYPTOGRAPHY), flag.getApplicableInterfaces());
    }

    @Test
    void dataDigestSigningFlag_declaresCryptographyCapability() {
        // given
        var dataDigestSigningCode = "dataDigestSigning";

        // when
        FeatureFlag flag = FeatureFlag.findByCode(dataDigestSigningCode);

        // then
        assertEquals(FeatureFlag.DATA_DIGEST_SIGNING, flag);
        assertEquals("Data Digest Signing", flag.getLabel());
        assertEquals(FeatureFlag.FeatureFlagBehavior.ENFORCED, flag.getBehavior());
        assertEquals(List.of(ConnectorInterface.CRYPTOGRAPHY), flag.getApplicableInterfaces());
    }

    @Test
    void unlistableTokenFlag_declaresCryptographyRestriction() {
        // given
        var unlistableTokenCode = "unlistableToken";

        // when
        FeatureFlag flag = FeatureFlag.findByCode(unlistableTokenCode);

        // then
        assertEquals(FeatureFlag.UNLISTABLE_TOKEN, flag);
        assertEquals("Unlistable Token", flag.getLabel());
        assertEquals(FeatureFlag.FeatureFlagBehavior.ENFORCED, flag.getBehavior());
        assertEquals(List.of(ConnectorInterface.CRYPTOGRAPHY), flag.getApplicableInterfaces());
    }

    @Test
    void keyExportFlag_declaresCryptographyCapability() {
        // given
        var keyExportCode = "keyExport";

        // when
        FeatureFlag flag = FeatureFlag.findByCode(keyExportCode);

        // then
        assertEquals(FeatureFlag.KEY_EXPORT, flag);
        assertEquals("Key Export", flag.getLabel());
        assertEquals(FeatureFlag.FeatureFlagBehavior.ENFORCED, flag.getBehavior());
        assertEquals(List.of(ConnectorInterface.CRYPTOGRAPHY), flag.getApplicableInterfaces());
    }

    @Test
    void signerBoundAtCreationFlag_declaresKeyLifecycleCapability() {
        // given
        var signerBoundAtCreationCode = "signerBoundAtCreation";

        // when
        FeatureFlag flag = FeatureFlag.findByCode(signerBoundAtCreationCode);

        // then
        assertEquals(FeatureFlag.SIGNER_BOUND_AT_CREATION, flag);
        assertEquals("Signer Bound at Creation", flag.getLabel());
        assertEquals(FeatureFlag.FeatureFlagBehavior.ENFORCED, flag.getBehavior());
        assertEquals(List.of(ConnectorInterface.KEY_LIFECYCLE), flag.getApplicableInterfaces());
    }

    @Test
    void findsDiscoveryIncremental_byCode() {
        // given
        var discoveryIncrementalCode = "discoveryIncremental";

        // when
        FeatureFlag flag = FeatureFlag.findByCode(discoveryIncrementalCode);

        // then
        assertEquals(FeatureFlag.DISCOVERY_INCREMENTAL, flag);
        assertEquals("Incremental Discovery", flag.getLabel());
        assertEquals(FeatureFlag.FeatureFlagBehavior.ENFORCED, flag.getBehavior());
        assertEquals(List.of(ConnectorInterface.DISCOVERY), flag.getApplicableInterfaces());
    }

    @Test
    void findByCodeRoundTripsAllEntries() {
        for (FeatureFlag f : FeatureFlag.values()) {
            assertEquals(f, FeatureFlag.findByCode(f.getCode()));
        }
    }

    @Test
    void referenceDescriptionNamesTheBehaviorAndTheApplicableInterface() {
        // when
        String referenceDescription = FeatureFlag.SECRET_ROTATION.getReferenceDescription();

        // then
        assertEquals("**Secret Rotation** (enforced; `secret` interface). Supports triggering rotation of secrets",
                referenceDescription);
    }

    @Test
    void referenceDescriptionOfAFlagForAnyInterfaceSaysSo() {
        // when
        String referenceDescription = FeatureFlag.STATELESS.getReferenceDescription();

        // then
        assertEquals("**Stateless** (informational; any interface). A stateless connector does not require "
                + "persistence layer (e.g. database)", referenceDescription);
    }

    @Test
    void applicableInterfacesOfSeveralCodesAreListedTogether() {
        // given
        List<ConnectorInterface> interfaces = List.of(ConnectorInterface.AUTHORITY, ConnectorInterface.DISCOVERY);

        // when
        String phrase = FeatureFlag.applicableInterfacesPhrase(interfaces);

        // then
        assertEquals("`authority`, `discovery` interfaces", phrase);
    }
}
