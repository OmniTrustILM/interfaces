package com.otilm.api.model.connector.signatures.formatting.v2.declaration.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** An absent workflow type is valid, because the platform derives it from the family code. */
@Constraint(validatedBy = ContentSigningWorkflowTypeValidator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ContentSigningWorkflowType {

    String message() default "must be document_signing, code_signing or custom_signing";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
