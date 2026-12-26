package com.otilm.api.model.client.signing.profile.workflow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@Schema(name = "CodeSigningWorkflowDto", description = "Code signing workflow configuration")
@ToString(callSuper = true)
public class CodeSigningWorkflowDto extends ContentSigningWorkflowDto {

    public CodeSigningWorkflowDto() {
        super(SigningWorkflowType.CODE_SIGNING);
    }

    @Override
    @Schema(description = "Signing workflow type", _const = SigningWorkflowType.Codes.CODE_SIGNING,
            requiredMode = Schema.RequiredMode.REQUIRED)
    public SigningWorkflowType getType() {
        return super.getType();
    }
}
