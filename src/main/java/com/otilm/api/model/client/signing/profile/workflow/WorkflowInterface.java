package com.otilm.api.model.client.signing.profile.workflow;

import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

/**
 * OpenAPI schema interface for the polymorphic {@link WorkflowDto} hierarchy.
 *
 * <p>
 * Workflow configuration captures all signing-workflow-type-specific properties embedded directly inside a
 * {@code SigningProfile}. The concrete subtype is determined by the {@code type} discriminator
 * ({@link SigningWorkflowType}).
 * </p>
 *
 * <p>
 * {@code RAW_SIGNING} carries the certificate-purpose constraints in its concrete subtype
 * {@link RawSigningWorkflowDto}; the subtype also ensures {@code workflow} is never {@code null} on a Signing Profile.
 * </p>
 */
@Schema(name = "WorkflowInterface",
        description = "Workflow configuration specific to the signing workflow type, embedded in a Signing Profile",
        type = "object", discriminatorProperty = "type",
        discriminatorMapping = {
                @DiscriminatorMapping(value = SigningWorkflowType.Codes.TIMESTAMPING,
                        schema = TimestampingWorkflowDto.class),
                @DiscriminatorMapping(value = SigningWorkflowType.Codes.DOCUMENT_SIGNING,
                        schema = DocumentSigningWorkflowDto.class),
                @DiscriminatorMapping(value = SigningWorkflowType.Codes.CODE_SIGNING,
                        schema = CodeSigningWorkflowDto.class),
                @DiscriminatorMapping(value = SigningWorkflowType.Codes.CUSTOM_SIGNING,
                        schema = CustomSigningWorkflowDto.class),
                @DiscriminatorMapping(value = SigningWorkflowType.Codes.RAW_SIGNING,
                        schema = RawSigningWorkflowDto.class),},
        oneOf = {
                TimestampingWorkflowDto.class,
                DocumentSigningWorkflowDto.class,
                CodeSigningWorkflowDto.class,
                CustomSigningWorkflowDto.class,
                RawSigningWorkflowDto.class,})
public interface WorkflowInterface extends Serializable {

    @Schema(description = "Signing workflow type", requiredMode = Schema.RequiredMode.REQUIRED,
            examples = {SigningWorkflowType.Codes.TIMESTAMPING})
    SigningWorkflowType getType();
}
