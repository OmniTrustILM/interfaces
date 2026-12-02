package com.otilm.api.clients.signing.v2;

import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;

/**
 * The content-signing connector routes, defined once so the REST and MQ clients cannot drift apart.
 */
@SuppressWarnings("java:S1075") // contract paths, not configurable URIs
public final class ContentSigningPaths {

    public static final String BASE = "/v2/signatureProvider/contentSigning";

    /** Reports the status of an asynchronous {@code extendToLevel}. */
    public static final String EXTEND_TO_LEVEL_STATUS = operation(SignatureFormattingOperation.EXTEND_TO_LEVEL)
            + "/status";

    /** Cancels an asynchronous {@code extendToLevel}. */
    public static final String EXTEND_TO_LEVEL_CANCEL = operation(SignatureFormattingOperation.EXTEND_TO_LEVEL)
            + "/cancel";

    private ContentSigningPaths() {
    }

    /**
     * The route an operation is posted to. Several operations share a Java signature, so a hand-written route naming
     * the wrong one would compile and return the expected type.
     */
    public static String operation(SignatureFormattingOperation operation) {
        return BASE + "/" + operation.getCode();
    }
}
