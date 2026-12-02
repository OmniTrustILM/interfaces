package com.otilm.api.clients.signing.v2;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.clients.BaseApiClient;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.interfaces.client.v2.signing.ContentSigningSyncApiClient;
import com.otilm.api.model.connector.signatures.contentsigning.common.ComputeDtbsRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ComputeDtbsResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.EmbedSignatureValueRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.EmbedTimestampRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ExtendOperationStatusResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ExtendOperationTrackingRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ExtendToLevelRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.ExtendToLevelResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.SignedDocumentRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.SignedDocumentResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.TimestampImprintResponseDto;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import javax.net.ssl.TrustManager;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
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

    @Override
    public TimestampImprintResponseDto computeArchiveTimestampImprint(ApiClientConnectorInfo connector,
            SignedDocumentRequestDto requestDto) throws ConnectorException {
        return post(connector, SignatureFormattingOperation.COMPUTE_ARCHIVE_TIMESTAMP_IMPRINT, requestDto,
                SignedDocumentRequestDto.class, TimestampImprintResponseDto.class);
    }

    @Override
    public SignedDocumentResponseDto embedArchiveTimestamp(ApiClientConnectorInfo connector,
            EmbedTimestampRequestDto requestDto) throws ConnectorException {
        return post(connector, SignatureFormattingOperation.EMBED_ARCHIVE_TIMESTAMP, requestDto,
                EmbedTimestampRequestDto.class, SignedDocumentResponseDto.class);
    }

    /**
     * Extension may fetch and therefore uses the connector deployment's timeout without a client-side override. The
     * response status is preserved so a 202 tracking response is not mistaken for a synchronous document.
     */
    @Override
    public ResponseEntity<ExtendToLevelResponseDto> extendToLevel(ApiClientConnectorInfo connector,
            ExtendToLevelRequestDto requestDto) throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.POST, connector, true);

        return processRequest(r -> requireEntityBody(
                r
                        .uri(connector.getUrl()
                                + ContentSigningPaths.operation(SignatureFormattingOperation.EXTEND_TO_LEVEL))
                        .body(Mono.just(requestDto), ExtendToLevelRequestDto.class)
                        .retrieve()
                        .toEntity(ExtendToLevelResponseDto.class),
                SignatureFormattingOperation.EXTEND_TO_LEVEL.getCode()), request, connector);
    }

    /** Both success statuses carry a body, so an absent one is a contract violation rather than an empty result. */
    private static <T> ResponseEntity<T> requireEntityBody(Mono<ResponseEntity<T>> mono, String context) {
        ResponseEntity<T> entity = requireResponse(mono, context);
        if (entity.getBody() == null) {
            throw new IllegalStateException("Connector returned an empty body for " + context);
        }
        return entity;
    }

    @Override
    public ExtendOperationStatusResponseDto getExtendToLevelStatus(ApiClientConnectorInfo connector,
            ExtendOperationTrackingRequestDto requestDto) throws ConnectorException {
        return postTo(connector, ContentSigningPaths.EXTEND_TO_LEVEL_STATUS, "getExtendToLevelStatus", requestDto,
                ExtendOperationTrackingRequestDto.class, ExtendOperationStatusResponseDto.class);
    }

    /** Cancellation answers 204 with no body, so there is nothing to decode; any non-2xx raises instead. */
    @Override
    public ResponseEntity<Void> cancelExtendToLevel(ApiClientConnectorInfo connector,
            ExtendOperationTrackingRequestDto requestDto) throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.POST, connector, true);

        return processRequest(r -> requireResponse(r
                .uri(connector.getUrl() + ContentSigningPaths.EXTEND_TO_LEVEL_CANCEL)
                .body(Mono.just(requestDto), ExtendOperationTrackingRequestDto.class)
                .retrieve()
                .toBodilessEntity(), "cancelExtendToLevel"), request, connector);
    }

    private <B, R> R post(ApiClientConnectorInfo connector, SignatureFormattingOperation operation, B requestDto,
            Class<B> bodyType, Class<R> responseType) throws ConnectorException {
        return postTo(connector, ContentSigningPaths.operation(operation), operation.getCode(), requestDto, bodyType,
                responseType);
    }

    private <B, R> R postTo(ApiClientConnectorInfo connector, String path, String operationName, B requestDto,
            Class<B> bodyType, Class<R> responseType) throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.POST, connector, true);

        return processRequest(r -> requireBody(r
                .uri(connector.getUrl() + path)
                .body(Mono.just(requestDto), bodyType)
                .retrieve()
                .toEntity(responseType), operationName), request, connector);
    }
}
