package com.otilm.api.clients.signing.v2;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.clients.BaseApiClient;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.interfaces.client.v2.signing.ContentSigningSyncApiClient;
import com.otilm.api.model.connector.signatures.contentsigning.common.ComputeDtbsRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ComputeDtbsResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.EmbedSignatureValueRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.EmbedTimestampRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.SignedDocumentRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.SignedDocumentResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.TimestampImprintResponseDto;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import javax.net.ssl.TrustManager;
import org.springframework.http.HttpMethod;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * WebClient (HTTP) implementation of the content-signing client, bounded by the shared
 * {@link com.otilm.api.clients.ClientTuning#responseTimeout()} with no per-operation budget.
 */
public class ContentSigningApiClient extends BaseApiClient implements ContentSigningSyncApiClient {

    public ContentSigningApiClient(WebClient webClient, TrustManager[] defaultTrustManagers) {
        super(webClient, defaultTrustManagers);
    }

    @Override
    public ComputeDtbsResponseDto computeDtbs(ApiClientConnectorInfo connector, ComputeDtbsRequestDto requestDto)
            throws ConnectorException {
        return post(connector, SignatureFormattingOperation.COMPUTE_DTBS, requestDto, ComputeDtbsRequestDto.class,
                ComputeDtbsResponseDto.class);
    }

    @Override
    public SignedDocumentResponseDto embedSignatureValue(ApiClientConnectorInfo connector,
            EmbedSignatureValueRequestDto requestDto) throws ConnectorException {
        return post(connector, SignatureFormattingOperation.EMBED_SIGNATURE_VALUE, requestDto,
                EmbedSignatureValueRequestDto.class, SignedDocumentResponseDto.class);
    }

    @Override
    public TimestampImprintResponseDto computeSignatureTimestampImprint(ApiClientConnectorInfo connector,
            SignedDocumentRequestDto requestDto) throws ConnectorException {
        return post(connector, SignatureFormattingOperation.COMPUTE_SIGNATURE_TIMESTAMP_IMPRINT, requestDto,
                SignedDocumentRequestDto.class, TimestampImprintResponseDto.class);
    }

    @Override
    public SignedDocumentResponseDto embedSignatureTimestamp(ApiClientConnectorInfo connector,
            EmbedTimestampRequestDto requestDto) throws ConnectorException {
        return post(connector, SignatureFormattingOperation.EMBED_SIGNATURE_TIMESTAMP, requestDto,
                EmbedTimestampRequestDto.class, SignedDocumentResponseDto.class);
    }

    private <B, R> R post(ApiClientConnectorInfo connector, SignatureFormattingOperation operation, B requestDto,
            Class<B> bodyType, Class<R> responseType) throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.POST, connector, true);

        return processRequest(r -> requireBody(r
                .uri(connector.getUrl() + ContentSigningPaths.operation(operation))
                .body(Mono.just(requestDto), bodyType)
                .retrieve()
                .toEntity(responseType), operation.getCode()), request, connector);
    }
}
