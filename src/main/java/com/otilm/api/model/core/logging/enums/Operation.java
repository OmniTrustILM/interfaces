package com.otilm.api.model.core.logging.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.common.enums.IPlatformEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;

@Schema(enumAsRef = true)
public enum Operation implements IPlatformEnum {
    UNKNOWN("unknown", "Unknown"),
    LIST("list", "List"),
    DETAIL("detail", "Detail"),
    CREATE("create", "Create"),
    UPDATE("update", "Update"),
    DELETE("delete", "Delete"),
    FORCE_DELETE("forceDelete", "Force delete"),
    ADD("add", "Add"),
    REMOVE("remove", "Remove"),
    RESOLVE("resolve", "Resolve"),
    UNRESOLVE("unresolve", "Unresolve"),
    REQUEST("request", "Request"),
    REGISTER("register", "Register"),
    ENABLE("enable", "Enable"),
    DISABLE("disable", "Disable"),
    ACTIVATE("activate", "Activate"),
    DEACTIVATE("deactivate", "Deactivate"),
    LIST_ASSOCIATIONS("listAssociations", "List associations"),
    ASSOCIATE("associate", "Associate"),
    DISASSOCIATE("disassociate", "Disassociate"),
    HISTORY("history", "History"),
    SUMMARY("summary", "Summary"),
    LIST_RULES("listRules", "List rules"),
    GET_COMPLIANCE_RESULT("getComplianceResult", "Get compliance result"),
    CHECK_COMPLIANCE("checkCompliance", "Check compliance"),
    CHECK_VALIDATION("checkValidation", "Check validation"),
    ISSUE("issue", "Issue"),
    RENEW("renew", "Renew"),
    REKEY("rekey", "Rekey"),
    REVOKE("revoke", "Revoke"),
    EXPORT("export", "Export"),
    IMPORT("import", "Import"),
    ONBOARD("onboard", "Onboard"),
    INSPECT("inspect", "Inspect"),
    GET_STATUS("getStatus", "Get status"),
    GET_CONTENT("getContent", "Get content"),
    GET_CHAIN("getChain", "Get chain"),
    DOWNLOAD("download", "Download"),
    DOWNLOAD_CHAIN("downloadChain", "Download chain"),
    GET_PROTOCOL_INFO("getProtocolInfo", "Get protocol info"),
    LIST_PROTOCOL_CERTIFICATES("listProtocolCertificates", "List protocol certificates"),
    UPDATE_PROTOCOL_ISSUE_PROFILE("updateProtocolIssueProfile", "Update protocol issue profile"),
    ACTIVATE_PROTOCOL("activateProtocol", "Activate protocol"),
    DEACTIVATE_PROTOCOL("deactivateProtocol", "Deactivate protocol"),
    ACME_DIRECTORY("acmeDirectory", "ACME directory"),
    ACME_NONCE("acmeNonce", "ACME nonce"),
    ACME_KEY_ROLLOVER("acmeKeyRollover", "ACME key rollover"),
    ACME_VALIDATE("acmeValidate", "ACME validate"),
    ACME_FINALIZE("acmeFinalize", "ACME finalize"),
    SCEP_CA_CAPABILITIES("scepCaCapabilities", "SCEP CA Capabilities"),
    SCEP_CERTIFICATE_POLL("scepCertificatePoll", "SCEP Certificate Poll"),
    SCEP_TRANSACTION_CHECK("scepTransactionCheck", "SCEP Transaction check"),
    CMP_CONFIRM("cmpConfirm", "CMP confirm"),
    EST_CSR_ATTRIBUTES("estCsrAttributes", "EST CSR attributes"),
    EST_SERVER_KEY_GENERATION("estServerKeyGeneration", "EST server-side key generation"),
    UPLOAD("upload", "Upload"),
    SYNC("sync", "Sync"),
    RETRY("retry", "Retry",
            "Operator-driven retry of work the platform had given up on: it is queued to be attempted again, with a "
                    + "full budget where the work has one."),
    COMPROMISE("compromise", "Compromise"),
    DESTROY("destroy", "Destroy"),
    UPDATE_KEY_USAGE("updateKeyUsage", "Update key usage"),
    LIST_KEY_REQUEST_TYPES("listKeyRequestTypes", "List key request types"),
    ENCRYPT("encrypt", "Encrypt"),
    DECRYPT("decrypt", "Decrypt"),
    SIGN("sign", "Sign"),
    VERIFY("verify", "Verify"),
    RANDOM_DATA("randomData", "Generate random data"),
    PUSH_TO_LOCATION("pushToLocation", "Push to location"),
    REMOVE_FROM_LOCATION("removeFromLocation", "Remove from location"),
    ISSUE_IN_LOCATION("issueInLocation", "Issue in location"),
    RENEW_IN_LOCATION("renewInLocation", "Renew in location"),
    CONNECT("connect", "Connect"),
    RECONNECT("reconnect", "Reconnect"),
    CHECK_HEALTH("checkHealth", "Check health"),
    GET_CONNECTOR_INFO("getConnectorInfo", "Get Connector info"),
    STATISTICS("statistics", "Statistics"),
    APPROVE("approve", "Approve"),
    APPROVE_OVERRIDE("approveOverride", "Approve override"),
    REJECT("reject", "Reject"),
    REJECT_OVERRIDE("rejectOverride", "Reject override"),
    LOGIN("login", "Login"),
    LOGOUT("logout", "Logout"),
    AUTHENTICATION("authentication", "Authentication"),
    GET_USER_PROFILE("getUserProfile", "Get user profile"),
    UPDATE_USER_PROFILE("updateUserProfile", "Update user profile"),
    IDENTIFY("identify", "Identify"),
    MARK_AS_READ("markAsRead", "Mark as read"),
    GET_PERMISSIONS("getPermissions", "Get permissions"),
    GET_OBJECT_PERMISSIONS("getObjectPermissions", "Get object permissions"),
    UPDATE_PERMISSIONS("updatePermissions", "Update permissions"),
    UPDATE_OBJECT_PERMISSIONS("updateObjectPermissions", "Update object permissions"),
    SCHEDULE("schedule", "Schedule"),
    LIST_ATTRIBUTES("listAttributes", "List attributes"),
    LIST_RESOURCES("listResources", "List resources"),
    VALIDATE_ATTRIBUTES("validateAttributes", "Validate attributes"),
    ATTRIBUTE_CALLBACK("attributeCallback", "Attribute callback"),
    UPDATE_ATTRIBUTE_RESOURCES("updateAttributeResources", "Update attribute resources"),
    UPDATE_ATTRIBUTE_CONTENT("updateAttributeContent", "Update attribute content"),
    DELETE_ATTRIBUTE_CONTENT("deleteAttributeContent", "Delete attribute content"),
    PROMOTE_METADATA("promoteMetadata", "Promote metadata"),
    ARCHIVE("archive", "Archive certificate"),
    UNARCHIVE("unarchive", "Unarchive certificate"),
    FINALIZE_ISSUE("finalizeIssue", "Finalize certificate issuance",
            "Operator-driven finalization of an asynchronous issuance: the externally-issued "
                    + "certificate is uploaded and the certificate moves from PENDING_ISSUE to ISSUED."),
    CONFIRM_REVOKE("confirmRevoke", "Confirm certificate revocation",
            "Operator-driven confirmation of an asynchronous revocation: the certificate moves "
                    + "from PENDING_REVOKE to REVOKED."),
    STOP("stop", "Stop discovery run",
            "Suspend an in-progress discovery run, keeping already-staged items and the provider-side "
                    + "checkpoint needed to resume it."),
    RESUME("resume", "Resume discovery run", "Continue a stopped discovery run from its provider-side checkpoint."),
    CANCEL("cancel", "Cancel operation",
            "Cancel an in-flight operation: an asynchronous certificate issuance or revocation "
                    + "(PENDING_ISSUE -> FAILED, PENDING_REVOKE -> ISSUED), or a discovery run, which is "
                    + "abandoned for good."),
    PREPARE_CVCA_ROLLOVER("prepareCvcaRollover", "Prepare CVCA key rollover",
            "Stage a new key for a CVCA: the certificate of the new key and the link certificate are added to the "
                    + "inventory while the current key keeps signing."),
    ACTIVATE_CVCA_ROLLOVER("activateCvcaRollover", "Activate CVCA key rollover",
            "Make the prepared key of a CVCA the one that signs."),
    CANCEL_CVCA_ROLLOVER("cancelCvcaRollover", "Cancel CVCA key rollover",
            "Discard the prepared key of a CVCA; the current key keeps signing."),
    GET_ASSOCIATIONS("getAssociations", "Get associations"),
    LIST_VERSIONS("listVersions", "List versions"),
    GET_PROXY_INSTALLATION("getProxyInstallation", "Get proxy installation instructions"),
    REQUEST_EARLY_RENEWAL("requestEarlyRenewal", "Request early renewal"),

    // legacy
    LIST_CERTIFICATE_PROFILES("listCertificateProfiles", "List Certificate profiles"),
    LIST_CAS("listCas", "List CAs");

    private static final Operation[] VALUES;

    static {
        VALUES = values();
    }

    private final String code;
    private final String label;
    private final String description;

    Operation(String code, String label) {
        this(code, label, null);
    }

    Operation(String code, String label, String description) {
        this.code = code;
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

    @JsonCreator
    public static Operation findByCode(String code) {
        return Arrays
                .stream(VALUES)
                .filter(o -> o.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new ValidationException(ValidationError.create("Unknown Operation code {}", code)));
    }
}
