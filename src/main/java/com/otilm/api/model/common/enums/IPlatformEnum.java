package com.otilm.api.model.common.enums;

import java.io.Serializable;

public interface IPlatformEnum extends Serializable {

    String name();

    String getCode();

    String getLabel();

    String getDescription();

    /** Markdown shown beside this value in the API reference. */
    default String getReferenceDescription() {
        return headingWithDescription("**" + getLabel() + "**");
    }

    default boolean hasDescription() {
        return getDescription() != null && !getDescription().isBlank();
    }

    default String headingWithDescription(String heading) {
        return hasDescription() ? heading + ". " + getDescription() : heading;
    }

}
