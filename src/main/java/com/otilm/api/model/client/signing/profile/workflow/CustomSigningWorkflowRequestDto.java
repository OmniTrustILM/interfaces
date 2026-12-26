package com.otilm.api.model.client.signing.profile.workflow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@Schema(name = "CustomSigningWorkflowRequestDto", description = "Custom signing workflow configuration request")
@ToString(callSuper = true)
public class CustomSigningWorkflowRequestDto extends ContentSigningWorkflowRequestDto {

    public CustomSigningWorkflowRequestDto() {
        super(SigningWorkflowType.CUSTOM_SIGNING);
    }

    @Override
    @Schema(description = "Signing workflow type", _const = SigningWorkflowType.Codes.CUSTOM_SIGNING,
            requiredMode = Schema.RequiredMode.REQUIRED)
    public SigningWorkflowType getType() {
        return super.getType();
    }
}
