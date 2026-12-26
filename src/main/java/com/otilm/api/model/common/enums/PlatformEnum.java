package com.otilm.api.model.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.client.approval.ApprovalStatusEnum;
import com.otilm.api.model.client.connector.v2.ConnectorInterface;
import com.otilm.api.model.client.connector.v2.ConnectorVersion;
import com.otilm.api.model.client.connector.v2.FeatureFlag;
import com.otilm.api.model.client.connector.v2.LoggingLevel;
import com.otilm.api.model.client.cryptography.key.KeyCompromiseReason;
import com.otilm.api.model.client.cryptography.key.KeyRequestType;
import com.otilm.api.model.client.discovery.DiscoveryWindowMode;
import com.otilm.api.model.client.signing.profile.record.SigningRecordPersistenceMode;
import com.otilm.api.model.client.signing.profile.scheme.ManagedSigningType;
import com.otilm.api.model.client.signing.profile.scheme.SigningScheme;
import com.otilm.api.model.client.signing.profile.workflow.SigningWorkflowType;
import com.otilm.api.model.client.signing.profile.workflow.timestamp.TimestampSourceType;
import com.otilm.api.model.client.trustedcertificate.TrustedCertificateApplyState;
import com.otilm.api.model.client.trustedcertificate.TrustedCertificatePlatformSource;
import com.otilm.api.model.client.trustedcertificate.TrustedCertificatePlatformState;
import com.otilm.api.model.client.trustedcertificate.TrustedCertificatePurpose;
import com.otilm.api.model.common.HealthStatus;
import com.otilm.api.model.common.attribute.common.AttributeType;
import com.otilm.api.model.common.attribute.common.AttributeVersion;
import com.otilm.api.model.common.attribute.common.callback.AttributeValueTarget;
import com.otilm.api.model.common.attribute.common.constraint.AttributeConstraintType;
import com.otilm.api.model.common.attribute.common.content.AttributeContentType;
import com.otilm.api.model.common.attribute.common.content.data.ProgrammingLanguageEnum;
import com.otilm.api.model.common.attribute.common.content.data.ProtectionLevel;
import com.otilm.api.model.common.enums.cryptography.DigestAlgorithm;
import com.otilm.api.model.common.enums.cryptography.KeyAlgorithm;
import com.otilm.api.model.common.enums.cryptography.KeyFormat;
import com.otilm.api.model.common.enums.cryptography.KeyType;
import com.otilm.api.model.common.enums.cryptography.RsaEncryptionScheme;
import com.otilm.api.model.common.enums.cryptography.RsaSignatureScheme;
import com.otilm.api.model.common.signature.SignatureLevel;
import com.otilm.api.model.connector.cryptography.enums.TokenInstanceStatus;
import com.otilm.api.model.connector.secrets.SecretType;
import com.otilm.api.model.connector.secrets.content.KeyStoreType;
import com.otilm.api.model.core.acme.AccountStatus;
import com.otilm.api.model.core.acme.AcmeIdentifierAuthorizationMode;
import com.otilm.api.model.core.acme.AcmeIdentifierMatchType;
import com.otilm.api.model.core.auth.Resource;
import com.otilm.api.model.core.authority.CertificateRevocationReason;
import com.otilm.api.model.core.cbom.CbomAssetSyncState;
import com.otilm.api.model.core.cbom.CbomSyncSkipState;
import com.otilm.api.model.core.certificate.CertificateFormat;
import com.otilm.api.model.core.certificate.CertificateFormatEncoding;
import com.otilm.api.model.core.certificate.CertificateKeyUsage;
import com.otilm.api.model.core.certificate.CertificateRelationType;
import com.otilm.api.model.core.certificate.CertificateState;
import com.otilm.api.model.core.certificate.CertificateSubjectType;
import com.otilm.api.model.core.certificate.CertificateType;
import com.otilm.api.model.core.certificate.CertificateValidationCheck;
import com.otilm.api.model.core.certificate.CertificateValidationStatus;
import com.otilm.api.model.core.certificate.CvcTerminalType;
import com.otilm.api.model.core.certificate.QcType;
import com.otilm.api.model.core.certificate.RenewalWindowSource;
import com.otilm.api.model.core.cmp.CmpProfileVariant;
import com.otilm.api.model.core.cmp.ProtectionMethod;
import com.otilm.api.model.core.compliance.ComplianceRuleStatus;
import com.otilm.api.model.core.compliance.ComplianceStatus;
import com.otilm.api.model.core.connector.AuthType;
import com.otilm.api.model.core.connector.ConnectorStatus;
import com.otilm.api.model.core.connector.FunctionGroupCode;
import com.otilm.api.model.core.cryptoasset.CryptographicAssetType;
import com.otilm.api.model.core.cryptoasset.PqcExplanationStepOutcome;
import com.otilm.api.model.core.cryptoasset.PqcVerdict;
import com.otilm.api.model.core.cryptography.key.KeyState;
import com.otilm.api.model.core.cryptography.key.KeyUsage;
import com.otilm.api.model.core.cryptography.key.TokenKeyOnboardingOutcome;
import com.otilm.api.model.core.cryptography.key.TokenKeyStatus;
import com.otilm.api.model.core.discovery.DiscoveryMessageSeverity;
import com.otilm.api.model.core.discovery.DiscoveryStatus;
import com.otilm.api.model.core.enums.CertificateProtocol;
import com.otilm.api.model.core.enums.CertificateRequestFormat;
import com.otilm.api.model.core.est.EstAuthenticationPolicy;
import com.otilm.api.model.core.logging.enums.ActorType;
import com.otilm.api.model.core.logging.enums.AuthMethod;
import com.otilm.api.model.core.logging.enums.Module;
import com.otilm.api.model.core.logging.enums.Operation;
import com.otilm.api.model.core.logging.enums.OperationResult;
import com.otilm.api.model.core.notification.NotificationDataCategory;
import com.otilm.api.model.core.notification.RecipientType;
import com.otilm.api.model.core.oid.OidCategory;
import com.otilm.api.model.core.other.ResourceEvent;
import com.otilm.api.model.core.protocol.ProtocolChallengeSource;
import com.otilm.api.model.core.scheduler.ScheduledJobScheduleState;
import com.otilm.api.model.core.search.FilterConditionOperator;
import com.otilm.api.model.core.search.FilterFieldSource;
import com.otilm.api.model.core.search.FilterFieldType;
import com.otilm.api.model.core.search.SortDirection;
import com.otilm.api.model.core.secret.SecretState;
import com.otilm.api.model.core.settings.SettingsSection;
import com.otilm.api.model.core.settings.authentication.JwkSetLoadFailure;
import com.otilm.api.model.core.settings.logging.LoggingComponentType;
import com.otilm.api.model.core.settings.logging.LoggingInstanceError;
import com.otilm.api.model.core.settings.logging.LoggingUnsupportedReason;
import com.otilm.api.model.core.signing.SigningProtocol;
import com.otilm.api.model.core.signing.TspAuthenticationMethod;
import com.otilm.api.model.core.workflows.ConditionType;
import com.otilm.api.model.core.workflows.ExecutionType;
import com.otilm.api.model.core.workflows.TriggerType;
import com.otilm.api.model.scheduler.SchedulerJobExecutionStatus;
import com.otilm.core.model.auth.ResourceAction;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;

@Schema(enumAsRef = true)
public enum PlatformEnum implements IPlatformEnum {
    // general
    RESOURCE(Resource.class, "Platform resource"),
    RESOURCE_ACTION(ResourceAction.class, "Actions for a Resource"),
    FILTER_CONDITION_OPERATOR(FilterConditionOperator.class, "Filter condition operator"),
    FILTER_FIELD_TYPE(FilterFieldType.class, "Filter field type"),
    FILTER_FIELD_SOURCE(FilterFieldSource.class, "Filter field source"),
    SORT_DIRECTION(SortDirection.class, "Sort direction"),
    SETTINGS_SECTION(SettingsSection.class, "Settings section"),
    JWK_SET_LOAD_FAILURE(JwkSetLoadFailure.class, "JWK Set load failure"),

    // connectors
    AUTH_TYPE(AuthType.class, "Authentication type"),
    HEALTH_STATUS(HealthStatus.class, "Health status"),
    CONNECTOR_STATUS(ConnectorStatus.class, "Connector status"),
    CONNECTOR_FUNCTION_GROUP(FunctionGroupCode.class, "Connector function group"),
    CONNECTOR_VERSION(ConnectorVersion.class, "Connector version"),
    CONNECTOR_INTERFACE(ConnectorInterface.class, "Connector interface"),
    CONNECTOR_INTERFACE_FEATURE_FLAG(FeatureFlag.class, "Connector interface feature flag"),

    // certificates
    CERTIFICATE_TYPE(CertificateType.class, "Certificate type"),
    CERTIFICATE_STATE(CertificateState.class, "Certificate state"),
    CERTIFICATE_VALIDATION_STATUS(CertificateValidationStatus.class, "Certificate validation status"),
    CERTIFICATE_FORMAT(CertificateFormat.class, "Certificate format"),
    CERTIFICATE_FORMAT_ENCODING(CertificateFormatEncoding.class, "Certificate format encoding"),
    CERTIFICATE_VALIDATION_CHECK(CertificateValidationCheck.class, "Certificate validation check type"),
    CERTIFICATE_REVOCATION_REASON(CertificateRevocationReason.class, "Certificate revocation reason"),
    CERTIFICATE_REQUEST_FORMAT(CertificateRequestFormat.class, "Certificate request format"),
    DISCOVERY_STATUS(DiscoveryStatus.class, "Discovery status"),
    DISCOVERY_MESSAGE_SEVERITY(DiscoveryMessageSeverity.class, "Discovery run message severity"),
    DISCOVERY_WINDOW_MODE(DiscoveryWindowMode.class, "Discovery window mode"),
    PROTOCOL(CertificateProtocol.class, "Protocol used to issue certificate"),
    CERTIFICATE_SUBJECT_TYPE(CertificateSubjectType.class, "Subject Type of certificate"),
    CVC_TERMINAL_TYPE(CvcTerminalType.class, "Terminal type of a card verifiable certificate"),
    CERTIFICATE_KEY_USAGE(CertificateKeyUsage.class, "Key Usage of Certificate"),
    CERTIFICATE_RELATION_TYPE(CertificateRelationType.class,
            "Type of relation between successor and predecessor certificate"),
    RENEWAL_WINDOW_SOURCE(RenewalWindowSource.class, "Source of a certificate renewal window"),
    TRUSTED_CERTIFICATE_PURPOSE(TrustedCertificatePurpose.class, "Trusted certificate purpose"),
    TRUSTED_CERTIFICATE_PLATFORM_STATE(TrustedCertificatePlatformState.class, "Trusted certificate platform state"),
    TRUSTED_CERTIFICATE_PLATFORM_SOURCE(TrustedCertificatePlatformSource.class, "Trusted certificate platform source"),
    TRUSTED_CERTIFICATE_APPLY_STATE(TrustedCertificateApplyState.class, "Trusted certificate apply state"),

    // oid
    OID_CATEGORY(OidCategory.class, "OID Category"),

    // keys & tokens
    KEY_ALGORITHM(KeyAlgorithm.class, "Cryptographic key algorithm"),
    KEY_FORMAT(KeyFormat.class, "Key format type"),
    KEY_STATE(KeyState.class, "Key state"),
    KEY_TYPE(KeyType.class, "Key type"),
    KEY_USAGE(KeyUsage.class, "Key usage"),
    KEY_REQUEST_TYPE(KeyRequestType.class, "Key request type"),
    TOKEN_KEY_STATUS(TokenKeyStatus.class, "Status of a key found on a token"),
    TOKEN_KEY_ONBOARDING_OUTCOME(TokenKeyOnboardingOutcome.class, "Outcome of onboarding a key found on a token"),
    KEY_COMPROMISE_REASON(KeyCompromiseReason.class, "Key compromise reason"),
    TOKEN_STATUS(TokenInstanceStatus.class, "Token instance status"),
    DIGEST_ALGORITHM(DigestAlgorithm.class, "Digest algorithm"),
    RSA_SIGNATURE_SCHEME(RsaSignatureScheme.class, "RSA signature scheme"),
    RSA_ENCRYPTION_SCHEME(RsaEncryptionScheme.class, "RSA encryption scheme"),

    // compliance
    COMPLIANCE_STATUS(ComplianceStatus.class, "Compliance status"),
    COMPLIANCE_RULE_STATUS(ComplianceRuleStatus.class, "Compliance rule status"),

    // ACME
    ACME_ACCOUNT_STATUS(AccountStatus.class, "ACME Account status"), // TODO: rename to AcmeAccountStatus

    // CMP
    CMP_PROTECTION_METHOD(ProtectionMethod.class, "CMP protection method"),
    CMP_PROFILE_VARIANT(CmpProfileVariant.class, "CMP protocol variant"),

    // Protocols
    PROTOCOL_CHALLENGE_SOURCE(ProtocolChallengeSource.class, "Protocol challenge source"),
    EST_AUTHENTICATION_POLICY(EstAuthenticationPolicy.class, "EST authentication policy"),
    ACME_IDENTIFIER_MATCH_TYPE(AcmeIdentifierMatchType.class, "ACME identifier match type"),
    ACME_IDENTIFIER_AUTHORIZATION_MODE(AcmeIdentifierAuthorizationMode.class, "ACME identifier authorization mode"),

    // Attributes
    ATTRIBUTE_TYPE(AttributeType.class, "Attribute Type"),
    ATTRIBUTE_CONTENT_TYPE(AttributeContentType.class, "Attribute content type"),
    ATTRIBUTE_CONSTRAINT_TYPE(AttributeConstraintType.class, "Attribute constraint type"),
    // TODO: rename to AttributeCallbackValueTarget
    ATTRIBUTE_CALLBACK_VALUE_TARGET(AttributeValueTarget.class, "Attribute callback mapping value target"),
    PROGRAMMING_LANGUAGE(ProgrammingLanguageEnum.class, "Programming language for code block attribute"),
    ATTRIBUTE_VERSION(AttributeVersion.class, "Version of attribute"),
    PROTECTION_LEVEL(ProtectionLevel.class, "Protection level of attribute content"),

    // Scheduler
    SCHEDULER_JOB_EXECUTION_STATUS(SchedulerJobExecutionStatus.class, "Scheduled job execution status"),
    SCHEDULED_JOB_SCHEDULE_STATE(ScheduledJobScheduleState.class, "Scheduled job schedule state"),

    // notifications
    RECIPIENT_TYPE(RecipientType.class, "Recipient type"),
    NOTIFICATION_DATA_CATEGORY(NotificationDataCategory.class, "Notification data category"),

    // workflows
    TRIGGER_TYPE(TriggerType.class, "Trigger Type"),
    CONDITION_TYPE(ConditionType.class, "Condition Type"),
    EXECUTION_TYPE(ExecutionType.class, "Execution Type"),
    RESOURCE_EVENT(ResourceEvent.class, "Events available for a resource"),

    // logging
    MODULE(Module.class, "Platform module"),
    ACTOR_TYPE(ActorType.class, "Actor type"),
    AUTH_METHOD(AuthMethod.class, "Actor auth method"),
    OPERATION(Operation.class, "Log operation"),
    OPERATION_RESULT(OperationResult.class, "Log operation result"),
    LOGGING_LEVEL(LoggingLevel.class, "Logging level"),
    LOGGING_COMPONENT_TYPE(LoggingComponentType.class, "Logging component type"),
    LOGGING_UNSUPPORTED_REASON(LoggingUnsupportedReason.class, "Logging unsupported reason"),
    LOGGING_INSTANCE_ERROR(LoggingInstanceError.class, "Logging instance error"),

    // Approval
    APPROVAL_STATUS(ApprovalStatusEnum.class, "Approval Status"),

    // Secrets
    SECRET_TYPE(SecretType.class, "Secret Type"),
    KEY_STORE_TYPE(KeyStoreType.class, "Key Store Type"),
    SECRET_STATE(SecretState.class, "Secret State"),

    // Signing
    MANAGED_SIGNING_TYPE(ManagedSigningType.class, "Managed Signing Type"),
    QC_TYPE(QcType.class, "QC Type"),
    SIGNATURE_LEVEL(SignatureLevel.class, "Signature Level"),
    SIGNING_PROTOCOL(SigningProtocol.class, "Signing Protocol"),
    SIGNING_RECORD_PERSISTENCE_MODE(SigningRecordPersistenceMode.class, "Signing Record Persistence Mode"),
    SIGNING_SCHEME(SigningScheme.class, "Signing Scheme"),
    SIGNING_WORKFLOW_TYPE(SigningWorkflowType.class, "Signing Workflow Type"),
    TIMESTAMP_SOURCE_TYPE(TimestampSourceType.class, "Timestamp Source Type"),
    TSP_AUTHENTICATION_METHOD(TspAuthenticationMethod.class, "TSP Authentication Method"),

    // CBOM
    CBOM_ASSET_SYNC_STATE(CbomAssetSyncState.class, "CBOM asset sync state"),
    CBOM_SYNC_SKIP_STATE(CbomSyncSkipState.class, "CBOM sync skip state"),
    CRYPTOGRAPHIC_ASSET_TYPE(CryptographicAssetType.class, "Cryptographic asset type"),
    PQC_VERDICT(PqcVerdict.class, "PQC readiness verdict"),
    PQC_EXPLANATION_STEP_OUTCOME(PqcExplanationStepOutcome.class, "PQC explanation step outcome"),

    ;

    private static final PlatformEnum[] VALUES;

    static {
        VALUES = values();
    }

    private final String code;
    private final String label;
    private final String description;

    private final Class<? extends IPlatformEnum> enumClass;

    PlatformEnum(Class<? extends IPlatformEnum> enumClass, String label) {
        this(enumClass, label, null);
    }

    PlatformEnum(Class<? extends IPlatformEnum> enumClass, String label, String description) {
        this.enumClass = enumClass;
        this.code = openApiSchemaName(enumClass);
        this.label = label;
        this.description = description;
    }

    @Override
    @JsonValue
    public String getCode() {
        return this.code;
    }

    @Override
    public String getLabel() {
        return this.label;
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    public Class<? extends IPlatformEnum> getEnumClass() {
        return enumClass;
    }

    @JsonCreator
    public static PlatformEnum findByCode(String code) {
        return Arrays
                .stream(VALUES)
                .filter(k -> k.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new ValidationException(ValidationError.create("Unknown platform enum {}", code)));
    }

    public static PlatformEnum findByClass(Class clazz) {
        return Arrays
                .stream(VALUES)
                .filter(e -> e.enumClass.equals(clazz))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        String.format("Unknown platform enum for class %s.", clazz)));
    }

    private static String openApiSchemaName(Class<? extends IPlatformEnum> enumClass) {
        Schema schema = enumClass.getAnnotation(Schema.class);
        return schema != null && !schema.name().isBlank() ? schema.name() : enumClass.getSimpleName();
    }
}
