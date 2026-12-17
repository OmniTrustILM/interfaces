package com.otilm.api.interfaces.core.web;

import com.otilm.api.exception.NotFoundException;
import com.otilm.api.exception.SchedulerException;
import com.otilm.api.interfaces.AuthProtectedController;
import com.otilm.api.model.common.ErrorMessageDto;
import com.otilm.api.model.core.scheduler.PaginationRequestDto;
import com.otilm.api.model.core.scheduler.ScheduledJobDetailDto;
import com.otilm.api.model.core.scheduler.ScheduledJobHistoryResponseDto;
import com.otilm.api.model.core.scheduler.ScheduledJobsResponseDto;
import com.otilm.api.model.scheduler.UpdateScheduledJob;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

@RequestMapping("/v1/scheduler/jobs")
@Tag(name = "Scheduled Jobs Management", description = "Scheduled Jobs Management API")
public interface SchedulerController extends AuthProtectedController {

    @Operation(summary = "List of scheduled jobs")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "List of scheduled jobs fetched")})
    @GetMapping(produces = {"application/json"})
    ScheduledJobsResponseDto listScheduledJobs(@Parameter(in = ParameterIn.QUERY) PaginationRequestDto pagination);

    @Operation(summary = "Scheduled job detail")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Scheduled job detail retrieved"),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @GetMapping(path = "/{uuid}", produces = {"application/json"})
    ScheduledJobDetailDto getScheduledJobDetail(
            @Parameter(description = "Scheduled job UUID") @PathVariable String uuid) throws NotFoundException;

    @Operation(summary = "Edit Scheduled job")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Scheduled job updated"),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "422", description = "Unprocessable Content",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @PutMapping(path = "/{uuid}", consumes = {"application/json"}, produces = {"application/json"})
    ScheduledJobDetailDto updateScheduledJob(@Parameter(description = "Scheduled job UUID") @PathVariable String uuid,
            @Valid @RequestBody UpdateScheduledJob request) throws NotFoundException, SchedulerException;

    @Operation(summary = "Delete Scheduled job")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Scheduled job deleted"),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @DeleteMapping(path = "/{uuid}", produces = {"application/json"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteScheduledJob(@Parameter(description = "Scheduled job UUID") @PathVariable String uuid)
            throws NotFoundException;

    @Operation(summary = "Scheduled job history")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Scheduled job history retrieved"),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @GetMapping(path = "/{uuid}/history", produces = {"application/json"})
    ScheduledJobHistoryResponseDto getScheduledJobHistory(
            @Parameter(in = ParameterIn.QUERY) PaginationRequestDto pagination,
            @Parameter(description = "Scheduled job UUID") @PathVariable String uuid) throws NotFoundException;

    @Operation(summary = "Enabling of Scheduled job")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Scheduled job enabled"),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @PatchMapping(path = "/{uuid}/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void enableScheduledJob(@Parameter(description = "Scheduled job UUID") @PathVariable String uuid)
            throws NotFoundException, SchedulerException;

    @Operation(summary = "Disabling of Scheduled job")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Scheduled job disabled"),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @PatchMapping(path = "/{uuid}/disable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void disableScheduledJob(@Parameter(description = "Scheduled job UUID") @PathVariable String uuid)
            throws NotFoundException, SchedulerException;

}
