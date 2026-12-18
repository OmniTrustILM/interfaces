package com.otilm.api.clients.mq.signing.v2;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.clients.mq.ProxyClient;
import com.otilm.api.clients.signing.v2.SignatureFormattingPaths;
import com.otilm.api.clients.signing.v2.SignatureFormattingResponseValidator;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.interfaces.client.v2.signing.SignatureFormattingSyncApiClient;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingAttributesDto;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileRequestDto;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileResponseDto;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.SignatureFormattingDeclarationDto;
import jakarta.validation.Validator;
import java.util.Objects;

/**
 * MQ-proxy implementation of the signature formatting client. Every call takes the proxy's own default timeout; this
 * client adds no operation-specific budget of its own.
 */
public class SignatureFormattingApiClient implements SignatureFormattingSyncApiClient {

    private static final String HTTP_METHOD_GET = "GET";
    private static final String HTTP_METHOD_POST = "POST";

    private final ProxyClient proxyClient;
    private final SignatureFormattingResponseValidator responseValidator;

    public SignatureFormattingApiClient(ProxyClient proxyClient, Validator validator) {
        this.proxyClient = Objects.requireNonNull(proxyClient, "proxyClient is required");
        this.responseValidator = new SignatureFormattingResponseValidator(validator);
    }

    @Override
    public SignatureFormattingDeclarationDto getFormattingDeclaration(ApiClientConnectorInfo connector)
            throws ConnectorException {
        SignatureFormattingDeclarationDto result = proxyClient
                .sendRequest(connector, SignatureFormattingPaths.DECLARATION, HTTP_METHOD_GET, null,
                        SignatureFormattingDeclarationDto.class);
        return responseValidator.requireBeanValidDeclaration(result, connector);
    }

    @Override
    public SignatureFormattingAttributesDto listFormattingAttributes(ApiClientConnectorInfo connector,
            SignatureFormattingOperation operation, String family) throws ConnectorException {
        SignatureFormattingAttributesDto result = proxyClient
                .sendRequest(connector, SignatureFormattingPaths.attributes(operation, family), HTTP_METHOD_GET, null,
                        SignatureFormattingAttributesDto.class);
        return responseValidator.requireBeanValidListing(result, connector);
    }

    @Override
    public ValidateSigningProfileResponseDto validateFormattingProfile(ApiClientConnectorInfo connector,
            ValidateSigningProfileRequestDto request) throws ConnectorException {
        ValidateSigningProfileResponseDto result = proxyClient
                .sendRequest(connector, SignatureFormattingPaths.VALIDATE_PROFILE, HTTP_METHOD_POST, request,
                        ValidateSigningProfileResponseDto.class);
        return responseValidator.requireBeanValidProfileResult(result, connector);
    }
}
