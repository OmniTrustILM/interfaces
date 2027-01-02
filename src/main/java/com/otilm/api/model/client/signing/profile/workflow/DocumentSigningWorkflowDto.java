package com.otilm.api.model.client.signing.profile.workflow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@Schema(name = "DocumentSigningWorkflowDto", description = "Document signing workflow configuration")
@ToString(callSuper = true)
public class DocumentSigningWorkflowDto extends ContentSigningWorkflowDto {

    public DocumentSigningWorkflowDto() {
        super(SigningWorkflowType.DOCUMENT_SIGNING);
    }

    @Override
    @Schema(description = "Signing workflow type", _const = SigningWorkflowType.Codes.DOCUMENT_SIGNING,
            requiredMode = Schema.RequiredMode.REQUIRED)
    public SigningWorkflowType getType() {
        return super.getType();
    }
}
