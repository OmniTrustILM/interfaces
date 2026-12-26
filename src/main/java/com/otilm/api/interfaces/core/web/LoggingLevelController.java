package com.otilm.api.interfaces.core.web;

import com.otilm.api.exception.NotFoundException;
import com.otilm.api.interfaces.AuthProtectedController;
import com.otilm.api.model.client.connector.v2.LoggingLevelRequestDto;
import com.otilm.api.model.common.ErrorMessageDto;
import com.otilm.api.model.core.settings.logging.LoggingComponentDto;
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
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/v1/settings/logging/levels")
@Tag(name = "Logging Levels",
        description = "Reads and changes the log levels of Core, of the other platform services and of connectors "
                + "while they run")
public interface LoggingLevelController extends AuthProtectedController {

    @Operation(summary = "List the log levels of components", description = """
            Returns Core, the other platform services and the connectors, each with its desired level and its \
            running instances. A component whose level cannot be set has `supported` set to `false` and states the \
            reason in `unsupportedReason`.

            **Authorization:** gated by `LIST` over settings.""")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Components retrieved")})
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    List<LoggingComponentDto> listLoggingLevels();

    @Operation(summary = "Set the log level of a component", description = """
            Replaces the desired level of the component and its time limit. Without `expiresIn`, the level applies \
            until it is reset. The component `core` accepts `TRACE`, `DEBUG` and `INFO` only.

            **Authorization:** gated by `UPDATE` over settings.""")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Desired level set"),
            @ApiResponse(responseCode = "404", description = "Component not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "422",
                    description = "The component is not supported or does not accept the level, `level` is missing, "
                            + "or `expiresIn` is not positive or is above 30 days",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @PutMapping(path = "/{componentId}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    LoggingComponentDto setLoggingLevel(
            @Parameter(description = "Component identifier") @PathVariable String componentId,
            @Valid @RequestBody LoggingLevelRequestDto request) throws NotFoundException;

    @Operation(summary = "Reset the log level of a component", description = """
            Removes the desired level of the component. The component returns to its default level.

            **Authorization:** gated by `UPDATE` over settings.""")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Desired level removed"),
            @ApiResponse(responseCode = "404", description = "Component not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "422", description = "The component is not supported",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @DeleteMapping(path = "/{componentId}", produces = MediaType.APPLICATION_JSON_VALUE)
    LoggingComponentDto resetLoggingLevel(
            @Parameter(description = "Component identifier") @PathVariable String componentId) throws NotFoundException;

    @Operation(summary = "Set the log level of all components", description = """
            Sets the same level and time limit for all components in one request. It replaces the desired level of \
            every component that is supported at the time of the request and accepts the level.

            - Without `expiresIn`, the level applies until it is reset.
            - Components that are not supported are skipped.
            - The component `core` is skipped for `WARN` and `ERROR`.
            - A component that is added or becomes supported later is not affected.

            **Authorization:** gated by `UPDATE` over settings.""")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Desired levels set"),
            @ApiResponse(responseCode = "422",
                    description = "`level` is missing, or `expiresIn` is not positive or is above 30 days",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    List<LoggingComponentDto> setAllLoggingLevels(@Valid @RequestBody LoggingLevelRequestDto request);

    @Operation(summary = "Reset the log levels of all components", description = """
            Removes every desired level. The components return to their default levels.

            **Authorization:** gated by `UPDATE` over settings.""")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Desired levels removed")})
    @DeleteMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    List<LoggingComponentDto> resetAllLoggingLevels();
}
