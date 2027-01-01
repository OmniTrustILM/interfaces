package com.otilm.api.interfaces.core.web;

import com.otilm.api.exception.AlreadyExistException;
import com.otilm.api.exception.AttributeException;
import com.otilm.api.exception.NotFoundException;
import com.otilm.api.interfaces.AuthProtectedController;
import com.otilm.api.model.client.auth.AddUserRequestDto;
import com.otilm.api.model.client.auth.UpdateUserRequestDto;
import com.otilm.api.model.client.auth.UserIdentificationRequestDto;
import com.otilm.api.model.common.AuthenticationServiceExceptionDto;
import com.otilm.api.model.common.ErrorMessageDto;
import com.otilm.api.model.core.auth.RoleDto;
import com.otilm.api.model.core.auth.SubjectPermissionsDto;
import com.otilm.api.model.core.auth.UserDetailDto;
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
import jakarta.validation.Valid;
import java.security.cert.CertificateException;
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

@RequestMapping("/v1/users")
@Tag(name = "User Management", description = """
        User Management API

        Some refusals with status `400` have the media type `application/problem+json`. Their body is an object with the
        fields `statusCode`, `code` and `message`.
        """)
public interface UserManagementController extends AuthProtectedController {

    @Operation(summary = "List Users")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "List of users fetched")})
    @GetMapping(produces = {"application/json"})
    List<UserDto> listUsers();

    @Operation(summary = "Get user details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User details retrieved"),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @GetMapping(path = "/{userUuid}", produces = {"application/json"})
    UserDetailDto getUser(@Parameter(description = "User UUID") @PathVariable String userUuid) throws NotFoundException;

    @Operation(summary = "Create User")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created"),
            @ApiResponse(responseCode = "404", description = "Group, Certificate or Attribute definition not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "409", description = "A user with the requested `username` already exists",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "422", description = """
                    The request is refused for one of these reasons:

                    - The `username` is missing, or the `email` is not valid.
                    - The certificate is archived, not issued, or assigned to another user.
                    - The certificate in `certificateData` is expired or not valid yet.
                    - A value in `customAttributes` or `certificateCustomAttributes` is missing or not valid.
                    - A custom attribute in `customAttributes` is disabled or not available for users, or one in
                      `certificateCustomAttributes` is disabled or not available for certificates.
                    - The caller may not set a custom attribute in `customAttributes`. This is checked before
                      anything is saved, including the certificate in `certificateData`.
                    - The caller may not set a custom attribute in `certificateCustomAttributes`, and the
                      certificate is not in the inventory yet.
                    """,
                    content = {
                            @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                                    examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}),
                            @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))})})
    @PostMapping(consumes = {"application/json"}, produces = {"application/json"})
    ResponseEntity<UserDetailDto> createUser(@RequestBody @Valid AddUserRequestDto request)
            throws AlreadyExistException, NotFoundException, CertificateException, AttributeException;

    @Operation(summary = "Update User")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User details updated"),
            @ApiResponse(responseCode = "404",
                    description = "User, Group, Certificate or Attribute definition not found",
                    content = {
                            @Content(schema = @Schema(implementation = ErrorMessageDto.class)),
                            @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))}),
            @ApiResponse(responseCode = "422", description = """
                    The request is refused for one of these reasons:

                    - The `email` is not valid.
                    - The certificate is archived, not issued, or assigned to another user.
                    - The certificate in `certificateData` is expired or not valid yet.
                    - A value in `customAttributes` or `certificateCustomAttributes` is missing or not valid.
                    - A custom attribute in `customAttributes` is disabled or not available for users, or one in
                      `certificateCustomAttributes` is disabled or not available for certificates.
                    - The caller may not set a custom attribute in `customAttributes`. This is checked before
                      anything is saved, including the certificate in `certificateData`.
                    - The caller may not set a custom attribute in `certificateCustomAttributes`, and the
                      certificate is not in the inventory yet.
                    """,
                    content = {
                            @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                                    examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}),
                            @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))})})
    @PutMapping(path = "/{userUuid}", consumes = {"application/json"}, produces = {"application/json"})
    UserDetailDto updateUser(@Parameter(description = "User UUID") @PathVariable String userUuid,
            @RequestBody @Valid UpdateUserRequestDto request)
            throws NotFoundException, CertificateException, AttributeException;

    @Operation(summary = "Enable User")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User enabled"),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))),
            @ApiResponse(responseCode = "422", description = "The user is a system user, whose state cannot be changed",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @PatchMapping(path = "/{userUuid}/enable", produces = {"application/json"})
    UserDetailDto enableUser(@Parameter(description = "User UUID") @PathVariable String userUuid)
            throws NotFoundException;

    @Operation(summary = "Disable User")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User disabled"),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))),
            @ApiResponse(responseCode = "422", description = "The user is a system user, whose state cannot be changed",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @PatchMapping(path = "/{userUuid}/disable", produces = {"application/json"})
    UserDetailDto disableUser(@Parameter(description = "User UUID") @PathVariable String userUuid)
            throws NotFoundException;

    @Operation(summary = "Delete User")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted"),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class)))})
    @DeleteMapping(path = "/{userUuid}", produces = {"application/json"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteUser(@Parameter(description = "User UUID") @PathVariable String userUuid) throws NotFoundException;

    @Operation(summary = "Get User Roles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User roles retrieved"),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class)))})
    @GetMapping(path = "/{userUuid}/roles", produces = {"application/json"})
    List<RoleDto> getUserRoles(@Parameter(description = "User UUID") @PathVariable String userUuid)
            throws NotFoundException;

    @Operation(summary = "Update roles of User", description = """
            Replaces the roles of the user. Roles that the request does not contain are removed from the user.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User roles updated"),
            @ApiResponse(responseCode = "404", description = "User or Role not found",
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
    @PatchMapping(path = "/{userUuid}/roles", consumes = {"application/json"}, produces = {"application/json"})
    UserDetailDto updateRoles(@Parameter(description = "User UUID") @PathVariable String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Role UUIDs", content = @Content(
                    array = @ArraySchema(schema = @Schema(implementation = String.class)),
                    examples = {
                            @ExampleObject(
                                    value = "[\"c2f685d4-6a3e-11ec-90d6-0242ac120003\",\"b9b09548-a97c-4c6a-a06a-e4ee6fc2da98\"]")})) @RequestBody List<String> roleUuids)
            throws NotFoundException;

    @Operation(summary = "Add role to User")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User roles updated"),
            @ApiResponse(responseCode = "404", description = "User or Role not found",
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
    @PutMapping(path = "/{userUuid}/roles/{roleUuid}", consumes = {"application/json"}, produces = {"application/json"})
    UserDetailDto addRole(@Parameter(description = "User UUID") @PathVariable String userUuid,
            @Parameter(description = "Role UUID") @PathVariable String roleUuid) throws NotFoundException;

    @Operation(summary = "Remove role from User")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User roles removed"),
            @ApiResponse(responseCode = "404", description = "User or Role not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))),
            @ApiResponse(responseCode = "422", description = "The user is a system user, which must keep its own role",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @DeleteMapping(path = "/{userUuid}/roles/{roleUuid}", produces = {"application/json"})
    UserDetailDto removeRole(@Parameter(description = "User UUID") @PathVariable String userUuid,
            @Parameter(description = "Role UUID") @PathVariable String roleUuid) throws NotFoundException;

    @Operation(summary = "Get User permissions")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User permissions retrieved"),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class)))})
    @GetMapping(path = "/{userUuid}/permissions", produces = {"application/json"})
    SubjectPermissionsDto getPermissions(@Parameter(description = "User UUID") @PathVariable String userUuid)
            throws NotFoundException;

    @Operation(summary = "Identify User")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User identified"),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))),
            @ApiResponse(responseCode = "422",
                    description = "The request has neither a certificate nor a readable token, or the identity is refused",
                    content = {
                            @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                                    examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}),
                            @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))})})
    @PostMapping(path = "/identify", consumes = {"application/json"}, produces = {"application/json"})
    UserDetailDto identifyUser(@RequestBody UserIdentificationRequestDto request)
            throws NotFoundException, CertificateException;

}
