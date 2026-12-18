package com.otilm.api.clients.signing.v2;

import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;

/**
 * The content-signing connector routes, defined once so the REST and MQ clients cannot drift apart.
 */
@SuppressWarnings("java:S1075") // contract paths, not configurable URIs
public final class ContentSigningPaths {

    public static final String BASE = "/v2/signatureProvider/contentSigning";

    private ContentSigningPaths() {
    }

    public static String operation(SignatureFormattingOperation operation) {
        return BASE + "/" + operation.getCode();
    }
}
