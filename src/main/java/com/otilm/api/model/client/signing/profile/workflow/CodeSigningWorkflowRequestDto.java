package com.otilm.api.model.client.signing.profile.workflow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@Schema(name = "CodeSigningWorkflowRequestDto", description = "Code signing workflow configuration request")
@ToString(callSuper = true)
public class CodeSigningWorkflowRequestDto extends ContentSigningWorkflowRequestDto {

    public CodeSigningWorkflowRequestDto() {
        super(SigningWorkflowType.CODE_SIGNING);
    }

    @Override
    @Schema(description = "Signing workflow type", _const = SigningWorkflowType.Codes.CODE_SIGNING,
            requiredMode = Schema.RequiredMode.REQUIRED)
    public SigningWorkflowType getType() {
        return super.getType();
    }
}
