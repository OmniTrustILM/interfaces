package com.otilm.api.interfaces.core.web.v2;

import com.otilm.api.exception.NotFoundException;
import com.otilm.api.interfaces.AuthProtectedController;
import com.otilm.api.model.client.certificate.SearchRequestDto;
import com.otilm.api.model.client.trustedcertificate.v2.TrustedCertificateAddRequestDto;
import com.otilm.api.model.client.trustedcertificate.v2.TrustedCertificateApplyRequestDto;
import com.otilm.api.model.client.trustedcertificate.v2.TrustedCertificateBulkResultDto;
import com.otilm.api.model.client.trustedcertificate.v2.TrustedCertificateDto;
import com.otilm.api.model.client.trustedcertificate.v2.TrustedCertificateListDto;
import com.otilm.api.model.client.trustedcertificate.v2.TrustedCertificatePlatformDto;
import com.otilm.api.model.client.trustedcertificate.v2.TrustedCertificateRemoveRequestDto;
import com.otilm.api.model.client.trustedcertificate.v2.TrustedCertificateUpdateRequestDto;
import com.otilm.api.model.common.ErrorMessageDto;
import com.otilm.api.model.common.PaginationResponseDto;
import com.otilm.api.model.core.search.SearchFieldDataByGroupDto;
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
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/v2/trustedCertificates")
@Tag(name = "Trusted Certificate Management v2", description = "Trusted Certificate Management v2 API")
public interface TrustedCertificateController extends AuthProtectedController {

    String BULK_RESULT_DESCRIPTION = "One result per distinct certificate; item failures never change the status code";
    String ELIGIBILITY_RULES = "Only CA and self-signed certificates that are neither archived nor expired can be trusted.";
    String UNPROCESSABLE_CONTENT = "Unprocessable Content";
    String UNPROCESSABLE_CONTENT_EXAMPLE = "[\"Error Message 1\",\"Error Message 2\"]";

    @Operation(operationId = "listTrustedCertificateSearchableFieldsV2",
            summary = "List search filters for Trusted Certificates",
            description = "Returns the fields the list operation filters and sorts by. Subject DN, issuer DN, serial "
                    + "number and SHA-256 fingerprint are text fields. Purpose (validation or platform) and platform "
                    + "state are lists, and archived is a boolean. Expires is the certificate's not-after date and also "
                    + "takes the in next and in past conditions. Expiring has no filter of its own, since its "
                    + "threshold depends on each certificate's RA profile; filter on the expiry date instead. "
                    + "Subject, issuer, serial number and expiry are sortable.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "List of search filters retrieved")})
    @GetMapping(path = "/search", produces = {MediaType.APPLICATION_JSON_VALUE})
    List<SearchFieldDataByGroupDto> listTrustedCertificateSearchableFields();

    @Operation(operationId = "listTrustedCertificatesV2", summary = "List Trusted Certificates",
            description = "Returns one page of the trusted certificates that match the filters, sorted by subject "
                    + "ascending unless the request names another order. Before reading, each call refreshes the "
                    + "platform state of every trusted certificate that is pending, applying or removing, not only "
                    + "those on the requested page. The certificate content is returned only by the detail operation.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trusted Certificates retrieved"),
            @ApiResponse(responseCode = "422", description = UNPROCESSABLE_CONTENT,
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = UNPROCESSABLE_CONTENT_EXAMPLE)}))})
    @PostMapping(path = "/list", consumes = {MediaType.APPLICATION_JSON_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE})
    PaginationResponseDto<TrustedCertificateListDto> listTrustedCertificates(
            @RequestBody @Valid SearchRequestDto request);

    @Operation(operationId = "getTrustedCertificateV2", summary = "Get details of a Trusted Certificate")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trusted Certificate details retrieved"),
            @ApiResponse(responseCode = "404", description = "Not Found",
                    content = @Content(schema = @Schema(implementation = ErrorMessageDto.class)))})
    @GetMapping(path = "/{uuid}", produces = {MediaType.APPLICATION_JSON_VALUE})
    TrustedCertificateDto getTrustedCertificate(
            @Parameter(description = "Trusted Certificate UUID") @PathVariable UUID uuid) throws NotFoundException;

    @Operation(operationId = "addTrustedCertificatesV2", summary = "Add Trusted Certificates",
            description = "Trusts the listed inventory certificates, or one uploaded certificate, for the given "
                    + "purposes. " + ELIGIBILITY_RULES + " When ILM does not manage platform trust, the platform "
                    + "purpose comes from the deployment configuration and an item that asks for it is refused.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = BULK_RESULT_DESCRIPTION),
            @ApiResponse(responseCode = "422", description = UNPROCESSABLE_CONTENT,
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = UNPROCESSABLE_CONTENT_EXAMPLE)}))})
    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE}, produces = {MediaType.APPLICATION_JSON_VALUE})
    TrustedCertificateBulkResultDto addTrustedCertificates(@RequestBody @Valid TrustedCertificateAddRequestDto request);

    @Operation(operationId = "updateTrustedCertificatesV2", summary = "Update purposes of Trusted Certificates",
            description = "Replaces the purposes of the listed trusted certificates. Adding a purpose applies the add "
                    + "rule: " + ELIGIBILITY_RULES + " When ILM does not manage platform trust, the platform purpose "
                    + "comes from the deployment configuration: an item that adds or drops it is refused, and only "
                    + "the validation purpose changes. Removing a purpose has no other checks.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = BULK_RESULT_DESCRIPTION),
            @ApiResponse(responseCode = "422", description = UNPROCESSABLE_CONTENT,
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = UNPROCESSABLE_CONTENT_EXAMPLE)}))})
    @PatchMapping(consumes = {MediaType.APPLICATION_JSON_VALUE}, produces = {MediaType.APPLICATION_JSON_VALUE})
    TrustedCertificateBulkResultDto updateTrustedCertificates(
            @RequestBody @Valid TrustedCertificateUpdateRequestDto request);

    @Operation(operationId = "removeTrustedCertificatesV2", summary = "Remove trust from Trusted Certificates",
            description = "The certificates stay in the inventory. When ILM does not manage platform trust, an item "
                    + "whose certificate has the platform purpose is refused: that purpose comes from the deployment "
                    + "configuration.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = BULK_RESULT_DESCRIPTION),
            @ApiResponse(responseCode = "422", description = UNPROCESSABLE_CONTENT,
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = UNPROCESSABLE_CONTENT_EXAMPLE)}))})
    @DeleteMapping(consumes = {MediaType.APPLICATION_JSON_VALUE}, produces = {MediaType.APPLICATION_JSON_VALUE})
    TrustedCertificateBulkResultDto removeTrustedCertificates(
            @RequestBody @Valid TrustedCertificateRemoveRequestDto request);

    @Operation(operationId = "applyTrustedCertificatesV2", summary = "Re-apply Trusted Certificates on the platform",
            description = "Compares the trusted certificates with the platform, then applies again the ones that are "
                    + "pending, failed or missing on the platform, and retries failed removals. A certificate whose "
                    + "removal is pending is not added back.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = BULK_RESULT_DESCRIPTION),
            @ApiResponse(responseCode = "422", description = UNPROCESSABLE_CONTENT,
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
                            examples = {@ExampleObject(value = UNPROCESSABLE_CONTENT_EXAMPLE)}))})
    @PostMapping(path = "/apply", consumes = {MediaType.APPLICATION_JSON_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE})
    TrustedCertificateBulkResultDto applyTrustedCertificates(
            @RequestBody @Valid TrustedCertificateApplyRequestDto request);

    @Operation(operationId = "getPlatformTrustV2", summary = "Get platform trust",
            description = "Whether ILM manages platform trust in this deployment, where it comes from, and the "
                    + "health of its comparison with the platform or of the sync of the deployment configuration. "
                    + "Certificates trusted for the platform are rows of the trusted certificate list in every "
                    + "deployment.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Platform trust retrieved")})
    @GetMapping(path = "/platform", produces = {MediaType.APPLICATION_JSON_VALUE})
    TrustedCertificatePlatformDto getPlatformTrust();

}
