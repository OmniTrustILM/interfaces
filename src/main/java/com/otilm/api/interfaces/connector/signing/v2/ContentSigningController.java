package com.otilm.api.interfaces.connector.signing.v2;

import com.otilm.api.interfaces.connector.common.v2.AuthProtectedConnectorController;
import com.otilm.api.model.common.error.ProblemDetailExtended;
import com.otilm.api.model.connector.signatures.contentsigning.common.ComputeDtbsRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ComputeDtbsResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.EmbedSignatureValueRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.EmbedTimestampRequestDto;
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
                + "operations form two compute/embed pairs. The platform produces what only it has the authority to "
                + "issue: the signature value, under its key, and the timestamp token, under its timestamping policy. "
                + "A pair exists for each: the connector hands over one input and gets one artifact back.\n\nThe "
                + "connector MUST be stateless. It "
                + "holds nothing between operations. Every request carries everything that operation needs. The "
                + "platform replays the formattingContext from computeDtbs verbatim and treats it as opaque. The "
                + "connector MUST NOT run timers or background jobs of its own. Any periodic work is a call the "
                + "platform makes.\n\nThe operations MUST be deterministic. An identical request MUST produce a "
                + "bit-identical result across connector replicas. The platform relies on this: it "
                + "resumes an interrupted signing operation by replaying the operation sequence, rather than by "
                + "storing what each step returned.\n\nThe connector MUST NOT read its own clock for anything that "
                + "enters signature content. The platform supplies signingTime, and the connector uses that value.")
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
                    description = "Request body cannot be read (errorCode `BAD_REQUEST`), including malformed JSON, "
                            + "enum codes the connector does not recognize, and a document transfer without a "
                            + "transferMode. An entitlement refusal is the 422 below instead.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `ATTRIBUTES_REJECTED` — a signing request attribute is undeclared or invalid, or "
                            + "the signing request attributes merged over the profile values are incomplete or "
                            + "contradictory; the connector must list each refused attribute in `causes`, with "
                            + "`fillableBy` when a signing request may supply a missing value.\n- "
                            + "`DOCUMENT_MALFORMED` — the document cannot be parsed as the declared format.\n- "
                            + "`DOCUMENT_SIGNING_FORBIDDEN` — the document forbids the requested signature, such as a "
                            + "certification of a document already signed.\n- "
                            + "`PARAMETER_UNSUPPORTED` — the requested family, the signatureAlgorithm, the targetLevel, "
                            + "the document's transfer mode or the requested visible signature is unsupported by the "
                            + "connector.\n- "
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
            @ApiResponse(responseCode = "400",
                    description = "Request body cannot be read (errorCode `BAD_REQUEST`), including malformed JSON "
                            + "and enum codes the connector does not recognize",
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
                    + "together with the digest algorithm that produced it. The token proves when the signature existed. "
                    + "The connector resolves the placement the profile selects and hashes what the token will cover "
                    + "there. The platform issues the token itself and brings it back to embedSignatureTimestamp.",
            operationId = "computeSignatureTimestampImprint")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Imprint computed"),
            @ApiResponse(responseCode = "400",
                    description = "Request body cannot be read (errorCode `BAD_REQUEST`), including malformed JSON, "
                            + "enum codes the connector does not recognize, and a detachedContent without a "
                            + "transferMode",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `SIGNATURE_NOT_FOUND` — the document carries no signature to timestamp.\n- "
                            + "`DOCUMENT_MALFORMED` — the document cannot be parsed as the declared format.\n- "
                            + "`DOCUMENT_SIGNING_FORBIDDEN` — the document's permissions forbid adding the timestamp.\n- "
                            + "`ATTRIBUTES_REJECTED` — a formatting attribute is invalid; the connector must list each "
                            + "refused attribute in `causes`, with `fillableBy` when a signing request may supply "
                            + "a missing value.\n- "
                            + "`SIGNATURE_TIMESTAMP_PLACEMENT_REJECTED` — the signature cannot hold its timestamp at the "
                            + "placement the profile selects.\n- "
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
            @ApiResponse(responseCode = "400",
                    description = "Request body cannot be read (errorCode `BAD_REQUEST`), including malformed JSON, "
                            + "enum codes the connector does not recognize, and a detachedContent without a "
                            + "transferMode",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `SIGNATURE_NOT_FOUND` — the document carries no signature to attach the timestamp "
                            + "to.\n- `DOCUMENT_MALFORMED` — the document or token cannot be parsed.\n- "
                            + "`DOCUMENT_SIGNING_FORBIDDEN` — the document's permissions forbid adding the timestamp.\n- "
                            + "`ATTRIBUTES_REJECTED` — a formatting attribute is invalid; the connector must list each "
                            + "refused attribute in `causes`, with `fillableBy` when a signing request may supply "
                            + "a missing value.\n- "
                            + "`SIGNATURE_TIMESTAMP_PLACEMENT_REJECTED` — the signature cannot hold its timestamp at the "
                            + "placement the profile selects.\n- "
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
}
