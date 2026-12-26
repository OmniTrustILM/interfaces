package com.otilm.api.model.client.signing.profile.workflow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@Schema(name = "CustomSigningWorkflowDto", description = "Custom signing workflow configuration")
@ToString(callSuper = true)
public class CustomSigningWorkflowDto extends ContentSigningWorkflowDto {

    public CustomSigningWorkflowDto() {
        super(SigningWorkflowType.CUSTOM_SIGNING);
    }

    @Override
    @Schema(description = "Signing workflow type", _const = SigningWorkflowType.Codes.CUSTOM_SIGNING,
            requiredMode = Schema.RequiredMode.REQUIRED)
    public SigningWorkflowType getType() {
        return super.getType();
    }
}
