package com.otilm.api.clients.signing.v2;

import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * The signatureFormatting v2 configuration routes of a content-signing connector, defined once so the REST and MQ
 * clients cannot drift apart.
 */
@SuppressWarnings("java:S1075") // contract paths, not configurable URIs
public final class SignatureFormattingPaths {

    private static final String ATTRIBUTES_SEGMENT = "/attributes";

    public static final String BASE = "/v2/signatureProvider/formatting";

    public static final String DECLARATION = BASE + "/declaration";

    public static final String FAMILY_PARAMETER = "family";

    /** Profile-wide route, spanning every operation the profile reaches. */
    public static final String VALIDATE_PROFILE = BASE + "/validateProfile";

    private SignatureFormattingPaths() {
    }

    /** The attribute schema route for an operation, with the family as its encoded query parameter. */
    public static String attributes(SignatureFormattingOperation operation, String family) {
        return attributesPath(operation) + "?" + FAMILY_PARAMETER + "="
                + URLEncoder.encode(family, StandardCharsets.UTF_8);
    }

    /** The attribute schema route of an operation without its query, for a stub that matches the path alone. */
    public static String attributesPath(SignatureFormattingOperation operation) {
        return BASE + "/" + operation.getCode() + ATTRIBUTES_SEGMENT;
    }
}
