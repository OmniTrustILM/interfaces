package com.otilm.api.model.connector.signatures.formatting.v2.declaration.validation;

import com.otilm.api.model.client.signing.profile.workflow.SigningWorkflowType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ContentSigningWorkflowTypeValidator
        implements
            ConstraintValidator<ContentSigningWorkflowType, SigningWorkflowType> {

    @Override
    public boolean isValid(SigningWorkflowType workflowType, ConstraintValidatorContext context) {
        return workflowType == null || workflowType.isContentSigning();
    }
}
