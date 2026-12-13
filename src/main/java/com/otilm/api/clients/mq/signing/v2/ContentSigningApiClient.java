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
import com.otilm.api.model.connector.signatures.contentsigning.common.SignedDocumentRequestDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.SignedDocumentResponseDto;
import com.otilm.api.model.connector.signatures.contentsigning.common.TimestampImprintResponseDto;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import java.util.Objects;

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
