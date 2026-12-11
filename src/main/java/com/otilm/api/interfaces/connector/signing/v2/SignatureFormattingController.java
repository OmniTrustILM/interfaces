package com.otilm.api.interfaces.connector.signing.v2;

import com.otilm.api.interfaces.connector.common.v2.AuthProtectedConnectorController;
import com.otilm.api.model.common.error.ProblemDetailExtended;
import com.otilm.api.model.common.validation.SignatureFamilyFormat;
import com.otilm.api.model.connector.signatures.formatting.v2.ReservedAttributeGroups;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingAttributesDto;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileRequestDto;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileResponseDto;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.SignatureFormattingDeclarationDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/v2/signatureProvider/formatting")
@Tag(name = "Signature Formatting Provider v2",
        description = "Configuration of a connector that advertises the signatureFormatting v2 interface with the "
                + "contentSigning feature flag on /v2/info. The connector serves its signing operations under the "
                + "Content Signing v2 contract. The declaration route lists the families the connector serves, and "
                + "every route that takes a family MUST reject any other well-formed family with 422 (errorCode "
                + "`PARAMETER_UNSUPPORTED`).\n\nEach signature-level operation has an attribute schema per family, "
                + "read from this contract's /{operation}/attributes route. A schema lists signing profile "
                + "attributes and signing request attributes. The platform collects those schemas when a Signing "
                + "Profile is configured and replays the operator's values in formattingAttributes on every call; "
                + "computeDtbs also receives the signing request's values in signingRequestAttributes. "
                + "When saving a signing profile, the platform sends the operator's values to validateProfile. "
                + "The connector judges them there as a whole set.\n\nA "
                + "Signing Profile holds one flat set of attribute values, not one set per operation. The platform "
                + "merges the schemas of every operation that profile can reach into a single set, keyed by attribute "
                + "name. It sends that whole set to every operation. Which operations are reachable depends on the "
                + "level the profile is configured up to.\n\nTwo consequences bind a connector. First, an operation "
                + "MUST ignore any name in formattingAttributes that its own schema does not declare, rather than "
                + "rejecting it: that name belongs to a sibling operation. The platform has already refused, at "
                + "profile save, any name no reachable operation declares. Second, an attribute declared by more than "
                + "one operation MUST carry an identical definition in every schema that lists it. The operator "
                + "configures it once, and both operations receive that one value. For compute/embed twins that is the "
                + "point rather than a limitation. An imprint computed under one digest algorithm must be embedded "
                + "expecting the same one, and a single shared attribute makes that true by construction.")
public interface SignatureFormattingController extends AuthProtectedConnectorController {

    @Operation(summary = "Get the formatting declaration",
            description = "Returns the families this connector serves. Each family states the levels it reaches, "
                    + "the transfer modes it signs from and the signature algorithms it supports. The platform reads "
                    + "the declaration when it connects or reconnects the connector, and refuses the connector when "
                    + "a family breaks a rule its fields state. A changed declaration takes effect at the next "
                    + "reconnect.",
            operationId = "getFormattingDeclaration")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Declaration retrieved")})
    @GetMapping(path = "/declaration", produces = MediaType.APPLICATION_JSON_VALUE)
    SignatureFormattingDeclarationDto getFormattingDeclaration();

    @Operation(summary = "List the attributes configuring an operation",
            description = "Returns the attribute definitions configuring how this connector performs the named "
                    + "operation for the given family, split into signing profile attributes and signing request "
                    + "attributes. The operator alone sets a signing profile attribute on the Signing Profile; a "
                    + "signing request may override a signing request attribute's profile value where the profile "
                    + "allows it. Only computeDtbs lists signing request attributes; every other operation returns an "
                    + "empty `signingRequestAttributes`. A signing request attribute may name its permission group in "
                    + "the optional `properties.group`: a Signing Profile allows a group as a whole by the group's "
                    + "name, or any signing request attribute on its own by the attribute's name. Every signing "
                    + "request attribute must be a data attribute whose name appears only in "
                    + "`signingRequestAttributes` across the operations a Signing Profile reaches, no group may share "
                    + "a signing request attribute's name, and no attribute's `properties.group` may start with `"
                    + ReservedAttributeGroups.PREFIX
                    + "` (the platform reserves this prefix for its own attribute groups). The platform refuses a "
                    + "listing that breaks one of these rules. Families may share an attribute only when it has "
                    + "exactly the same meaning in each family. The platform collects these definitions when a "
                    + "Signing Profile is configured and replays the operator's values in `formattingAttributes` on "
                    + "every call to that operation.",
            operationId = "listFormattingAttributes")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Attribute schema retrieved"),
            @ApiResponse(responseCode = "400",
                    description = "The path segment names an unknown operation, or the family query parameter "
                            + "is absent (errorCode `BAD_REQUEST`)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `PARAMETER_UNSUPPORTED` — the requested family is unsupported by the "
                            + "connector.\n- `VALIDATION_FAILED` — the family query parameter is malformed.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    @GetMapping(path = "/{operation}/attributes", produces = MediaType.APPLICATION_JSON_VALUE)
    SignatureFormattingAttributesDto listFormattingAttributes(@Parameter(
            description = "Operation, identified by its wire code (e.g. \"computeDtbs\")") @PathVariable SignatureFormattingOperation operation,
            @Parameter(description = "Signature family the attributes configure: a code the connector declares",
                    example = "pades") @RequestParam(name = "family") @Pattern(regexp = SignatureFamilyFormat.REGEX,
                            message = SignatureFamilyFormat.MESSAGE) String family);

    @Operation(summary = "Validate a Signing Profile",
            description = "Returns the connector's judgement of a Signing Profile's attribute values taken as a whole: "
                    + "the problems it finds, each naming one attribute, and the document transfer modes the values "
                    + "allow. The platform calls it before it saves a profile and refuses the save while any error "
                    + "remains. It stores the allowed transfer modes with the profile.\n\n"
                    + "`allowedSigningRequestAttributes` names what a signing request may set, so the connector can "
                    + "tell whether a request may supply an optional value the profile leaves unset. A group name from "
                    + "`properties.group` allows every signing request attribute in that group, and an attribute name "
                    + "allows that attribute alone. The platform calls it only with a value for every required "
                    + "attribute, signing request attributes included. "
                    + "The connector MUST answer a profile it cannot use with errors in a 200, keeping 422 for a "
                    + "request it cannot process, and every transfer mode it names MUST be among the transfer modes "
                    + "the family declares.",
            operationId = "validateFormattingProfile")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Profile judged; `errors` lists its problems and is empty for a valid profile"),
            @ApiResponse(responseCode = "400",
                    description = "Request body cannot be read (errorCode `BAD_REQUEST`), including malformed JSON "
                            + "and enum codes the connector does not recognize",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class))),
            @ApiResponse(responseCode = "422",
                    description = "- `PARAMETER_UNSUPPORTED` — the requested family is unsupported by the "
                            + "connector.\n- `VALIDATION_FAILED` — the body is readable but breaks a field rule, such "
                            + "as an absent or malformed family or an absent `allowedSigningRequestAttributes`.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailExtended.class)))})
    @PostMapping(path = "/validateProfile", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ValidateSigningProfileResponseDto validateFormattingProfile(
            @Valid @RequestBody ValidateSigningProfileRequestDto request);
}
