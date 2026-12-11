package com.otilm.api.interfaces.connector.v3;

import com.otilm.api.interfaces.connector.common.v2.AuthProtectedConnectorController;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import com.otilm.api.model.common.error.ProblemDetailExtended;
import com.otilm.api.model.connector.v3.authority.AuthorityConnectionResponseDto;
import com.otilm.api.model.connector.v3.authority.CaCertificatesRequestDtoV3;
import com.otilm.api.model.connector.v3.authority.CaCertificatesResponseDto;
import com.otilm.api.model.connector.v3.authority.CertificateTypesRequestDtoV3;
import com.otilm.api.model.connector.v3.authority.CrlRequestDtoV3;
import com.otilm.api.model.connector.v3.authority.CrlResponseDto;
import com.otilm.api.model.connector.v3.authority.CvcaRolloverPrepareRequestDtoV3;
import com.otilm.api.model.connector.v3.authority.CvcaRolloverPrepareResponseDto;
import com.otilm.api.model.connector.v3.authority.CvcaRolloverRequestDtoV3;
import com.otilm.api.model.connector.v3.authority.SupportedCertificateTypeDtoV3;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/v3/authorityProvider/authorities")
@Tag(name = "Authority Management v3",
        description = "Stateless v3 authority operations achieved by utilizing attributes in requests")
public interface AuthorityController extends AuthProtectedConnectorController {

    @Operation(summary = "List authority attributes",
            description = "Top-level authority attribute schema (for the create-authority UI)")
    @ApiResponse(responseCode = "200", description = "Authority attributes retrieved")
    @GetMapping(path = "/attributes", produces = MediaType.APPLICATION_JSON_VALUE)
    List<BaseAttribute> listAuthorityAttributes();

    @Operation(summary = "Check authority connection",
            description = "Validate and prepare the authority: validate the authority attributes by reaching the "
                    + "upstream CA, and return any metadata learned from it. Core calls this on every create and edit "
                    + "of the authority and replaces the authority's metadata with the returned list; a 204, or a 200 "
                    + "whose metadata is absent, null or empty, clears it. Metadata must never carry secrets.")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Upstream CA is reachable with these attributes; the body carries authority metadata"),
            @ApiResponse(responseCode = "204",
                    description = "Upstream CA is reachable with these attributes; no authority metadata",
                    content = @Content(schema = @Schema(hidden = true)))})
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AuthorityConnectionResponseDto> checkAuthorityConnection(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Authority attributes",
                    required = true) @RequestBody List<RequestAttribute> attributes);

    @Operation(summary = "List RA Profile Attributes",
            description = "RA profile attribute schema given authority context")
    @ApiResponse(responseCode = "200", description = "RA profile attributes retrieved")
    @PostMapping(path = "/raProfile/attributes", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    List<BaseAttribute> listRaProfileAttributes(@io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Authority attributes", required = true) @RequestBody List<RequestAttribute> attributes);

    @Operation(summary = "Get the latest CRL for Authority",
            description = "Fetch CRL (full or delta) from the upstream CA based on request")
    @ApiResponse(responseCode = "200", description = "CRL retrieved")
    @PostMapping(path = "/crl", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    CrlResponseDto getCrl(@RequestBody CrlRequestDtoV3 request);

    @Operation(summary = "Get certificate chain for Authority",
            description = "Fetch CA certificate chain from the upstream CA")
    @ApiResponse(responseCode = "200", description = "CA certificate chain retrieved")
    @PostMapping(path = "/caCertificates", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    CaCertificatesResponseDto getCaCertificates(@RequestBody CaCertificatesRequestDtoV3 request);

    @Operation(summary = "List supported certificate types",
            description = "List the certificate types the authority issues, or the types it issues through one RA "
                    + "profile when the RA profile attributes are given. Each type appears at most once, and X.509 is "
                    + "listed like any other type: a non-empty response is the whole answer, and an empty one means "
                    + "X.509 only. Core ignores a listed type it does not know, and refuses a response in which it knows none. Optional endpoint — see responses.")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Supported certificate types retrieved; an empty array means X.509 only"),
            @ApiResponse(responseCode = "404",
                    description = "Endpoint not served by this connector — Core treats the authority as issuing X.509 only",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "501",
                    description = "Connector declines the operation (ErrorCode.OPERATION_NOT_SUPPORTED) — Core treats the authority as issuing X.509 only",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    @PostMapping(path = "/certificateTypes", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    List<@NotNull SupportedCertificateTypeDtoV3> listCertificateTypes(
            @RequestBody @Valid CertificateTypesRequestDtoV3 request);

    @Operation(summary = "Prepare a CVCA key rollover",
            description = "Stage a new key for a CVCA of the authority: create the new CVCA certificate with the next "
                    + "holder reference and the link certificate that the current key signs for it. The current key "
                    + "keeps signing until the rollover is activated, and a staged rollover can be cancelled. "
                    + "Optional operation: a connector serves it only when it declares the cvcaKeyRollover feature "
                    + "flag, and the platform asks only of such a connector. No request or response carries a "
                    + "private key.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rollover staged; the new CVCA and link certificates"),
            @ApiResponse(responseCode = "404",
                    description = "Endpoint not served by this connector — it does not declare cvcaKeyRollover"),
            @ApiResponse(responseCode = "501",
                    description = "Connector declines the operation (ErrorCode.OPERATION_NOT_SUPPORTED)")})
    @PostMapping(path = "/cvcaRollover/prepare", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    CvcaRolloverPrepareResponseDto prepareCvcaRollover(@RequestBody @Valid CvcaRolloverPrepareRequestDtoV3 request);

    @Operation(summary = "Activate a prepared CVCA key rollover",
            description = "Make the new CVCA key the one that signs. Optional operation, as the prepare operation.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Rollover activated",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "404",
                    description = "Endpoint not served by this connector, or no rollover is staged for the CVCA"),
            @ApiResponse(responseCode = "501",
                    description = "Connector declines the operation (ErrorCode.OPERATION_NOT_SUPPORTED)")})
    @PostMapping(path = "/cvcaRollover/activate", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> activateCvcaRollover(@RequestBody @Valid CvcaRolloverRequestDtoV3 request);

    @Operation(summary = "Cancel a prepared CVCA key rollover",
            description = "Discard the staged key of a rollover that is not activated yet; the current key keeps "
                    + "signing. Optional operation, as the prepare operation.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Rollover cancelled",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "404",
                    description = "Endpoint not served by this connector, or no rollover is staged for the CVCA"),
            @ApiResponse(responseCode = "501",
                    description = "Connector declines the operation (ErrorCode.OPERATION_NOT_SUPPORTED)")})
    @PostMapping(path = "/cvcaRollover/cancel", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> cancelCvcaRollover(@RequestBody @Valid CvcaRolloverRequestDtoV3 request);
}
