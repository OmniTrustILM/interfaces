package com.otilm.api.interfaces.core.web;

import com.otilm.api.model.client.auth.RoleRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** An update answers 200 to a different name and keeps the old one, so only the contract can tell the caller. */
class RoleManagementControllerDocTest {

    @Test
    void describesNameAsIgnored_whenRoleIsUpdated() throws Exception {
        // given
        var updateRole = RoleManagementController.class.getMethod("updateRole", String.class, RoleRequestDto.class);

        // when
        String description = updateRole.getAnnotation(Operation.class).description();

        // then
        assertTrue(description.contains("`name`") && description.contains("ignored"), description);
    }

    @Test
    void describesUpdateAsIgnoringTheName_whenFieldIsSharedWithCreate() throws Exception {
        // given
        var name = RoleRequestDto.class.getDeclaredField("name");

        // when
        String description = name.getAnnotation(Schema.class).description();

        // then
        assertTrue(description.contains("update ignores it"), description);
    }
}
