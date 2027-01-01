package com.otilm.api.interfaces.core.web;

import com.otilm.api.model.client.auth.RoleRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** An update answers 200 to a different name and keeps the old one, so only the contract can tell the caller. */
class RoleManagementControllerDocTest {

    @Test
    void statesThatNameIsIgnored_onTheUpdateOperation() throws Exception {
        String description = RoleManagementController.class
                .getMethod("updateRole", String.class, RoleRequestDto.class)
                .getAnnotation(Operation.class)
                .description();

        assertTrue(description.contains("`name`") && description.contains("ignored"), description);
    }

    @Test
    void statesThatUpdateIgnoresIt_onTheNameField() throws Exception {
        String description = RoleRequestDto.class.getDeclaredField("name").getAnnotation(Schema.class).description();

        assertTrue(description.contains("update ignores it"), description);
    }
}
