package com.otilm.api.clients.signing.v2;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingAttributesDto;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileResponseDto;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.SignatureFormattingDeclarationDto;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** Refuses a connector's response when it is absent or breaks the rules its DTOs carry. */
public final class SignatureFormattingResponseValidator {

    private final Validator validator;

    public SignatureFormattingResponseValidator(Validator validator) {
        this.validator = Objects.requireNonNull(validator, "validator is required");
    }

    public SignatureFormattingDeclarationDto requireBeanValidDeclaration(SignatureFormattingDeclarationDto declaration,
            ApiClientConnectorInfo connector) throws ConnectorException {
        return requireBeanValid(declaration, "getFormattingDeclaration", "formatting declaration", connector);
    }

    public SignatureFormattingAttributesDto requireBeanValidListing(SignatureFormattingAttributesDto listing,
            ApiClientConnectorInfo connector) throws ConnectorException {
        return requireBeanValid(listing, "listFormattingAttributes", "formatting attribute listing", connector);
    }

    public ValidateSigningProfileResponseDto requireBeanValidProfileResult(ValidateSigningProfileResponseDto result,
            ApiClientConnectorInfo connector) throws ConnectorException {
        return requireBeanValid(result, "validateFormattingProfile", "profile validation result", connector);
    }

    private <T> T requireBeanValid(T response, String operation, String subject, ApiClientConnectorInfo connector)
            throws ConnectorException {
        if (response == null) {
            throw new ConnectorException("Connector returned an empty body for " + operation, connector);
        }
        Set<ConstraintViolation<T>> violations = validator.validate(response);
        if (!violations.isEmpty()) {
            throw new ConnectorException("Connector returned an invalid " + subject + ": "
                    + violations
                            .stream()
                            .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                            .sorted()
                            .collect(Collectors.joining(", ")),
                    connector);
        }
        return response;
    }
}
