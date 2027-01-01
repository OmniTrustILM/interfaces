package com.otilm.api.interfaces.core.local;

import com.otilm.api.exception.AlreadyExistException;
import com.otilm.api.exception.AttributeException;
import com.otilm.api.exception.NotFoundException;
import com.otilm.api.interfaces.NoAuthController;
import com.otilm.api.model.client.auth.AddUserRequestDto;
import com.otilm.api.model.common.AuthenticationServiceExceptionDto;
import com.otilm.api.model.common.ErrorMessageDto;
import com.otilm.api.model.core.auth.UserDetailDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/v1/local")
@Tag(name = "Local operations", description = "API only accessible from localhost")
public interface LocalController extends NoAuthController {

    @Operation(summary = "Create Administrator")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Admin created"),
            @ApiResponse(responseCode = "409", description = "A user with the requested `username` already exists",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "422", description = """
                    The user is not created, for one of these reasons:

                    - The `username` is missing, or the `email` is not valid.
                    - The certificate is archived, not issued, or assigned to another user.
                    - The certificate in `certificateData` is expired or not valid yet.
                    - A value in `customAttributes` or `certificateCustomAttributes` is missing or not valid.
                    """,
                    content = {
                            @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                                    examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}),
                            @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = AuthenticationServiceExceptionDto.class))})})
    @PostMapping(path = "/admins", consumes = {"application/json"}, produces = {"application/json"})
    ResponseEntity<UserDetailDto> addAdmin(@RequestBody AddUserRequestDto request) throws CertificateException,
            NotFoundException, NoSuchAlgorithmException, AlreadyExistException, AttributeException;
}
