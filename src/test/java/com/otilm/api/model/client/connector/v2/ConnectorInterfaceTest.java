package com.otilm.api.model.client.connector.v2;

import com.otilm.api.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConnectorInterfaceTest {

    @Test
    void keyLifecycle_isAFunctionalInterfaceFoundByItsCode() {
        // given
        String code = "keyLifecycle";

        // when
        ConnectorInterface found = ConnectorInterface.findByCode(code);

        // then
        assertEquals(ConnectorInterface.KEY_LIFECYCLE, found);
        assertEquals(code, found.getCode());
        assertEquals(ConnectorInterface.InterfaceCategory.FUNCTIONAL, found.getCategory());
    }

    @Test
    void findsCommonLoggingInterface_whenCodeIsLogging() {
        // given — the logging interface is registered under its code

        // when
        ConnectorInterface found = ConnectorInterface.findByCode("logging");

        // then
        assertEquals(ConnectorInterface.LOGGING, found);
        assertEquals(ConnectorInterface.InterfaceCategory.COMMON, found.getCategory());
        assertEquals("**Logging** (common)", found.getReferenceDescription());
    }

    @Test
    void findByCode_refusesAnUnknownCode() {
        // given
        String unknownCode = "keyLifecycl";

        // when
        Executable lookup = () -> ConnectorInterface.findByCode(unknownCode);

        // then
        assertThrows(ValidationException.class, lookup);
    }

    @Test
    void referenceDescription_namesTheCategoryOfAnUndescribedInterface() {
        // when
        String referenceDescription = ConnectorInterface.INFO.getReferenceDescription();

        // then
        assertEquals("**Info** (common)", referenceDescription);
    }

    @Test
    void referenceDescription_followsTheCategoryWithTheDescription() {
        // when
        String referenceDescription = ConnectorInterface.KEY_LIFECYCLE.getReferenceDescription();

        // then
        assertEquals("**Key Lifecycle** (functional). Key lifecycle hooks for binding and certifying keys under a "
                + "signature activation module.", referenceDescription);
    }
}
