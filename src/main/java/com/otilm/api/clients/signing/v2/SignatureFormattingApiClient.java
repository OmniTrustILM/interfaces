package com.otilm.api.clients.signing.v2;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.clients.BaseApiClient;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.interfaces.client.v2.signing.SignatureFormattingSyncApiClient;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingAttributesDto;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileRequestDto;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileResponseDto;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.SignatureFormattingDeclarationDto;
import jakarta.validation.Validator;
import java.net.URI;
import javax.net.ssl.TrustManager;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * WebClient (HTTP) implementation of the signature formatting client, bounded by the shared
 * {@link com.otilm.api.clients.ClientTuning#responseTimeout()} with no per-operation budget.
 */
public class SignatureFormattingApiClient extends BaseApiClient implements SignatureFormattingSyncApiClient {

    private final SignatureFormattingResponseValidator responseValidator;

    public SignatureFormattingApiClient(WebClient webClient, TrustManager[] defaultTrustManagers, Validator validator) {
        super(webClient, defaultTrustManagers);
        this.responseValidator = new SignatureFormattingResponseValidator(validator);
    }

    @Override
    public SignatureFormattingDeclarationDto getFormattingDeclaration(ApiClientConnectorInfo connector)
            throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.GET, connector, true);

        ResponseEntity<SignatureFormattingDeclarationDto> response = processRequest(r -> r
                .uri(connector.getUrl() + SignatureFormattingPaths.DECLARATION)
                .retrieve()
                .toEntity(SignatureFormattingDeclarationDto.class)
                .block(), request, connector);
        return responseValidator.requireBeanValidDeclaration(response == null ? null : response.getBody(), connector);
    }

    @Override
    public SignatureFormattingAttributesDto listFormattingAttributes(ApiClientConnectorInfo connector,
            SignatureFormattingOperation operation, String family) throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.GET, connector, true);

        ResponseEntity<SignatureFormattingAttributesDto> response = processRequest(r -> r
                .uri(URI.create(connector.getUrl() + SignatureFormattingPaths.attributes(operation, family)))
                .retrieve()
                .toEntity(SignatureFormattingAttributesDto.class)
                .block(), request, connector);
        return responseValidator.requireBeanValidListing(response == null ? null : response.getBody(), connector);
    }

    @Override
    public ValidateSigningProfileResponseDto validateFormattingProfile(ApiClientConnectorInfo connector,
            ValidateSigningProfileRequestDto requestDto) throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.POST, connector, true);

        ResponseEntity<ValidateSigningProfileResponseDto> response = processRequest(r -> r
                .uri(connector.getUrl() + SignatureFormattingPaths.VALIDATE_PROFILE)
                .body(Mono.just(requestDto), ValidateSigningProfileRequestDto.class)
                .retrieve()
                .toEntity(ValidateSigningProfileResponseDto.class)
                .block(), request, connector);
        return responseValidator.requireBeanValidProfileResult(response == null ? null : response.getBody(), connector);
    }
}
