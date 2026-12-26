package com.otilm.api.interfaces.connector.common.v2;

import com.otilm.api.model.client.connector.v2.LoggingLevelRequestDto;
import com.otilm.api.model.client.connector.v2.LoggingStateDto;
import com.otilm.api.model.common.error.ProblemDetailExtended;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/v2/logging")
@Tag(name = "Connector Logging v2",
        description = "Reads and changes the log level of a running component. A component that provides these "
                + "endpoints lists the interface `logging` with version `v2` in its information response. The endpoints "
                + "are for the platform only. Protect them in the same way as the other endpoints that the component "
                + "offers to the platform.")
public interface LoggingController extends AuthProtectedConnectorController {

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get the logging state",
            description = "Returns the level in force, the default level, the time of a scheduled return to the "
                    + "default level, and the instance that answered.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Logging state retrieved successfully")})
    LoggingStateDto getLoggingState();

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Change the log level", description = """
            Sets the level of the messages that the component itself writes. Messages of the libraries that it \
            uses keep their startup level. The request replaces the current level and any scheduled return to \
            the default level.

            - With `expiresIn`, the component returns to `defaultLevel` by itself when that time has passed.
            - Without `expiresIn`, the level stays until it is reset or the component restarts.

            The level is not saved. After a restart the component uses `defaultLevel`.""")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Log level changed successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Request body cannot be read (`errorCode` is `BAD_REQUEST`): malformed JSON, an "
                            + "unknown `level`, or an `expiresIn` that is not a duration",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "Request was read and refused (`errorCode` is `VALIDATION_FAILED`): `level` is "
                            + "missing, `expiresIn` is not positive or is above 30 days, or the component does not "
                            + "accept the level",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    LoggingStateDto setLoggingLevel(@Valid @RequestBody LoggingLevelRequestDto request);

    @DeleteMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Reset the log level",
            description = "Restores `defaultLevel` and cancels any scheduled return to it. Repeating the request has "
                    + "no further effect and does no harm.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Log level reset successfully")})
    LoggingStateDto resetLoggingLevel();
}
