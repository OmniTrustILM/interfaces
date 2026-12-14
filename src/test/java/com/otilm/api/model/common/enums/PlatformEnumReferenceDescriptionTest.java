package com.otilm.api.model.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlatformEnumReferenceDescriptionTest {

    private enum Letter implements IPlatformEnum {
        ALPHA("alpha", "Alpha", "First letter of the alphabet."),
        BETA("beta", "Beta", null),
        GAMMA("gamma", "Gamma", " ");

        private final String code;
        private final String label;
        private final String description;

        Letter(String code, String label, String description) {
            this.code = code;
            this.label = label;
            this.description = description;
        }

        @Override
        @JsonValue
        public String getCode() {
            return code;
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public String getDescription() {
            return description;
        }
    }

    @Test
    void describedValueShowsItsLabelInBoldFollowedByItsDescription() {
        // when
        String referenceDescription = Letter.ALPHA.getReferenceDescription();

        // then
        assertEquals("**Alpha**. First letter of the alphabet.", referenceDescription);
    }

    @Test
    void valueWithoutDescriptionShowsOnlyItsLabelInBold() {
        // when
        String referenceDescription = Letter.BETA.getReferenceDescription();

        // then
        assertEquals("**Beta**", referenceDescription);
    }

    @Test
    void valueWithBlankDescriptionShowsOnlyItsLabelInBold() {
        // when
        String referenceDescription = Letter.GAMMA.getReferenceDescription();

        // then
        assertEquals("**Gamma**", referenceDescription);
    }
}
