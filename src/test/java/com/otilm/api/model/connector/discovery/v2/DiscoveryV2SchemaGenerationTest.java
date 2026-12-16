package com.otilm.api.model.connector.discovery.v2;

import com.otilm.api.interfaces.core.web.DiscoveryController;
import com.otilm.api.model.client.discovery.DiscoveryDetailDto;
import com.otilm.api.model.client.discovery.DiscoveryDto;
import com.otilm.api.model.client.discovery.DiscoveryListDto;
import com.otilm.api.model.common.NameAndUuidDto;
import com.otilm.api.model.core.auth.Resource;
import com.otilm.api.model.core.authority.AuthorityInstanceDto;
import com.otilm.api.model.core.connector.v2.ConnectorDto;
import com.otilm.api.model.core.connector.v2.ConnectorInterfaceDto;
import com.otilm.api.model.core.discovery.DiscoveryItemDto;
import com.otilm.api.model.core.discovery.DiscoveryMessageSeverity;
import com.otilm.api.model.core.vault.VaultInstanceDto;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.core.converter.ResolvedSchema;
import io.swagger.v3.oas.models.media.Discriminator;
import io.swagger.v3.oas.models.media.Schema;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static com.otilm.api.testsupport.OpenApiSchemaTestSupport.openApi31Schemas;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Generates the OpenAPI schema and asserts each union base carries a {@code discriminator} stanza with a
 * {@code mapping}, and that the discriminator property appears in every {@code oneOf} subschema — the condition client
 * generators require, and the reason the discriminator sits inside the payload rather than on its container (see
 * {@link DiscoveredItemPayloadInterface}). Generation goes through swagger-core's {@code ModelConverters}, the resolver
 * springdoc uses at runtime, because this module has no OpenAPI build plugin to invoke.
 */
class DiscoveryV2SchemaGenerationTest {

    @Test
    void discoveredItemPayloadSchemaCarriesADiscriminatorWithMapping() {
        Map<String, Schema> schemas = openApi31Schemas(DiscoveredItemPayloadDto.class);

        Schema<?> base = schemas.get("DiscoveredItemPayload");
        assertNotNull(base, "expected a generated schema named DiscoveredItemPayload; found " + schemas.keySet());

        Discriminator discriminator = base.getDiscriminator();
        assertNotNull(discriminator, "DiscoveredItemPayload must carry a discriminator stanza");
        assertEquals("resource", discriminator.getPropertyName());
        assertEquals(
                Map
                        .of("certificates", "#/components/schemas/DiscoveredCertificateDto", "keys",
                                "#/components/schemas/DiscoveredKeyDto"),
                discriminator.getMapping(),
                "discriminator.mapping must name both concrete payload schemas by their wire codes");

        assertSubschemaDeclaresProperty(schemas, "DiscoveredCertificateDto", "resource");
        assertSubschemaDeclaresProperty(schemas, "DiscoveredKeyDto", "resource");
    }

    /** A client generates against the fields that tell one payload from another; a composed subschema carries none. */
    @Test
    void thePayloadSubschemasPublishTheirOwnFields() {
        Map<String, Schema> schemas = openApi31Schemas(DiscoveredItemPayloadDto.class);

        assertEquals(Set.of("resource", "certificateData", "certificateType"),
                schemas.get("DiscoveredCertificateDto").getProperties().keySet());
        assertEquals(Set
                .of("resource", "type", "algorithm", "length", "fingerprint", "publicKeyFormat", "publicKey",
                        "algorithmIdentifier"),
                schemas.get("DiscoveredKeyDto").getProperties().keySet());
    }

    @Test
    void drainPublishesAnOptionalCertificateTypeAndKeepsItemDecodingInternal() {
        Map<String, Schema> schemas = openApi31Schemas(DiscoveryResultsResponseDto.class);
        Schema<?> certificate = schemas.get("DiscoveredCertificateDto");
        Schema<?> type = certificate.getProperties().get("certificateType");
        assertNotNull(type);
        assertEquals("#/components/schemas/CertificateType", type.get$ref());
        assertEquals("X.509", type.getDefault());
        assertEquals(List.of("X.509", "SSH", "CVC"), schemas.get("CertificateType").getEnum());
        assertFalse(certificate.getRequired().contains("certificateType"));

        Schema<?> items = (Schema<?>) schemas.get("DiscoveryResultsResponseDto").getProperties().get("items");
        assertEquals("#/components/schemas/DiscoveredItemDto", items.getItems().get$ref());
        assertEquals(Set.of("sequence", "uniqueRef", "payload", "meta", "discoveredAt"),
                schemas.get("DiscoveredItemDto").getProperties().keySet());
    }

    @Test
    void theKeyPayloadPublishesItsAlgorithmIdentifierAsAByteString() {
        Map<String, Schema> schemas = openApi31Schemas(DiscoveredItemPayloadDto.class);

        Schema<?> algorithmIdentifier = (Schema<?>) schemas
                .get("DiscoveredKeyDto")
                .getProperties()
                .get("algorithmIdentifier");

        assertEquals(Set.of("string"), algorithmIdentifier.getTypes());
        assertEquals("byte", algorithmIdentifier.getFormat());
        assertFalse(schemas.get("DiscoveredKeyDto").getRequired().contains("algorithmIdentifier"));
    }

    /**
     * The union publishes no properties of its own, so the discriminator reaches a client through {@code required} plus
     * each arm's own declaration. That is the shape swagger-core resolves them to, not a rule every union in the module
     * follows: {@code CryptographyKeySchemaTest} pins union parents that do carry properties.
     */
    @Test
    void thePayloadUnionRequiresTheDiscriminatorWithoutPublishingItAsItsOwnProperty() {
        Schema<?> union = openApi31Schemas(DiscoveredItemPayloadDto.class).get("DiscoveredItemPayload");

        assertEquals(List.of("resource"), union.getRequired());
        assertNull(union.getProperties(), "DiscoveredItemPayload must publish no properties of its own");
    }

    /**
     * swagger-core will generate a discriminator naming a property no subschema declares, so it is checked rather than
     * assumed — and declared directly, since composing the union instead is the cycle
     * {@link DiscoveredItemPayloadInterface} describes.
     */
    private void assertSubschemaDeclaresProperty(Map<String, Schema> schemas, String schemaName, String property) {
        Schema<?> sub = schemas.get(schemaName);
        assertNotNull(sub, "expected a generated schema named " + schemaName + "; found " + schemas.keySet());
        assertNull(sub.getAllOf(), schemaName + " must not compose the union it is a subschema of");
        assertTrue(sub.getProperties().containsKey(property), schemaName + " must declare property '" + property
                + "' for the discriminator to be resolvable against it");
    }

    /**
     * A component must not be published differently depending on which endpoint's schema graph reached it, because the
     * assembled document keeps one definition per name and whichever entry wins is what SDK generators consume.
     *
     * <p>
     * Two ways that broke here. A self-referential {@code byResource} made swagger-core emit a
     * {@code DiscoveryProgressDto} with {@code byResource} silently missing, and a {@code description} on a
     * {@code $ref} field was hoisted onto the referenced component, overwriting its own — OpenAPI 3.0 cannot carry a
     * sibling description, so swagger-core pushes it down. Both would have shipped a wrong contract to Go and Python
     * connector authors while every Java test stayed green.
     */
    @Test
    void progressComponentsAreIdenticalFromEveryEntryPoint() {
        // The leaf's own description, read standalone: asserting the rule rather than today's wording, which a
        // literal prefix would pin until someone rewords the schema and has to edit the guard to match.
        Schema<?> leaf = ModelConverters
                .getInstance()
                .readAll(DiscoveryResourceProgressDto.class)
                .get("DiscoveryResourceProgressDto");
        assertNotNull(leaf, "DiscoveryResourceProgressDto publishes no schema of its own");
        assertNotNull(leaf.getDescription(),
                "DiscoveryResourceProgressDto must describe itself at class level, or every reached copy is null too "
                        + "and this guard compares null against null");
        String leafOwnDescription = leaf.getDescription();
        Map<String, Schema> viaStatus = ModelConverters.getInstance().readAll(DiscoveryStatusResponseDto.class);
        Map<String, Schema> viaDetail = ModelConverters.getInstance().readAll(DiscoveryDetailDto.class);

        // The core-web run detail is the third entry point into the progress components; its field-level
        // prose must not leak onto the shared components. DiscoveryProgressDto is the direct $ref target
        // of the detail's progress field, so its description is compared against the status path's — a
        // hoisted field description shows up exactly there.
        assertTrue(resolvesProperty(viaDetail.get("DiscoveryProgressDto"), "byResource", viaDetail),
                "DiscoveryProgressDto must carry byResource on the run-detail path");
        assertEquals(viaStatus.get("DiscoveryProgressDto").getDescription(),
                viaDetail.get("DiscoveryProgressDto").getDescription(),
                "DiscoveryProgressDto's description must not depend on being reached through the run detail");
        Schema<?> leafViaDetail = viaDetail.get("DiscoveryResourceProgressDto");
        assertNotNull(leafViaDetail, "the per-resource leaf component must be emitted on the run-detail path");
        assertEquals(leafOwnDescription, leafViaDetail.getDescription(),
                "the leaf must keep its own description on the run-detail path");

        assertTrue(resolvesProperty(viaStatus.get("DiscoveryProgressDto"), "byResource", viaStatus),
                "DiscoveryProgressDto must carry byResource on the status path");
        assertTrue(resolvesProperty(viaStatus.get("DiscoveryProgressDto"), "coverageIncomplete", viaStatus));
        assertTrue(resolvesProperty(viaDetail.get("DiscoveryProgressDto"), "coverageIncomplete", viaDetail));

        Schema<?> leafViaStatus = viaStatus.get("DiscoveryResourceProgressDto");
        assertNotNull(leafViaStatus, "the per-resource leaf component must be emitted on the status path");
        assertEquals(leafViaStatus.getProperties().keySet(), leafViaDetail.getProperties().keySet(),
                "the leaf component's properties must not depend on which endpoint reached it");
        assertEquals(leafOwnDescription, leafViaStatus.getDescription(),
                "the leaf must keep its own description, not one hoisted from a referencing field");
    }

    /**
     * Discovery must not rewrite a component it does not own. {@code Resource} is platform-wide, so a description
     * hoisted onto it from a discovery field would follow it into every other API that references it — the same
     * {@code $ref} hoisting as above, but with a blast radius outside this contract entirely. Asserted against the
     * component as generated from {@code Resource} alone, which is the definition every other API contributes.
     */
    @Test
    void discoveryDoesNotRewriteThePlatformWideResourceComponent() {
        String ownDescription = ModelConverters.getInstance().readAll(Resource.class).get("Resource").getDescription();

        for (Class<?> discoveryRoot : new Class<?>[]{
                DiscoveredItemPayloadDto.class,
                DiscoveredCertificateDto.class,
                DiscoveredKeyDto.class,
                DiscoveredItemDto.class,
                DiscoverySupportedResourceDto.class,
                DiscoveryItemDto.class,
                DiscoveryDetailDto.class,
                DiscoveryListDto.class,
                DiscoveryRunRequestDto.class,
                DiscoveryInitiateRequestDto.class}) {
            Schema<?> resource = ModelConverters.getInstance().readAll(discoveryRoot).get("Resource");
            if (resource == null) {
                continue;
            }
            assertEquals(ownDescription, resource.getDescription(),
                    "Resource is a platform-wide component; reaching it through " + discoveryRoot.getSimpleName()
                            + " must not change its description. A description on the referencing field gets "
                            + "hoisted onto it, because OpenAPI 3.0 cannot carry one beside a $ref.");
        }
    }

    /**
     * The same guard for {@code ConnectorInterfaceDto}, which the discovery detail and list both reach through a
     * {@code $ref}: its own description is asserted, not a literal.
     */
    @Test
    void discoveryDoesNotRewriteThePlatformWideConnectorInterfaceComponent() {
        Schema<?> standalone = ModelConverters
                .getInstance()
                .readAll(ConnectorInterfaceDto.class)
                .get("ConnectorInterfaceDto");

        assertNotNull(standalone, "ConnectorInterfaceDto publishes no schema of its own");
        assertNotNull(standalone.getDescription(),
                "ConnectorInterfaceDto must describe itself at class level. Without that, every reached copy is null "
                        + "too and this guard compares null against null -- passing while the component says nothing "
                        + "at all.");

        // Authority and vault reference the same component, so a description hoisted from either would rewrite what
        // discovery publishes.
        for (Class<?> discoveryRoot : new Class<?>[]{
                DiscoveryDetailDto.class,
                DiscoveryListDto.class,
                AuthorityInstanceDto.class,
                VaultInstanceDto.class,
                ConnectorDto.class}) {
            Schema<?> reached = ModelConverters.getInstance().readAll(discoveryRoot).get("ConnectorInterfaceDto");
            assertNotNull(reached,
                    discoveryRoot.getSimpleName() + " no longer emits the ConnectorInterfaceDto component at all. "
                            + "Skipping that case would let a schema that stopped publishing the component pass this "
                            + "guard, which exists to catch exactly that kind of contract regression.");
            assertEquals(standalone.getDescription(), reached.getDescription(),
                    "ConnectorInterfaceDto is a platform-wide component; reaching it through "
                            + discoveryRoot.getSimpleName() + " must not change its description. A description on "
                            + "the referencing field gets hoisted onto it, because OpenAPI 3.0 cannot carry one "
                            + "beside a $ref.");
            assertEquals(standalone.getNullable(), reached.getNullable(),
                    "nullable is hoisted onto the shared component the same way a description is, so "
                            + discoveryRoot.getSimpleName() + " must not set it either.");
        }
    }

    /**
     * The same guard for {@code NameAndUuidDto}, which most of the platform uses to point at a named object. It carries
     * no description of its own, so any prose reaching the component is discovery's.
     */
    @Test
    void discoveryDoesNotRewriteThePlatformWideNameAndUuidComponent() {
        String ownDescription = ModelConverters
                .getInstance()
                .readAll(NameAndUuidDto.class)
                .get("NameAndUuidDto")
                .getDescription();

        Schema<?> reached = ModelConverters.getInstance().readAll(DiscoveryItemDto.class).get("NameAndUuidDto");
        assertNotNull(reached, "DiscoveryItemDto no longer emits the NameAndUuidDto component at all");
        assertEquals(ownDescription, reached.getDescription(),
                "NameAndUuidDto is a platform-wide component; reaching it through DiscoveryItemDto must not change "
                        + "its description. A description on the referencing field gets hoisted onto it, because "
                        + "OpenAPI 3.0 cannot carry one beside a $ref.");
    }

    /**
     * The same guard for {@code DiscoveryDeliveryMode}: the run detail and the initiate response both reference it,
     * each with its own description, and neither may replace the component's.
     */
    @Test
    void neitherReferenceRewritesTheDeliveryModeComponent() {
        String ownDescription = DiscoveryDeliveryMode.class
                .getAnnotation(io.swagger.v3.oas.annotations.media.Schema.class)
                .description();
        for (Class<?> root : new Class<?>[]{DiscoveryDetailDto.class, DiscoveryInitiateResponseDto.class}) {
            Schema<?> reached = ModelConverters.getInstance().readAll(root).get("DiscoveryDeliveryMode");
            assertNotNull(reached, root.getSimpleName() + " no longer emits the DiscoveryDeliveryMode component");
            assertEquals(ownDescription, reached.getDescription(),
                    "reaching DiscoveryDeliveryMode through " + root.getSimpleName() + " must not change its "
                            + "description. A description on the referencing field gets hoisted onto it, because "
                            + "OpenAPI 3.0 cannot carry one beside a $ref.");
        }
    }

    /**
     * The other half of the rule above: each referencing field carries its own description through {@code ALL_OF_REF}.
     * swagger-core resolves no javadoc on this classpath, and a plain {@code ALL_OF} drops the description silently.
     */
    @Test
    void eachReferencingFieldStillPublishesItsOwnDescription() {
        record Field(Class<?> root, String schemaName, String property) {
        }
        for (Field field : List
                .of(new Field(DiscoveryDetailDto.class, "DiscoveryDetailDto", "connectorInterface"),
                        new Field(DiscoveryListDto.class, "DiscoveryListDto", "connectorInterface"),
                        new Field(AuthorityInstanceDto.class, "AuthorityInstanceDto", "connectorInterface"),
                        new Field(VaultInstanceDto.class, "VaultInstanceDto", "connectorInterface"),
                        new Field(DiscoveryDetailDto.class, "DiscoveryDetailDto", "progress"),
                        new Field(DiscoveryDetailDto.class, "DiscoveryDetailDto", "deliveryMode"),
                        new Field(DiscoveryInitiateResponseDto.class, "DiscoveryInitiateResponseDto", "deliveryMode"),
                        new Field(DiscoveryStatusResponseDto.class, "DiscoveryStatusResponseDto", "progress"),
                        new Field(DiscoveryItemDto.class, "DiscoveryItemDto", "inventory"),
                        // @ArraySchema, so the description sits on the array rather than the item. Needed here and
                        // not on the other collections in this contract because Resource carries no class-level
                        // description of its own: any prose reaching that component is a change to it, which
                        // discoveryDoesNotRewriteThePlatformWideResourceComponent refuses. This row is the other
                        // half — that the description exists at all.
                        new Field(DiscoveryRunRequestDto.class, "DiscoveryRunRequestDto", "resources"),
                        new Field(DiscoveryListDto.class, "DiscoveryListDto", "resources"))) {
            Schema<?> root = ModelConverters.getInstance().readAll(field.root()).get(field.schemaName());
            assertNotNull(root, "expected a generated schema for " + field.schemaName());
            Schema<?> property = (Schema<?>) root.getProperties().get(field.property());
            assertNotNull(property, field.schemaName() + " publishes no " + field.property() + " property");
            assertNotNull(property.getDescription(),
                    field.schemaName() + "." + field.property() + " publishes no description. Moving the prose into "
                            + "a doc comment does not reach the OpenAPI document -- there is no javadoc processor on "
                            + "this classpath -- and a plain ALL_OF drops it. Use ALL_OF_REF.");
        }
    }

    @SuppressWarnings("unchecked")
    private boolean resolvesProperty(Schema<?> schema, String property, Map<String, Schema> allSchemas) {
        if (schema == null) {
            return false;
        }
        if (schema.getProperties() != null && schema.getProperties().containsKey(property)) {
            return true;
        }
        if (schema.get$ref() != null) {
            String refName = schema.get$ref().substring(schema.get$ref().lastIndexOf('/') + 1);
            if (resolvesProperty(allSchemas.get(refName), property, allSchemas)) {
                return true;
            }
        }
        if (schema.getAllOf() != null) {
            for (Schema<?> member : (List<Schema<?>>) (List<?>) schema.getAllOf()) {
                if (resolvesProperty(member, property, allSchemas)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * The discovered-items listing returns {@code PaginationResponseDto<DiscoveryItemDto>} rather than a
     * listing-specific DTO. Resolved from the controller method's own generic return type, so the assertion tracks the
     * published signature instead of a restatement of it.
     *
     * <p>
     * Two things are worth pinning. The component name is what client generators turn into a type name, and it is
     * derived from the type argument, so changing the element type silently renames the generated type. And the item's
     * payload discriminator has to survive being nested inside an erased generic — nothing else in the platform puts a
     * polymorphic type inside this envelope, so that combination is unproven anywhere else.
     */
    @Test
    void itemsListingResolvesToAPageComponentKeepingThePayloadDiscriminator() throws Exception {
        Method listing = DiscoveryController.class
                .getDeclaredMethod("getDiscoveryItems", String.class, Resource.class, Boolean.class, int.class,
                        int.class);

        ResolvedSchema resolved = ModelConverters
                .getInstance()
                .resolveAsResolvedSchema(new AnnotatedType(listing.getGenericReturnType()).resolveAsRef(true));

        assertEquals("#/components/schemas/PaginationResponseDtoDiscoveryItemDto", resolved.schema.get$ref(),
                "the generated type name client generators see is derived from the element type");

        Schema<?> page = resolved.referencedSchemas.get("PaginationResponseDtoDiscoveryItemDto");
        assertNotNull(page, "no page component was generated");
        assertEquals(Set.of("items", "itemsPerPage", "pageNumber", "totalPages", "totalItems"),
                page.getProperties().keySet(), "property order is not part of the OpenAPI contract, names are");

        Schema<?> payload = resolved.referencedSchemas.get("DiscoveredItemPayload");
        assertNotNull(payload, "the item payload union did not survive into the page's referenced schemas");
        assertNotNull(payload.getDiscriminator(), "the payload lost its discriminator inside the generic envelope");
        assertEquals("resource", payload.getDiscriminator().getPropertyName());
    }

    /**
     * The run-messages listing, resolved the same way and for the same two reasons: the component name is what client
     * generators turn into a type name, and the severity enum reaches a client through the erased generic.
     *
     * <p>
     * {@code DiscoveryMessageDto} omits a description on its {@code severity} field because OpenAPI 3.0 cannot carry
     * one beside a {@code $ref}, and swagger-core hoists it onto the shared component instead — the failure
     * {@link #discoveryDoesNotRewriteThePlatformWideResourceComponent} pins for {@code Resource}.
     */
    @Test
    void runMessagesListingResolvesToAPageKeepingTheSeverityComponentIntact() throws Exception {
        String ownDescription = ModelConverters
                .getInstance()
                .readAll(DiscoveryMessageSeverity.class)
                .get("DiscoveryMessageSeverity")
                .getDescription();

        Method listing = DiscoveryController.class
                .getDeclaredMethod("getDiscoveryRunMessages", String.class, int.class, int.class);

        ResolvedSchema resolved = ModelConverters
                .getInstance()
                .resolveAsResolvedSchema(new AnnotatedType(listing.getGenericReturnType()).resolveAsRef(true));

        assertEquals("#/components/schemas/PaginationResponseDtoDiscoveryMessageDto", resolved.schema.get$ref(),
                "the generated type name client generators see is derived from the element type");

        Schema<?> page = resolved.referencedSchemas.get("PaginationResponseDtoDiscoveryMessageDto");
        assertNotNull(page, "no page component was generated");
        assertEquals(Set.of("items", "itemsPerPage", "pageNumber", "totalPages", "totalItems"),
                page.getProperties().keySet(), "property order is not part of the OpenAPI contract, names are");

        Schema<?> severity = resolved.referencedSchemas.get("DiscoveryMessageSeverity");
        assertNotNull(severity, "the severity enum did not survive into the page's referenced schemas");
        // Null on both sides under this repo's enum pattern -- the @Schema description sits on the enum's code
        // field, not on the type, so the component carries none. That is what makes the equality meaningful
        // rather than vacuous: a description added on the referencing field would be hoisted onto the shared
        // component, turning this side non-null while a standalone read stays null.
        assertNull(ownDescription, "DiscoveryMessageSeverity is expected to carry no component-level description");
        assertEquals(ownDescription, severity.getDescription(),
                "reaching DiscoveryMessageSeverity through the listing must not give it a description: one on the "
                        + "referencing field gets hoisted onto the shared component, because OpenAPI 3.0 cannot "
                        + "carry a description beside a $ref");
        assertEquals(List.of("info", "warning", "error"), severity.getEnum(),
                "the enum ships its wire codes, not its Java member names");
    }

    /**
     * What this contract made optional must stay out of its schema's required list: a v2 provider has no kind, and a
     * vault's interface is null once removed from its connector. Guarded on the generated document, which is what a
     * generated client reads; the Java annotation alone is not the contract.
     */
    @Test
    void theOptionalContractChangesStayOutOfTheRequiredLists() {
        assertRequired(DiscoveryDto.class, "name", true);
        assertRequired(DiscoveryDto.class, "kind", false);
        assertRequired(DiscoveryDetailDto.class, "kind", false);
        assertRequired(DiscoveryListDto.class, "kind", false);
        assertRequired(VaultInstanceDto.class, "connectorInterface", false);
        // An item whose stored payload no longer decodes is listed without it; its resource is stored, so it stays
        // required.
        assertRequired(DiscoveryItemDto.class, "payload", false);
        assertRequired(DiscoveryItemDto.class, "resource", true);
        assertRequired(DiscoveryItemDto.class, "uniqueRef", true);
    }

    /** Every run has both, so a generated client must not read either as optional. */
    @Test
    void theListRequiresTheItemTotalAndTheResources() {
        assertRequired(DiscoveryListDto.class, "totalItemsDiscovered", true);
        assertRequired(DiscoveryListDto.class, "resources", true);
    }

    private static void assertRequired(Class<?> type, String property, boolean expected) {
        // By the type's own name: readAll returns every component the type reaches, and another of them can carry a
        // property of the same name with its own requiredness (CredentialAttributeContentData has a required kind).
        Schema<?> schema = ModelConverters.getInstance().readAll(type).get(type.getSimpleName());
        assertNotNull(schema, type.getSimpleName() + " publishes no schema under its own name");
        assertNotNull(schema.getProperties(), type.getSimpleName() + " publishes no properties");
        assertTrue(schema.getProperties().containsKey(property), type.getSimpleName() + " has no property " + property);
        List<String> required = schema.getRequired() == null ? List.of() : schema.getRequired();
        if (expected) {
            assertTrue(required.contains(property), property + " must be required on " + type.getSimpleName());
        } else {
            assertFalse(required.contains(property),
                    property + " must be optional on " + type.getSimpleName() + ", was required");
        }
    }

    /** A generated client turns an enum into a closed type, which would reject a mode a newer Core offers. */
    @Test
    void offeredDeliveryModesArePublishedAsOpenStrings() {
        Schema<?> request = openApi31Schemas(DiscoveryRunRequestDto.class).get("DiscoveryRunRequestDto");
        Schema<?> offer = (Schema<?>) request.getProperties().get("deliveryModes");
        Schema<?> items = offer.getItems();
        assertNull(items.get$ref(), "the offer's items must not reference the closed enum: " + items);
        assertNull(items.getEnum(), "the offer's items must not be a closed enum: " + items);
        assertTrue(items.getTypes() != null && items.getTypes().contains("string"),
                "the offer's items must be strings: " + items);
        assertNotNull(offer.getDescription(), "the offer must keep its description");
    }

    /** An optional instant: a generated client must see a date-time it need not send. */
    @Test
    void discoverSinceIsAnOptionalDateTime() {
        Schema<?> request = openApi31Schemas(DiscoveryInitiateRequestDto.class).get("DiscoveryInitiateRequestDto");
        Schema<?> discoverSince = (Schema<?>) request.getProperties().get("discoverSince");

        assertNotNull(discoverSince, "DiscoveryInitiateRequestDto publishes no discoverSince");
        assertTrue(discoverSince.getTypes() != null && discoverSince.getTypes().contains("string"),
                "discoverSince must be a string: " + discoverSince);
        assertEquals("date-time", discoverSince.getFormat());
        assertNotNull(discoverSince.getDescription(), "discoverSince must keep its description");
        assertRequired(DiscoveryInitiateRequestDto.class, "discoverSince", false);
    }
}
