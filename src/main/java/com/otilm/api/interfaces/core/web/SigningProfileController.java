package com.otilm.api.interfaces.core.web;

import com.otilm.api.exception.AlreadyExistException;
import com.otilm.api.exception.AttributeException;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.exception.NotFoundException;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.interfaces.AuthProtectedController;
import com.otilm.api.model.client.certificate.SearchRequestDto;
import com.otilm.api.model.client.signing.profile.SigningProfileDto;
import com.otilm.api.model.client.signing.profile.SigningProfileListDto;
import com.otilm.api.model.client.signing.profile.SigningProfileRequestDto;
import com.otilm.api.model.client.signing.profile.workflow.SigningWorkflowType;
import com.otilm.api.model.client.signing.protocols.tsp.TspActivationDetailDto;
import com.otilm.api.model.common.BulkActionMessageDto;
import com.otilm.api.model.common.ErrorMessageDto;
import com.otilm.api.model.common.PaginationResponseDto;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import com.otilm.api.model.common.error.ProblemDto;
import com.otilm.api.model.common.signature.SignatureLevel;
import com.otilm.api.model.common.validation.OidFormat;
import com.otilm.api.model.common.validation.SignatureFamilyFormat;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingAttributesDto;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.SignatureFamilyDeclarationDto;
import com.otilm.api.model.core.certificate.CertificateDto;
import com.otilm.api.model.core.search.SearchFieldDataByGroupDto;
import com.otilm.api.model.core.signing.SigningProtocol;
import com.otilm.api.model.core.signing.signingrecord.SigningRecordListDto;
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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

@RequestMapping("/v1/signingProfiles")
@Tag(name = "Signing Profile Management", description = "Signing Profile Management API")
@ApiResponses(value = {
        @ApiResponse(responseCode = "404", description = "Not Found",
                content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
@Validated
public interface SigningProfileController extends AuthProtectedController {

    @Operation(operationId = "listSigningProfileSearchableFields", summary = "List search filters for Signing Profiles")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "List of search filters retrieved")})
    @GetMapping(path = "/search", produces = {MediaType.APPLICATION_JSON_VALUE})
    List<SearchFieldDataByGroupDto> getSearchableFieldInformation();

    @Operation(operationId = "listSupportedProtocols",
            summary = "List signing protocols supported for a given workflow type",
            description = "Lists the protocols a profile of this workflow type can enable. Activation can still refuse "
                    + "a protocol for the profile's signing scheme: the ILM Native API needs ILM-managed signing.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Supported protocols retrieved")})
    @GetMapping(path = "/supportedProtocols", produces = {MediaType.APPLICATION_JSON_VALUE})
    List<SigningProtocol> listSupportedProtocols(
            @Parameter(description = "Signing workflow type code (e.g. 'timestamping')",
                    required = true) @RequestParam SigningWorkflowType signingWorkflowType);

    @Operation(operationId = "listSigningProfiles", summary = "List of available Signing Profiles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Signing Profiles retrieved"),
            @ApiResponse(responseCode = "422", description = "Unprocessable Content",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @PostMapping(path = "/list", produces = {MediaType.APPLICATION_JSON_VALUE},
            consumes = {MediaType.APPLICATION_JSON_VALUE})
    PaginationResponseDto<SigningProfileListDto> listSigningProfiles(@Valid @RequestBody SearchRequestDto request);

    @Operation(operationId = "getSigningProfile",
            summary = "Details of a Signing Profile. If no specific version is provided, the latest version will be returned.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Signing Profile details retrieved")})
    @GetMapping(path = "/{uuid}", produces = {MediaType.APPLICATION_JSON_VALUE})
    SigningProfileDto getSigningProfile(@Parameter(description = "Signing Profile UUID") @PathVariable UUID uuid,
            @Parameter(in = ParameterIn.QUERY, description = "Specific version of the Signing Profile") @RequestParam(
                    required = false) Integer version)
            throws NotFoundException;

    @Operation(operationId = "createSigningProfile", summary = "Add new Signing Profile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "502", description = "Connector Error",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "503", description = "Connector Communication Error",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),

            @ApiResponse(responseCode = "201", description = "New Signing Profile added"),
            @ApiResponse(responseCode = "409", description = "Already Exists",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "422", description = "Unprocessable Content",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDto.class)))})
    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseStatus(HttpStatus.CREATED)
    SigningProfileDto createSigningProfile(@RequestBody @Valid SigningProfileRequestDto request)
            throws AlreadyExistException, AttributeException, ConnectorException, NotFoundException;

    @Operation(operationId = "updateSigningProfile", summary = "Update Signing Profile",
            description = """
                    Request to update an existing Signing Profile.
                    If there are existing Signing Records produced using this Signing Profile, creates a new version of Signing Profile.
                    Otherwise updates the latest version in-place.""")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "502", description = "Connector Error",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "503", description = "Connector Communication Error",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),

            @ApiResponse(responseCode = "200", description = "Signing Profile updated"),
            @ApiResponse(responseCode = "409", description = "Already Exists",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "422", description = "Unprocessable Content",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDto.class))),})
    @PutMapping(path = "/{uuid}", consumes = {MediaType.APPLICATION_JSON_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE})
    SigningProfileDto updateSigningProfile(@Parameter(description = "Signing Profile UUID") @PathVariable UUID uuid,
            @RequestBody @Valid SigningProfileRequestDto request)
            throws AlreadyExistException, AttributeException, ConnectorException, NotFoundException;

    @Operation(operationId = "deleteSigningProfile", summary = "Delete Signing Profile")
    @ApiResponses(value = {@ApiResponse(responseCode = "204", description = "Signing Profile deleted")})
    @DeleteMapping(path = "/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteSigningProfile(@Parameter(description = "Signing Profile UUID") @PathVariable UUID uuid)
            throws NotFoundException, ValidationException;

    @Operation(operationId = "bulkDeleteSigningProfiles", summary = "Delete multiple Signing Profiles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Signing Profiles deleted"),
            @ApiResponse(responseCode = "422", description = "Unprocessable Content",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @DeleteMapping(consumes = {MediaType.APPLICATION_JSON_VALUE}, produces = {MediaType.APPLICATION_JSON_VALUE})
    List<BulkActionMessageDto> bulkDeleteSigningProfiles(@io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Signing Profile UUIDs",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)), examples = {
                    @ExampleObject(
                            value = "[\"c2f685d4-6a3e-11ec-90d6-0242ac120003\",\"b9b09548-a97c-4c6a-a06a-e4ee6fc2da98\"]")})) @RequestBody List<UUID> uuids);

    @Operation(operationId = "enableSigningProfile", summary = "Enable Signing Profile")
    @ApiResponses(value = {@ApiResponse(responseCode = "204", description = "Signing Profile enabled")})
    @PatchMapping(path = "/{uuid}/enable", produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void enableSigningProfile(@Parameter(description = "Signing Profile UUID") @PathVariable UUID uuid)
            throws NotFoundException;

    @Operation(operationId = "bulkEnableSigningProfiles", summary = "Enable multiple Signing Profiles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Signing Profiles enabled"),
            @ApiResponse(responseCode = "422", description = "Unprocessable Content",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @PatchMapping(path = "/enable", consumes = {MediaType.APPLICATION_JSON_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE})
    List<BulkActionMessageDto> bulkEnableSigningProfiles(@io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Signing Profile UUIDs",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)), examples = {
                    @ExampleObject(
                            value = "[\"c2f685d4-6a3e-11ec-90d6-0242ac120003\",\"b9b09548-a97c-4c6a-a06a-e4ee6fc2da98\"]")})) @RequestBody List<UUID> uuids);

    @Operation(operationId = "disableSigningProfile", summary = "Disable Signing Profile",
            description = "Disable the Signing Profile.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Signing Profile disabled"),
            @ApiResponse(responseCode = "422", description = "Unprocessable Content",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @PatchMapping(path = "/{uuid}/disable", produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void disableSigningProfile(@Parameter(description = "Signing Profile UUID") @PathVariable UUID uuid)
            throws NotFoundException;

    @Operation(operationId = "bulkDisableSigningProfiles", summary = "Disable multiple Signing Profiles",
            description = "Disable the selected Signing Profiles one by one, returning a failure for each Signing "
                    + "Profile that cannot be disabled.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Signing Profiles disabled"),
            @ApiResponse(responseCode = "422", description = "Unprocessable Content",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @PatchMapping(path = "/disable", consumes = {MediaType.APPLICATION_JSON_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE})
    List<BulkActionMessageDto> bulkDisableSigningProfiles(@io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Signing Profile UUIDs",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)), examples = {
                    @ExampleObject(
                            value = "[\"c2f685d4-6a3e-11ec-90d6-0242ac120003\",\"b9b09548-a97c-4c6a-a06a-e4ee6fc2da98\"]")})) @RequestBody List<UUID> uuids);

    @Operation(operationId = "listSigningCertificates",
            summary = "Get list of certificates eligible to be used for digital signing")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "List of certificates retrieved")})
    @GetMapping(path = "/signingCertificates", produces = MediaType.APPLICATION_JSON_VALUE)
    List<CertificateDto> listSigningCertificates(
            @Parameter(description = "Signing Workflow Type") @RequestParam SigningWorkflowType signingWorkflowType,
            @Parameter(
                    description = "When true and signingWorkflowType is TIMESTAMPING, restricts results to certificates that satisfy ETSI EN 319 421 qualified timestamp requirements") @RequestParam(
                            required = false, defaultValue = "false") boolean qualifiedTimestamp,
            @Parameter(
                    description = "When true and `signingWorkflowType` is `document_signing`, `code_signing`, `custom_signing` or `raw_signing`, restricts results to certificates carrying the nonRepudiation key-usage bit.") @RequestParam(
                            required = false, defaultValue = "false") boolean requireNonRepudiation,
            @Parameter(
                    description = "When `signingWorkflowType` is `document_signing`, `code_signing`, `custom_signing` or `raw_signing`, restricts results to certificates carrying all of these extended key usage OIDs, in dot notation.",
                    array = @ArraySchema(
                            schema = @Schema(pattern = OidFormat.REGEX, example = "1.3.6.1.5.5.7.3.36"))) @RequestParam(
                                    required = false) Set<@NotBlank @Pattern(regexp = OidFormat.REGEX,
                                            message = OidFormat.MESSAGE) String> requiredExtendedKeyUsageOids);

    @Operation(operationId = "listSignatureAttributesForCertificate",
            summary = "Get signing operation attribute descriptors for a certificate",
            description = "Returns the signing operation attribute descriptors (e.g. signature scheme, digest algorithm) "
                    + "for the key of the given certificate. "
                    + "Intended for use during Signing Profile creation to populate the signingOperationAttributes field.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "502", description = "Connector Error",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "503", description = "Connector Communication Error",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),

            @ApiResponse(responseCode = "200", description = "Signature attribute descriptors retrieved"),
            @ApiResponse(responseCode = "404", description = "Certificate not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @GetMapping(path = "/certificates/{certificateUuid}/signatureAttributes",
            produces = MediaType.APPLICATION_JSON_VALUE)
    List<BaseAttribute> listSignatureAttributesForCertificate(
            @Parameter(description = "Certificate UUID") @PathVariable UUID certificateUuid)
            throws NotFoundException, ConnectorException;

    @Operation(operationId = "listSignatureFormattingConnectorDeclarations",
            summary = "List formatting connector declarations",
            description = "Returns the family declarations Core stored when it last connected or reconnected the "
                    + "formatting connector. Core composes a name for a level the connector leaves unnamed. "
                    + "The list is empty for a connector serving no content signing. The signingProfileUuid parameter "
                    + "is used for authorization only and does not affect the returned declarations.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Declarations retrieved"),
            @ApiResponse(responseCode = "404", description = "Signature Formatting Provider not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @GetMapping(path = "/signatureFormattingConnectors/{connectorUuid}/declarations",
            produces = MediaType.APPLICATION_JSON_VALUE)
    List<SignatureFamilyDeclarationDto> listSignatureFormattingConnectorDeclarations(
            @Parameter(description = "Signature Formatting Provider UUID") @PathVariable UUID connectorUuid,
            @Parameter(description = "Signing Profile UUID — used for authorization purposes only",
                    in = ParameterIn.QUERY) @RequestParam(required = false) UUID signingProfileUuid)
            throws NotFoundException;

    @Operation(operationId = "listSignatureFormattingConnectorAttributes",
            summary = "Get formatting attribute descriptors from a Signature Formatting Provider",
            description = "Queries the Signature Formatting Provider for its available formatting attribute descriptors with connector default values. "
                    + "Serves the timestamping workflow; listSignatureFormattingConnectorContentSigningAttributes serves "
                    + "document, code and custom signing. "
                    + "The signingProfileUuid parameter is used for authorization only and does not affect the returned descriptors.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "502", description = "Connector Error",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "503", description = "Connector Communication Error",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),

            @ApiResponse(responseCode = "200", description = "Formatting attribute descriptors retrieved"),
            @ApiResponse(responseCode = "404", description = "Signature Formatting Provider not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @GetMapping(path = "/signatureFormattingConnectors/{connectorUuid}/formattingAttributes",
            produces = MediaType.APPLICATION_JSON_VALUE)
    List<BaseAttribute> listSignatureFormattingConnectorAttributes(
            @Parameter(description = "Signature Formatting Provider UUID") @PathVariable UUID connectorUuid,
            @Parameter(description = "Signing Profile UUID — used for authorization purposes only",
                    in = ParameterIn.QUERY) @RequestParam(required = false) UUID signingProfileUuid)
            throws AttributeException, ConnectorException, NotFoundException;

    @Operation(operationId = "listSignatureFormattingConnectorContentSigningAttributes",
            summary = "List content-signing attribute descriptors",
            description = "Returns the formatting attribute descriptors a content-signing Signing Profile can reach, "
                    + "merged by name across operations and split into signing profile attributes and signing request "
                    + "attributes, with the connector's default values. A signing request attribute may name its "
                    + "permission group in the optional `properties.group`. The Signing Profile's "
                    + "`allowedSigningRequestAttributes` may list that group, which allows every signing request "
                    + "attribute in it, or the attribute's own name, which allows that attribute alone. Core asks the "
                    + "connector for the descriptors of the given family and merges those of every operation the given "
                    + "level reaches. The connector must serve that family up to that level. The signingProfileUuid "
                    + "parameter is used for authorization only and does not affect the returned descriptors.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "502", description = "Connector Error",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "503", description = "Connector Communication Error",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),

            @ApiResponse(responseCode = "200", description = "Formatting attribute descriptors retrieved"),
            @ApiResponse(responseCode = "400",
                    description = "A required query parameter is missing, or a parameter value cannot be bound",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "404", description = "Signature Formatting Provider not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "422", description = "Unprocessable Content",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @GetMapping(path = "/signatureFormattingConnectors/{connectorUuid}/contentSigningAttributes",
            produces = MediaType.APPLICATION_JSON_VALUE)
    SignatureFormattingAttributesDto listSignatureFormattingConnectorContentSigningAttributes(
            @Parameter(description = "Signature Formatting Provider UUID") @PathVariable UUID connectorUuid,
            @Parameter(description = "Signature family the Signing Profile produces: a code this connector declares",
                    in = ParameterIn.QUERY,
                    example = "pades") @RequestParam @Pattern(regexp = SignatureFamilyFormat.REGEX,
                            message = SignatureFamilyFormat.MESSAGE) String family,
            @Parameter(description = "Signature level the Signing Profile produces",
                    in = ParameterIn.QUERY) @RequestParam SignatureLevel level,
            @Parameter(description = "Signing Profile UUID — used for authorization purposes only",
                    in = ParameterIn.QUERY) @RequestParam(required = false) UUID signingProfileUuid)
            throws AttributeException, ConnectorException, NotFoundException;

    // -----------------------------------------------------------------------------------------------------------------
    // Signing Records
    // -----------------------------------------------------------------------------------------------------------------

    @Operation(operationId = "listSigningRecordsForSigningProfile",
            summary = "List Signing Records produced under a Signing Profile",
            description = "Returns a paginated, filterable list of all Signing Records that were produced "
                    + "using this Signing Profile. Supports the same search and pagination parameters as "
                    + "the top-level Signing Records listing.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Signing Records retrieved"),
            @ApiResponse(responseCode = "404", description = "Signing Profile not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "422", description = "Unprocessable Content",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @PostMapping(path = "/{uuid}/signingRecords", produces = {MediaType.APPLICATION_JSON_VALUE},
            consumes = {MediaType.APPLICATION_JSON_VALUE})
    PaginationResponseDto<SigningRecordListDto> listSigningRecordsForSigningProfile(
            @Parameter(description = "Signing Profile UUID") @PathVariable UUID uuid,
            @Valid @RequestBody SearchRequestDto request) throws NotFoundException;

    // -----------------------------------------------------------------------------------------------------------------
    // Protocols
    // -----------------------------------------------------------------------------------------------------------------

    @Operation(summary = "Get the activation details of the Timestamping Protocol (TSP) for Signing Profile",
            operationId = "getTspActivationDetails")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "TSP details retrieved"),
            @ApiResponse(responseCode = "404", description = "Signing Profile not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @GetMapping(path = "/{uuid}/protocols/tsp", produces = {MediaType.APPLICATION_JSON_VALUE})
    TspActivationDetailDto getTspActivationDetails(
            @Parameter(description = "Signing Profile UUID") @PathVariable UUID uuid) throws NotFoundException;

    @Operation(operationId = "activateTsp", summary = "Activate TSP for Signing Profile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "TSP activated",
                    content = @Content(schema = @Schema(implementation = TspActivationDetailDto.class))),
            @ApiResponse(responseCode = "404", description = "Signing Profile or TSP Profile not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @PatchMapping(path = "/{signingProfileUuid}/protocols/tsp/activate/{tspProfileUuid}",
            produces = {MediaType.APPLICATION_JSON_VALUE})
    TspActivationDetailDto activateTsp(
            @Parameter(description = "Signing Profile UUID") @PathVariable UUID signingProfileUuid,
            @Parameter(description = "TSP Profile UUID") @PathVariable UUID tspProfileUuid) throws NotFoundException;

    @Operation(operationId = "deactivateTsp", summary = "Deactivate TSP for Signing Profile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "TSP deactivated"),
            @ApiResponse(responseCode = "404", description = "Signing Profile not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @PatchMapping(path = "/{uuid}/protocols/tsp/deactivate", produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deactivateTsp(@Parameter(description = "Signing Profile UUID") @PathVariable UUID uuid)
            throws NotFoundException;

    @Operation(operationId = "activateIlmNative", summary = "Activate the ILM Native API for Signing Profile",
            description = "Enables the native signing API on a content-signing or raw-signing profile that uses "
                    + "ILM-managed signing. Refused with 422 on a timestamping profile, on a profile that uses "
                    + "delegated signing, and on a raw-signing profile whose signing key signs, or has signed, for a "
                    + "content-signing or timestamping profile, including through another certificate on the same key.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "ILM Native API activated"),
            @ApiResponse(responseCode = "404", description = "Signing Profile not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class))),
            @ApiResponse(responseCode = "422", description = "Unprocessable Content",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = "[\"Error Message 1\",\"Error Message 2\"]")}))})
    @PatchMapping(path = "/{uuid}/protocols/ilmNative/activate", produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void activateIlmNative(@Parameter(description = "Signing Profile UUID") @PathVariable UUID uuid)
            throws NotFoundException;

    @Operation(operationId = "deactivateIlmNative", summary = "Deactivate the ILM Native API for Signing Profile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "ILM Native API deactivated"),
            @ApiResponse(responseCode = "404", description = "Signing Profile not found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @PatchMapping(path = "/{uuid}/protocols/ilmNative/deactivate", produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deactivateIlmNative(@Parameter(description = "Signing Profile UUID") @PathVariable UUID uuid)
            throws NotFoundException;
}
