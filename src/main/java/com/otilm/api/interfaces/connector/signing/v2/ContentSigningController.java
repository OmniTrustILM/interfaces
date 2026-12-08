package com.otilm.api.interfaces.connector.signing.v2;

import com.otilm.api.interfaces.connector.common.v2.AuthProtectedConnectorController;
import com.otilm.api.model.common.error.ProblemDetailExtended;
import com.otilm.api.model.connector.signatures.contentsigning.common.ComputeDtbsRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ComputeDtbsResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.EmbedSignatureValueRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.EmbedTimestampRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ExtendOperationStatusResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ExtendOperationTrackingRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ExtendToLevelRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ExtendToLevelResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.SignedDocumentRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.SignedDocumentResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.TimestampImprintResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/v2/signatureProvider/contentSigning")
@Tag(name = "Content Signing v2",
        description = "Formatting of content signatures in the families a connector declares. A connector implements "
                + "this contract when it advertises the signatureFormatting v2 interface with the contentSigning "
                + "feature on /v2/info. It serves its declaration, attribute schemas and profile validation under "
                + "/v2/signatureProvider/formatting, and it MUST reject a well-formed family its declaration does not "
                + "list with 422 (errorCode `PARAMETER_UNSUPPORTED`).\n\nThe ladder "
                + "operations form three compute/embed pairs plus the fused extendToLevel. A pair exists wherever the "
                + "connector needs something only the platform can produce. That is a signature value, because private "
                + "keys never leave the platform. It is also a timestamp token, because timestamps are issued "
                + "platform-side. Validation material is deliberately not such an artifact. The connector fetches it "
                + "itself, inside extendToLevel, where the document already is.\n\nThe connector MUST be stateless. It "
                + "holds nothing between operations. Every request carries everything that operation needs. The only "
                + "value that crosses from a compute step to its embed step is formattingContext. The connector "
                + "produces it, and the platform replays it verbatim without inspecting or storing it. The connector "
                + "MUST NOT run timers or background jobs of its own. Any periodic work is a call the platform "
                + "makes.\n\nThe six pure-compute operations MUST be deterministic. An identical request MUST produce "
                + "a bit-identical result across connector replicas and versions. The platform relies on this: it "
                + "resumes an interrupted signing operation by replaying the operation sequence, rather than by "
                + "storing what each step returned. extendToLevel is the exception. It fetches, so its retry semantics "
                + "are refetch, not replay.\n\nThe connector MUST NOT read its own clock for anything that enters "
                + "signature content. The platform supplies signingTime, and the connector uses that value.")
public interface ContentSigningController extends AuthProtectedConnectorController {

    @Operation(summary = "Compute data-to-be-signed bytes",
            description = "Builds the signature structure for the requested family and returns the bytes to be signed. "
                    + "It also returns the formattingContext needed to complete the signature once the signature value "
                    + "comes back.\n\n**Signing time.** "
                    + "The connector MUST put the supplied signingTime into the signature, not its own "
                    + "clock.\n\n**Signature algorithm.** The platform also supplies signatureAlgorithm, from the "
                    + "signer it resolved for this request. Only the platform sees both that key and the padding "
                    + "scheme its provider will apply. The connector MUST build the bytes for exactly that algorithm, "
                    + "and MUST NOT substitute one of its own.\n\n**Document digest.** The connector MUST embed the "
                    + "digest the request commits to. An inline transfer carries the document, and the connector "
                    + "digests it. A digestOnly transfer carries that digest already. The platform pins both to the "
                    + "digest signatureAlgorithm commits to, and checks that before it calls, so an algorithm whose "
                    + "paired digest is not a DigestAlgorithm value is never sent here. Either way the connector "
                    + "MUST echo that digest in documentDigest and its algorithm in documentDigestAlgorithm."
                    + "\n\n**Signing request attributes.** `signingRequestAttributes` carries the values set by the "
                    + "signing request, each allowed by the Signing Profile. The connector MUST merge them over the "
                    + "profile values in `formattingAttributes`, the request winning, and MUST refuse a signing request "
                    + "attribute that is undeclared or invalid, or a merged result that is incomplete or "
                    + "contradictory (errorCode `ATTRIBUTES_REJECTED`).",
            operationId = "computeDtbs")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Data-to-be-signed bytes computed"),
            @ApiResponse(responseCode = "400",
                    description = "Request body cannot be read (errorCode BAD_REQUEST), including a transferMode that is "
                            + "absent or neither inline nor digestOnly. An entitlement refusal is the 422 below "
                            + "instead.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `ATTRIBUTES_REJECTED` — a signing request attribute is undeclared or invalid, or "
                            + "the signing request attributes merged over the profile values are incomplete or "
                            + "contradictory; the detail names the attributes.\n- "
                            + "`DOCUMENT_MALFORMED` — the document cannot be parsed as the declared format.\n- "
                            + "`DOCUMENT_SIGNING_FORBIDDEN` — the document forbids the requested signature, such as a "
                            + "certification of a document already signed.\n- "
                            + "`PARAMETER_UNSUPPORTED` — the requested family, the signatureAlgorithm, the document's "
                            + "transfer mode or the requested visible signature is unsupported by the connector.\n- "
                            + "`SIGNATURE_PLACEMENT_REJECTED` — the document cannot hold the visible signature at the "
                            + "requested place.\n- "
                            + "`VALIDATION_FAILED` — the body is readable but breaks a field rule, such as an absent "
                            + "or malformed family, an absent document, or a digest transfer missing its "
                            + "algorithm.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    @PostMapping(path = "/computeDtbs", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ComputeDtbsResponseDto computeDtbs(@Valid @RequestBody ComputeDtbsRequestDto request);

    @Operation(summary = "Embed the signature value",
            description = "Completes a SIGNED-level signature by embedding the signature value the platform's signer "
                    + "produced over the data-to-be-signed bytes. The formattingContext returned by computeDtbs is "
                    + "replayed here unchanged. The connector MUST NOT expect to have kept any state of its own "
                    + "between the two calls.\n\n**Signature algorithm.** signatureAlgorithm is the same value the "
                    + "platform gave computeDtbs. The connector MUST embed the value as a signature under that "
                    + "algorithm, and MUST refuse a request whose algorithm disagrees with the one its "
                    + "formattingContext committed to, answering 422 with errorCode CONTEXT_MISMATCH. That turns "
                    + "compute-to-embed drift into one diagnosable error rather than a structurally valid signature "
                    + "no validator accepts.",
            operationId = "embedSignatureValue")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Signature value embedded; the signed document is at SIGNED level"),
            @ApiResponse(responseCode = "400", description = "Request body cannot be read (errorCode BAD_REQUEST)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `DOCUMENT_MALFORMED` — the replayed formattingContext cannot be interpreted.\n- "
                            + "`PARAMETER_UNSUPPORTED` — the requested family or the signatureAlgorithm is unsupported "
                            + "by the connector.\n- `CONTEXT_MISMATCH` — the request contradicts the formattingContext "
                            + "it replays, such as a signatureAlgorithm that disagrees with the one that context "
                            + "committed to.\n- `VALIDATION_FAILED` — the body is readable but breaks a field rule, "
                            + "such as an absent or malformed family.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    @PostMapping(path = "/embedSignatureValue", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    SignedDocumentResponseDto embedSignatureValue(@Valid @RequestBody EmbedSignatureValueRequestDto request);

    @Operation(summary = "Compute the signature timestamp imprint",
            description = "Returns the message imprint over which the platform is to obtain a signature timestamp, "
                    + "together with the digest algorithm that produced it. The platform issues the token itself and brings "
                    + "it back to embedSignatureTimestamp.",
            operationId = "computeSignatureTimestampImprint")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Imprint computed"),
            @ApiResponse(responseCode = "400", description = "Request body cannot be read (errorCode BAD_REQUEST)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `SIGNATURE_NOT_FOUND` — the document carries no signature to timestamp.\n- "
                            + "`DOCUMENT_MALFORMED` — the document cannot be parsed as the declared format.\n- "
                            + "`DOCUMENT_SIGNING_FORBIDDEN` — the document's permissions forbid adding the timestamp.\n- "
                            + "`PARAMETER_UNSUPPORTED` — the requested family or detachedContent is unsupported by "
                            + "the connector.\n- `VALIDATION_FAILED` — the body is readable but breaks a field "
                            + "rule, such as an absent or malformed family.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    @PostMapping(path = "/computeSignatureTimestampImprint", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    TimestampImprintResponseDto computeSignatureTimestampImprint(@Valid @RequestBody SignedDocumentRequestDto request);

    @Operation(summary = "Embed the signature timestamp",
            description = "Embeds the timestamp token the platform obtained over the imprint from "
                    + "computeSignatureTimestampImprint, raising the signature to TIMESTAMPED level.",
            operationId = "embedSignatureTimestamp")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Timestamp embedded; the signed document is at TIMESTAMPED level"),
            @ApiResponse(responseCode = "400", description = "Request body cannot be read (errorCode BAD_REQUEST)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `SIGNATURE_NOT_FOUND` — the document carries no signature to attach the timestamp "
                            + "to.\n- `DOCUMENT_MALFORMED` — the document or token cannot be parsed.\n- "
                            + "`DOCUMENT_SIGNING_FORBIDDEN` — the document's permissions forbid adding the timestamp.\n- "
                            + "`CONTEXT_MISMATCH` — the token covers an imprint other than the one this document "
                            + "produces.\n- `PARAMETER_UNSUPPORTED` — the requested family or detachedContent is "
                            + "unsupported by the connector, or the family declares `timestampSignatureAlgorithms` "
                            + "and the token is signed under an algorithm outside them.\n- `VALIDATION_FAILED` — the "
                            + "body is readable but breaks a field rule, such as an absent or malformed family.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    @PostMapping(path = "/embedSignatureTimestamp", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    SignedDocumentResponseDto embedSignatureTimestamp(@Valid @RequestBody EmbedTimestampRequestDto request);

    @Operation(summary = "Compute the archive timestamp imprint",
            description = "Returns the message imprint over which the platform is to obtain an archive timestamp. "
                    + "The archive timestamp covers the signature together with its embedded validation material, which is "
                    + "why this step follows extendToLevel rather than preceding it.",
            operationId = "computeArchiveTimestampImprint")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Imprint computed"),
            @ApiResponse(responseCode = "400", description = "Request body cannot be read (errorCode BAD_REQUEST)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `SIGNATURE_NOT_FOUND` — the document carries no signature to timestamp.\n- "
                            + "`SIGNATURE_LEVEL_NOT_REACHED` — the signature is below LONG_TERM level.\n- "
                            + "`DOCUMENT_MALFORMED` — the document cannot be parsed as the declared format.\n- "
                            + "`PARAMETER_UNSUPPORTED` — the requested family or detachedContent is unsupported by "
                            + "the connector, or the connector does not declare ARCHIVAL for the family.\n- "
                            + "`VALIDATION_FAILED` — the body is readable but breaks a field rule, such as an absent "
                            + "or malformed family.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    @PostMapping(path = "/computeArchiveTimestampImprint", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    TimestampImprintResponseDto computeArchiveTimestampImprint(@Valid @RequestBody SignedDocumentRequestDto request);

    @Operation(summary = "Embed the archive timestamp",
            description = "Embeds the timestamp token the platform obtained over the imprint from "
                    + "computeArchiveTimestampImprint, raising the signature to ARCHIVAL level. The new timestamp's "
                    + "own validation material comes from the extendToLevel that follows.",
            operationId = "embedArchiveTimestamp")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Timestamp embedded; the signed document is at ARCHIVAL level"),
            @ApiResponse(responseCode = "400", description = "Request body cannot be read (errorCode BAD_REQUEST)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `SIGNATURE_NOT_FOUND` — the document carries no signature to attach the timestamp "
                            + "to.\n- `SIGNATURE_LEVEL_NOT_REACHED` — the signature is below LONG_TERM level.\n- "
                            + "`DOCUMENT_MALFORMED` — the document or token cannot be parsed.\n- "
                            + "`CONTEXT_MISMATCH` — the token covers an imprint other than the one this document "
                            + "produces.\n- "
                            + "`PARAMETER_UNSUPPORTED` — the requested family or detachedContent is unsupported by "
                            + "the connector, the connector does not declare ARCHIVAL for the family, or the family "
                            + "declares `timestampSignatureAlgorithms` and the token is signed under an algorithm "
                            + "outside them.\n- "
                            + "`VALIDATION_FAILED` — the body is readable but breaks a field rule, such as an absent "
                            + "or malformed family.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    @PostMapping(path = "/embedArchiveTimestamp", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    SignedDocumentResponseDto embedArchiveTimestamp(@Valid @RequestBody EmbedTimestampRequestDto request);

    @Operation(summary = "Extend the signature to a higher level",
            description = "Fetches the validation material the signature and its timestamps need and embeds it in "
                    + "the same call. That material is CRLs, OCSP responses, and any certificates missing from the "
                    + "chain. The document must be at TIMESTAMPED level or higher. Embedding the material raises a "
                    + "TIMESTAMPED signature to LONG_TERM, so it stays verifiable after the signing certificate "
                    + "expires; a LONG_TERM or ARCHIVAL signature keeps its level and gains the material it still "
                    + "lacks.\n\nThe platform calls this operation before and after each archive timestamp pair. "
                    + "The call after the pair embeds the material for the new archive timestamp. To renew an "
                    + "ARCHIVAL signature, the platform adds another archive timestamp pair and the call after it, "
                    + "before the newest archive timestamp stops being verifiable.\n\nThis is the one operation that "
                    + "reaches the network on its own, and it MUST run on a "
                    + "deployment allowed that egress. It is correspondingly the one operation exempt from the "
                    + "determinism rule. It fetches, so a retry refetches rather than replays. Two runs may "
                    + "legitimately embed different material. A successful response reports every artifact "
                    + "fetched; that manifest is the platform's account of traffic it did not make itself."
                    + "\n\ncertificateChain.trustAnchors tells the connector where a chain stops. That is what "
                    + "decides whether revocation data is demanded for that certificate. The platform may send it "
                    + "empty. No certificate is then designated an anchor, and the connector treats every one of them "
                    + "as untrusted.\n\nThe operation carries an execution-mode envelope for a future asynchronous "
                    + "path. The platform always sends SYNCHRONOUS today, and treats a 202 as a contract violation. "
                    + "The capability flag that will gate the asynchronous path is not published yet. A connector that "
                    + "does not declare LONG_TERM for the family does not implement this operation at all.",
            operationId = "extendToLevel")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Material fetched and embedded synchronously; the signed document is at LONG_TERM level "
                            + "or higher and the fetch manifest accompanies it"),
            @ApiResponse(responseCode = "202",
                    description = "Extension accepted asynchronously; the body carries the tracking handle and no document"),
            @ApiResponse(responseCode = "400", description = "Request body cannot be read (errorCode BAD_REQUEST)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `PARAMETER_UNSUPPORTED` — the requested family or the target level is unsupported "
                            + "by the connector, or the connector does not declare LONG_TERM for the family and so "
                            + "does not implement the extension.\n- `SIGNATURE_NOT_FOUND` — the document "
                            + "carries no signature to extend.\n- `SIGNATURE_LEVEL_NOT_REACHED` — the signature is "
                            + "below TIMESTAMPED level.\n- `VALIDATION_MATERIAL_UNAVAILABLE` — no source the "
                            + "connector may use yields current revocation data for a certificate in the chain.\n- "
                            + "`DOCUMENT_MALFORMED` — the document cannot be parsed.\n- `VALIDATION_FAILED` — the "
                            + "body is readable but breaks a field rule, such as an absent or malformed family or an "
                            + "absent chain.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "502",
                    description = "Revocation or certificate source answered with an error (errorCode `UPSTREAM_ERROR`)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "504",
                    description = "Revocation or certificate source did not answer in time "
                            + "(errorCode `GATEWAY_TIMEOUT`)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    @PostMapping(path = "/extendToLevel", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ExtendToLevelResponseDto> extendToLevel(@Valid @RequestBody ExtendToLevelRequestDto request);

    @Operation(summary = "Get the status of an asynchronous extension",
            description = "Returns the state of an asynchronous extension, identified by its tracking handle alone, "
                    + "and its result once it has completed. A connector that runs the extension synchronously mints no "
                    + "tracking handle, so it answers 404 to every call here.",
            operationId = "getExtendToLevelStatus")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Extension status retrieved"),
            @ApiResponse(responseCode = "400", description = "Request body cannot be read (errorCode BAD_REQUEST)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "404",
                    description = "`OPERATION_NOT_TRACKED` — the connector is no longer tracking this operation",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "`VALIDATION_FAILED` — the body is readable but breaks a field rule, such as an "
                            + "absent tracking handle",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    @PostMapping(path = "/extendToLevel/status", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ExtendOperationStatusResponseDto getExtendToLevelStatus(
            @Valid @RequestBody ExtendOperationTrackingRequestDto request);

    @Operation(summary = "Cancel an asynchronous extension",
            description = "Cancel an extension still in flight, identified by its tracking handle alone. A connector "
                    + "that runs the extension synchronously mints no tracking handle, so it answers 404 to every call "
                    + "here.",
            operationId = "cancelExtendToLevel")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Aborted"),
            @ApiResponse(responseCode = "400", description = "Request body cannot be read (errorCode BAD_REQUEST)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "404",
                    description = "`OPERATION_NOT_TRACKED` — the connector is no longer tracking this operation, so "
                            + "the outcome of the cancellation is unknown",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `OPERATION_PAST_POINT_OF_NO_RETURN` — the extension is already terminal, or "
                            + "past the point of no return.\n- `VALIDATION_FAILED` — the body is readable but breaks a "
                            + "field rule, such as an absent tracking handle.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    @PostMapping(path = "/extendToLevel/cancel", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> cancelExtendToLevel(@Valid @RequestBody ExtendOperationTrackingRequestDto request);
}
