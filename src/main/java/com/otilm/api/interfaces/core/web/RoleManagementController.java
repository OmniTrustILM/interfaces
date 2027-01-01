package com.otilm.api.interfaces.core.web;

import com.otilm.api.exception.AlreadyExistException;
import com.otilm.api.exception.AttributeException;
import com.otilm.api.exception.NotFoundException;
import com.otilm.api.interfaces.AuthProtectedController;
import com.otilm.api.model.client.auth.RoleRequestDto;
import com.otilm.api.model.common.AuthenticationServiceExceptionDto;
import com.otilm.api.model.common.ErrorMessageDto;
import com.otilm.api.model.core.auth.ObjectPermissionsDto;
import com.otilm.api.model.core.auth.ObjectPermissionsRequestDto;
import com.otilm.api.model.core.auth.ResourcePermissionsDto;
import com.otilm.api.model.core.auth.RoleDetailDto;
import com.otilm.api.model.core.auth.RoleDto;
import com.otilm.api.model.core.auth.RolePermissionsRequestDto;
import com.otilm.api.model.core.auth.SubjectPermissionsDto;
import com.otilm.api.model.core.auth.UserDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

@RequestMapping("/v1/roles")
@Tag(name = "Role Management", description = """
        Role Management API

        Some refusals with status `400` have the media type `application/problem+json`. Their body is an object with the
        fields `statusCode`, `code` and `message`.
        """)
public interface RoleManagementController extends AuthProtectedController {

    @Operation(summary = "List Roles")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "List of roles fetched")})
    @GetMapping(produces = {"application/json"})
    List<RoleDto> listRoles();

    @Operation(summary = "Get role details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role details retrieved"),
            @ApiResponse(responseCode = "404", description = "Role not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class)))})
    @GetMapping(path = "/{roleUuid}", produces = {"application/json"})
    RoleDetailDto getRole(@Parameter(description = "Role UUID") @PathVariable String roleUuid) throws NotFoundException;

    @Operation(summary = "Create Role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Role created"),
            @ApiResponse(responseCode = "409", description = "A role with the requested `name` already exists",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "422", description = """
                    The request is refused for one of these reasons:

                    - The `name` is missing, or the `email` is not valid.
                    - A value in `customAttributes` is missing or not valid.
                    - A custom attribute in `customAttributes` is disabled or not available for roles.
                    - The caller may not set a custom attribute in `customAttributes`. This is checked before
                      the role is saved.
                    """,
                    content = {
                            @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                                    examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}),
                            @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))})})
    @PostMapping(consumes = {"application/json"}, produces = {"application/json"})
    ResponseEntity<RoleDetailDto> createRole(@RequestBody RoleRequestDto request)
            throws AlreadyExistException, NotFoundException, AttributeException;

    @Operation(summary = "Update Role", description = """
            Replaces the description, the email and the custom attributes of the role. Those that the request leaves out
            are cleared, except custom attributes that the caller is not allowed to change.

            The name of a role cannot change after the role is created. The request can leave `name` out. A different
            `name` is ignored, and the response contains the current one.

            An update of a system role is refused with status `400`, and nothing changes.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role details updated"),
            @ApiResponse(responseCode = "404", description = "Role not found",
                    content = {
                            @Content(schema = @Schema(implementation = ErrorMessageDto.class)),
                            @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))}),
            @ApiResponse(responseCode = "422", description = """
                    The request is refused for one of these reasons:

                    - The `email` is not valid.
                    - A value in `customAttributes` is missing or not valid.
                    - A custom attribute in `customAttributes` is disabled or not available for roles.
                    - The caller may not set a custom attribute in `customAttributes`. This is checked before
                      the role is saved.
                    """,
                    content = {
                            @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                                    examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}),
                            @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))})})
    @PutMapping(path = "/{roleUuid}", consumes = {"application/json"}, produces = {"application/json"})
    RoleDetailDto updateRole(@Parameter(description = "Role UUID") @PathVariable String roleUuid,
            @RequestBody RoleRequestDto request) throws NotFoundException, AttributeException;

    @Operation(summary = "Delete Role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Role deleted"),
            @ApiResponse(responseCode = "404", description = "Role not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class)))})
    @DeleteMapping(path = "/{roleUuid}", produces = {"application/json"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteRole(@Parameter(description = "Role UUID") @PathVariable String roleUuid) throws NotFoundException;

    @Operation(summary = "Get Role Users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role users retrieved"),
            @ApiResponse(responseCode = "404", description = "Role not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class)))})
    @GetMapping(path = "/{roleUuid}/users", produces = {"application/json"})
    List<UserDto> getRoleUsers(@Parameter(description = "Role UUID") @PathVariable String roleUuid)
            throws NotFoundException;

    @Operation(summary = "Update users of Role", description = """
            Replaces the users of the role. Users that the request does not contain lose the role.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role users updated"),
            @ApiResponse(responseCode = "404", description = "Role or User not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))),
            @ApiResponse(responseCode = "422",
                    description = """
                            Nothing changes, for one of these reasons:

                            - A system user holds only its own role, and that role has no other members.
                            - The role allows access to all resources, would be newly assigned, and the caller does not have that
                              access.
                            """,
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @PatchMapping(path = "/{roleUuid}/users", consumes = {"application/json"}, produces = {"application/json"})
    RoleDetailDto updateUsers(@Parameter(description = "Role UUID") @PathVariable String roleUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "User UUIDs", content = @Content(
                    array = @ArraySchema(schema = @Schema(implementation = String.class)),
                    examples = {
                            @ExampleObject(
                                    value = "[\"c2f685d4-6a3e-11ec-90d6-0242ac120003\",\"b9b09548-a97c-4c6a-a06a-e4ee6fc2da98\"]")})) @RequestBody List<String> userUuids)
            throws NotFoundException;

    @Operation(summary = "Get Permissions of a Role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role permissions retrieved"),
            @ApiResponse(responseCode = "404", description = "Role not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class)))})
    @GetMapping(path = "/{roleUuid}/permissions", produces = {"application/json"})
    SubjectPermissionsDto getRolePermissions(@Parameter(description = "Role UUID") @PathVariable String roleUuid)
            throws NotFoundException;

    @Operation(summary = "Save permissions of Role", description = """
            Replaces the permissions of the role:

            - Permissions for resources and actions that the request does not contain are removed.
            - Object permissions of a resource are replaced only when its entry contains `objects`.

            Object permissions for a resource that does not support them are refused with status `400`, and nothing
            is saved.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role permissions saved"),
            @ApiResponse(responseCode = "404", description = "Role, resource or action not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))),
            @ApiResponse(responseCode = "422", description = """
                    Nothing is saved, for one of these reasons:

                    - A required field is missing: `allowAllResources`, or `name` or `allowAllActions` of an entry in
                      `resources`, or `uuid` or `name` of an entry in `objects`. The message names the field.
                    - The `uuid` of an entry in `objects` is not valid.
                    - The role is a system role, whose permissions cannot be changed.
                    """, content = {
                    @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {
                                    @ExampleObject(value = "[\"Field 'resources[0].allowAllActions' is required\"]")}),
                    @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))})})
    @PostMapping(path = "/{roleUuid}/permissions", consumes = {"application/json"}, produces = {"application/json"})
    SubjectPermissionsDto savePermissions(@Parameter(description = "Role UUID") @PathVariable String roleUuid,
            @RequestBody RolePermissionsRequestDto request) throws NotFoundException;

    @Operation(summary = "Get Resources of a Role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role resources retrieved"),
            @ApiResponse(responseCode = "404", description = "Role or resource not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class)))})
    @GetMapping(path = "/{roleUuid}/permissions/{resourceUuid}", produces = {"application/json"})
    ResourcePermissionsDto getRoleResourcePermissions(
            @Parameter(description = "Role UUID") @PathVariable String roleUuid,
            @Parameter(description = "Resource UUID") @PathVariable String resourceUuid) throws NotFoundException;

    @Operation(summary = "Get Resource Objects of a Role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Resource Objects retrieved"),
            @ApiResponse(responseCode = "404", description = "Role or resource not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class)))})
    @GetMapping(path = "/{roleUuid}/permissions/{resourceUuid}/objects", produces = {"application/json"})
    List<ObjectPermissionsDto> getResourcePermissionObjects(
            @Parameter(description = "Role UUID") @PathVariable String roleUuid,
            @Parameter(description = "Resource UUID") @PathVariable String resourceUuid) throws NotFoundException;

    @Operation(summary = "Save Resource Objects of a Role", description = """
            Replaces all object permissions of the role for the resource. Permissions for objects that the request
            does not contain are removed.

            Object permissions for a resource that does not support them are refused with status `400`, and nothing
            is saved.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Resource Objects saved"),
            @ApiResponse(responseCode = "404", description = "Role, resource or action not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))),
            @ApiResponse(responseCode = "422", description = """
                    Nothing is saved, for one of these reasons:

                    - The `uuid` or `name` of an entry is missing, or the `uuid` is not valid.
                    - The role is a system role, whose permissions cannot be changed.
                    """,
                    content = {
                            @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                                    examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}),
                            @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))})})
    @PostMapping(path = "/{roleUuid}/permissions/{resourceUuid}/objects", consumes = {"application/json"},
            produces = {"application/json"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void addResourcePermissionObjects(@Parameter(description = "Role UUID") @PathVariable String roleUuid,
            @Parameter(description = "Resource UUID") @PathVariable String resourceUuid,
            @RequestBody List<ObjectPermissionsRequestDto> request) throws NotFoundException;

    @Operation(summary = "Update Resource Object of a Role", description = """
            Replaces the permissions of the role for the object.

            Object permissions for a resource that does not support them are refused with status `400`, and nothing
            is saved.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Resource Object updated"),
            @ApiResponse(responseCode = "404", description = "Role, resource or action not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))),
            @ApiResponse(responseCode = "422", description = """
                    Nothing is saved, for one of these reasons:

                    - The `uuid` or `name` of the object is missing, or the `uuid` is not valid.
                    - The role is a system role, whose permissions cannot be changed.
                    """,
                    content = {
                            @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                                    examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}),
                            @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))})})
    @PutMapping(path = "/{roleUuid}/permissions/{resourceUuid}/objects/{objectUuid}", consumes = {"application/json"},
            produces = {"application/json"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void updateResourcePermissionObjects(@Parameter(description = "Role UUID") @PathVariable String roleUuid,
            @Parameter(description = "Resource UUID") @PathVariable String resourceUuid,
            @Parameter(description = "Object UUID") @PathVariable String objectUuid,
            @RequestBody ObjectPermissionsRequestDto request) throws NotFoundException;

    @Operation(summary = "Remove Resource Object from a Role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Resource Object removed"),
            @ApiResponse(responseCode = "404", description = "Role or resource not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))),
            @ApiResponse(responseCode = "422",
                    description = "The role is a system role, whose permissions cannot be changed",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @DeleteMapping(path = "/{roleUuid}/permissions/{resourceUuid}/objects/{objectUuid}",
            produces = {"application/json"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeResourcePermissionObjects(@Parameter(description = "Role UUID") @PathVariable String roleUuid,
            @Parameter(description = "Resource UUID") @PathVariable String resourceUuid,
            @Parameter(description = "Object UUID") @PathVariable String objectUuid) throws NotFoundException;
}
