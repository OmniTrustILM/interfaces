package com.otilm.api.model.connector.signatures.formatting.v2;

/**
 * The front end keys its own attribute panes by these group codes, so a formatting connector's attribute carrying one
 * would land in a platform pane.
 */
public final class ReservedAttributeGroups {

    public static final String PREFIX = "__";

    private ReservedAttributeGroups() {
    }

    /** Whether the given {@code properties.group} code belongs to the platform. */
    public static boolean isReserved(String group) {
        return group != null && group.startsWith(PREFIX);
    }
}
