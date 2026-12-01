package com.otilm.api.clients.mq.v3;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.clients.mq.ProxyClient;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.interfaces.client.v3.AuthoritySyncApiClient;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import com.otilm.api.model.connector.v3.authority.AuthorityConnectionResponseDto;
import com.otilm.api.model.connector.v3.authority.CaCertificatesRequestDtoV3;
import com.otilm.api.model.connector.v3.authority.CaCertificatesResponseDto;
import com.otilm.api.model.connector.v3.authority.CertificateTypesRequestDtoV3;
import com.otilm.api.model.connector.v3.authority.CrlRequestDtoV3;
import com.otilm.api.model.connector.v3.authority.CrlResponseDto;
import com.otilm.api.model.connector.v3.authority.CvcaRolloverPrepareRequestDtoV3;
import com.otilm.api.model.connector.v3.authority.CvcaRolloverPrepareResponseDto;
import com.otilm.api.model.connector.v3.authority.CvcaRolloverRequestDtoV3;
import com.otilm.api.model.connector.v3.authority.ListedCertificateType;
import com.otilm.api.model.connector.v3.authority.SupportedCertificateTypeDtoV3;
import com.otilm.api.model.connector.v3.authority.SupportedCertificateTypes;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.ResponseEntity;

/**
 * MQ-based implementation of v3 Authority API client. Mirror of {@link com.otilm.api.clients.v3.AuthorityApiClient}.
 */
@SuppressWarnings("java:S1075") // contract paths, not configurable URIs
public class AuthorityApiClient implements AuthoritySyncApiClient {

    private static final String BASE_PATH = "/v3/authorityProvider/authorities";
    private static final String PATH_ATTRIBUTES = BASE_PATH + "/attributes";
    private static final String PATH_RA_PROFILE_ATTRIBUTES = BASE_PATH + "/raProfile/attributes";
    private static final String PATH_CRL = BASE_PATH + "/crl";
    private static final String PATH_CA_CERTIFICATES = BASE_PATH + "/caCertificates";
    private static final String PATH_CERTIFICATE_TYPES = BASE_PATH + "/certificateTypes";
    private static final String PATH_CVCA_ROLLOVER_PREPARE = BASE_PATH + "/cvcaRollover/prepare";
    private static final String PATH_CVCA_ROLLOVER_ACTIVATE = BASE_PATH + "/cvcaRollover/activate";
    private static final String PATH_CVCA_ROLLOVER_CANCEL = BASE_PATH + "/cvcaRollover/cancel";

    private static final String HTTP_METHOD_GET = "GET";
    private static final String HTTP_METHOD_POST = "POST";

    private final ProxyClient proxyClient;

    public AuthorityApiClient(ProxyClient proxyClient) {
        this.proxyClient = proxyClient;
    }

    @Override
    public List<BaseAttribute> listAuthorityAttributes(ApiClientConnectorInfo connector) throws ConnectorException {
        BaseAttribute[] result = proxyClient
                .sendRequest(connector, PATH_ATTRIBUTES, HTTP_METHOD_GET, null, BaseAttribute[].class);
        return Arrays.asList(result);
    }

    @Override
    public ResponseEntity<AuthorityConnectionResponseDto> checkAuthorityConnection(ApiClientConnectorInfo connector,
            List<RequestAttribute> attributes) throws ValidationException, ConnectorException {
        return proxyClient
                .sendRequestForEntity(connector, BASE_PATH, HTTP_METHOD_POST, attributes,
                        AuthorityConnectionResponseDto.class);
    }

    @Override
    public List<BaseAttribute> listRaProfileAttributes(ApiClientConnectorInfo connector,
            List<RequestAttribute> authorityAttributes) throws ConnectorException {
        BaseAttribute[] result = proxyClient
                .sendRequest(connector, PATH_RA_PROFILE_ATTRIBUTES, HTTP_METHOD_POST, authorityAttributes,
                        BaseAttribute[].class);
        return Arrays.asList(result);
    }

    @Override
    public CrlResponseDto getCrl(ApiClientConnectorInfo connector, CrlRequestDtoV3 requestDto)
            throws ConnectorException {
        return proxyClient.sendRequest(connector, PATH_CRL, HTTP_METHOD_POST, requestDto, CrlResponseDto.class);
    }

    @Override
    public CaCertificatesResponseDto getCaCertificates(ApiClientConnectorInfo connector,
            CaCertificatesRequestDtoV3 requestDto) throws ConnectorException {
        return proxyClient
                .sendRequest(connector, PATH_CA_CERTIFICATES, HTTP_METHOD_POST, requestDto,
                        CaCertificatesResponseDto.class);
    }

    @Override
    public List<SupportedCertificateTypeDtoV3> listCertificateTypes(ApiClientConnectorInfo connector,
            CertificateTypesRequestDtoV3 requestDto) throws ConnectorException {
        ListedCertificateType[] result = proxyClient
                .sendRequest(connector, PATH_CERTIFICATE_TYPES, HTTP_METHOD_POST, requestDto,
                        ListedCertificateType[].class);
        return SupportedCertificateTypes.requireValid(result == null ? List.of() : Arrays.asList(result), connector);
    }

    @Override
    public CvcaRolloverPrepareResponseDto prepareCvcaRollover(ApiClientConnectorInfo connector,
            CvcaRolloverPrepareRequestDtoV3 requestDto) throws ConnectorException {
        CvcaRolloverPrepareResponseDto result = proxyClient
                .sendRequest(connector, PATH_CVCA_ROLLOVER_PREPARE, HTTP_METHOD_POST, requestDto,
                        CvcaRolloverPrepareResponseDto.class);
        if (result == null) {
            throw new ConnectorException("Connector returned an empty body for " + PATH_CVCA_ROLLOVER_PREPARE,
                    connector);
        }
        return result;
    }

    @Override
    public ResponseEntity<Void> activateCvcaRollover(ApiClientConnectorInfo connector,
            CvcaRolloverRequestDtoV3 requestDto) throws ConnectorException {
        return proxyClient
                .sendRequestForEntity(connector, PATH_CVCA_ROLLOVER_ACTIVATE, HTTP_METHOD_POST, requestDto, Void.class);
    }

    @Override
    public ResponseEntity<Void> cancelCvcaRollover(ApiClientConnectorInfo connector,
            CvcaRolloverRequestDtoV3 requestDto) throws ConnectorException {
        return proxyClient
                .sendRequestForEntity(connector, PATH_CVCA_ROLLOVER_CANCEL, HTTP_METHOD_POST, requestDto, Void.class);
    }
}
