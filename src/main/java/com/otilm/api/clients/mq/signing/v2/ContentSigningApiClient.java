package com.otilm.api.clients.mq.signing.v2;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.clients.mq.ProxyClient;
import com.otilm.api.clients.signing.v2.ContentSigningPaths;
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
import java.util.Objects;
import org.springframework.http.ResponseEntity;

/**
 * MQ-proxy implementation of the content-signing client. Every call takes the proxy's own default timeout; this client
 * adds no operation-specific budget of its own.
 */
public class ContentSigningApiClient implements ContentSigningSyncApiClient {

    private static final String HTTP_METHOD_POST = "POST";

    private final ProxyClient proxyClient;

    public ContentSigningApiClient(ProxyClient proxyClient) {
        this.proxyClient = Objects.requireNonNull(proxyClient, "proxyClient is required");
    }

    @Override
    public ComputeDtbsResponseDto computeDtbs(ApiClientConnectorInfo connector, ComputeDtbsRequestDto request)
            throws ConnectorException {
        return post(connector, SignatureFormattingOperation.COMPUTE_DTBS, request, ComputeDtbsResponseDto.class);
    }

    @Override
    public SignedDocumentResponseDto embedSignatureValue(ApiClientConnectorInfo connector,
            EmbedSignatureValueRequestDto request) throws ConnectorException {
        return post(connector, SignatureFormattingOperation.EMBED_SIGNATURE_VALUE, request,
                SignedDocumentResponseDto.class);
    }

    @Override
    public TimestampImprintResponseDto computeSignatureTimestampImprint(ApiClientConnectorInfo connector,
            SignedDocumentRequestDto request) throws ConnectorException {
        return post(connector, SignatureFormattingOperation.COMPUTE_SIGNATURE_TIMESTAMP_IMPRINT, request,
                TimestampImprintResponseDto.class);
    }

    @Override
    public SignedDocumentResponseDto embedSignatureTimestamp(ApiClientConnectorInfo connector,
            EmbedTimestampRequestDto request) throws ConnectorException {
        return post(connector, SignatureFormattingOperation.EMBED_SIGNATURE_TIMESTAMP, request,
                SignedDocumentResponseDto.class);
    }

    @Override
    public TimestampImprintResponseDto computeArchiveTimestampImprint(ApiClientConnectorInfo connector,
            SignedDocumentRequestDto request) throws ConnectorException {
        return post(connector, SignatureFormattingOperation.COMPUTE_ARCHIVE_TIMESTAMP_IMPRINT, request,
                TimestampImprintResponseDto.class);
    }

    @Override
    public SignedDocumentResponseDto embedArchiveTimestamp(ApiClientConnectorInfo connector,
            EmbedTimestampRequestDto request) throws ConnectorException {
        return post(connector, SignatureFormattingOperation.EMBED_ARCHIVE_TIMESTAMP, request,
                SignedDocumentResponseDto.class);
    }

    /**
     * Calls {@code sendRequestForEntity} so a 202 carrying only the tracking handle is not returned as a synchronous
     * result with no document; 200 and 202 cannot be told apart here, so this relies on the proxy overriding that
     * default rather than collapsing both to 200. Both success statuses carry a body, so an absent one is a contract
     * violation rather than an empty result.
     */
    @Override
    public ResponseEntity<ExtendToLevelResponseDto> extendToLevel(ApiClientConnectorInfo connector,
            ExtendToLevelRequestDto request) throws ConnectorException {
        ResponseEntity<ExtendToLevelResponseDto> entity = proxyClient
                .sendRequestForEntity(connector,
                        ContentSigningPaths.operation(SignatureFormattingOperation.EXTEND_TO_LEVEL), HTTP_METHOD_POST,
                        request, ExtendToLevelResponseDto.class);
        requireBody(entity == null ? null : entity.getBody(), SignatureFormattingOperation.EXTEND_TO_LEVEL.getCode(),
                connector);
        return entity;
    }

    @Override
    public ExtendOperationStatusResponseDto getExtendToLevelStatus(ApiClientConnectorInfo connector,
            ExtendOperationTrackingRequestDto request) throws ConnectorException {
        ExtendOperationStatusResponseDto result = proxyClient
                .sendRequest(connector, ContentSigningPaths.EXTEND_TO_LEVEL_STATUS, HTTP_METHOD_POST, request,
                        ExtendOperationStatusResponseDto.class);
        return requireBody(result, "getExtendToLevelStatus", connector);
    }

    /**
     * Normalizes any successful proxy status to cancellation's only contract outcome, a bodiless 204 — the default
     * {@code sendRequestForEntity} wraps the result in {@code ResponseEntity.ok}, which would answer 200 instead. A
     * non-2xx raises, since the sync contract allows cancellation no other returned outcome.
     */
    @Override
    public ResponseEntity<Void> cancelExtendToLevel(ApiClientConnectorInfo connector,
            ExtendOperationTrackingRequestDto request) throws ConnectorException {
        ResponseEntity<Void> response = proxyClient
                .sendRequestForEntity(connector, ContentSigningPaths.EXTEND_TO_LEVEL_CANCEL, HTTP_METHOD_POST, request,
                        Void.class);
        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            throw new ConnectorException("Cancellation of extendToLevel was not accepted", connector);
        }
        return ResponseEntity.noContent().build();
    }

    private <R> R post(ApiClientConnectorInfo connector, SignatureFormattingOperation operation, Object request,
            Class<R> responseType) throws ConnectorException {
        R result = proxyClient
                .sendRequest(connector, ContentSigningPaths.operation(operation), HTTP_METHOD_POST, request,
                        responseType);
        return requireBody(result, operation.getCode(), connector);
    }

    /** An absent body is a non-conformant response, not an empty result: every route here must answer with one. */
    private static <T> T requireBody(T result, String operation, ApiClientConnectorInfo connector)
            throws ConnectorException {
        if (result == null) {
            throw new ConnectorException("Connector returned an empty body for " + operation, connector);
        }
        return result;
    }
}
