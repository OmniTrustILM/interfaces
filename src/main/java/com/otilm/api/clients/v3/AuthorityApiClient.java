package com.otilm.api.clients.v3;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.clients.BaseApiClient;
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
import java.util.List;
import javax.net.ssl.TrustManager;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * WebClient (HTTP) implementation of v3 Authority API client.
 *
 * <p>
 * Path constants are part of the v3 connector API contract — they describe the routes a v3 connector implementation
 * must expose, not configurable URIs. Mirror of {@link com.otilm.api.clients.mq.v3.AuthorityApiClient}.
 * </p>
 *
 * <p>
 * v3 is stateless: no authorityUuid path parameter — authority identity travels in the request DTO's
 * authorityAttributes. checkAuthorityConnection takes a List&lt;RequestAttribute&gt; directly since it validates
 * attributes before any authority exists.
 * </p>
 */
@SuppressWarnings("java:S1075") // contract paths, not configurable URIs
public class AuthorityApiClient extends BaseApiClient implements AuthoritySyncApiClient {

    private static final ParameterizedTypeReference<List<ListedCertificateType>> LISTED_CERTIFICATE_TYPES = new ParameterizedTypeReference<>() {
    };

    private static final String AUTHORITY_BASE_CONTEXT = "/v3/authorityProvider/authorities";
    private static final String AUTHORITY_ATTRIBUTES_CONTEXT = AUTHORITY_BASE_CONTEXT + "/attributes";
    private static final String AUTHORITY_RA_PROFILE_ATTRIBUTES_CONTEXT = AUTHORITY_BASE_CONTEXT
            + "/raProfile/attributes";
    private static final String AUTHORITY_CRL_CONTEXT = AUTHORITY_BASE_CONTEXT + "/crl";
    private static final String AUTHORITY_CA_CERTIFICATES_CONTEXT = AUTHORITY_BASE_CONTEXT + "/caCertificates";
    private static final String AUTHORITY_CERTIFICATE_TYPES_CONTEXT = AUTHORITY_BASE_CONTEXT + "/certificateTypes";
    private static final String AUTHORITY_CVCA_ROLLOVER_CONTEXT = AUTHORITY_BASE_CONTEXT + "/cvcaRollover";

    private static final ParameterizedTypeReference<List<RequestAttribute>> ATTRIBUTE_LIST_TYPE_REF = new ParameterizedTypeReference<>() {
    };

    public AuthorityApiClient(WebClient webClient, TrustManager[] defaultTrustManagers) {
        this.webClient = webClient;
        this.defaultTrustManagers = defaultTrustManagers;
    }

    @Override
    public List<BaseAttribute> listAuthorityAttributes(ApiClientConnectorInfo connector) throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.GET, connector, true);

        return processRequest(r -> requireBody(
                r.uri(connector.getUrl() + AUTHORITY_ATTRIBUTES_CONTEXT).retrieve().toEntityList(BaseAttribute.class),
                "listAuthorityAttributes"), request, connector);
    }

    @Override
    public ResponseEntity<AuthorityConnectionResponseDto> checkAuthorityConnection(ApiClientConnectorInfo connector,
            List<RequestAttribute> authorityAttributes) throws ValidationException, ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.POST, connector, true);

        return processRequest(
                r -> requireResponse(r
                        .uri(connector.getUrl() + AUTHORITY_BASE_CONTEXT)
                        .body(Mono.just(authorityAttributes), ATTRIBUTE_LIST_TYPE_REF)
                        .retrieve()
                        .toEntity(AuthorityConnectionResponseDto.class), "checkAuthorityConnection"),
                request, connector);
    }

    @Override
    public List<BaseAttribute> listRaProfileAttributes(ApiClientConnectorInfo connector,
            List<RequestAttribute> authorityAttributes) throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.POST, connector, true);

        return processRequest(r -> requireBody(r
                .uri(connector.getUrl() + AUTHORITY_RA_PROFILE_ATTRIBUTES_CONTEXT)
                .body(Mono.just(authorityAttributes), ATTRIBUTE_LIST_TYPE_REF)
                .retrieve()
                .toEntityList(BaseAttribute.class), "listRaProfileAttributes"), request, connector);
    }

    @Override
    public CrlResponseDto getCrl(ApiClientConnectorInfo connector, CrlRequestDtoV3 requestDto)
            throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.POST, connector, true);

        return processRequest(r -> requireBody(r
                .uri(connector.getUrl() + AUTHORITY_CRL_CONTEXT)
                .body(Mono.just(requestDto), CrlRequestDtoV3.class)
                .retrieve()
                .toEntity(CrlResponseDto.class), "getCrl"), request, connector);
    }

    @Override
    public CaCertificatesResponseDto getCaCertificates(ApiClientConnectorInfo connector,
            CaCertificatesRequestDtoV3 requestDto) throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.POST, connector, true);

        return processRequest(r -> requireBody(r
                .uri(connector.getUrl() + AUTHORITY_CA_CERTIFICATES_CONTEXT)
                .body(Mono.just(requestDto), CaCertificatesRequestDtoV3.class)
                .retrieve()
                .toEntity(CaCertificatesResponseDto.class), "getCaCertificates"), request, connector);
    }

    @Override
    public List<SupportedCertificateTypeDtoV3> listCertificateTypes(ApiClientConnectorInfo connector,
            CertificateTypesRequestDtoV3 requestDto) throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.POST, connector, true);

        // toEntity, not toEntityList: decoding element by element would drop a null entry before requireValid can
        // refuse it
        ResponseEntity<List<ListedCertificateType>> response = processRequest(r -> requireResponse(r
                .uri(connector.getUrl() + AUTHORITY_CERTIFICATE_TYPES_CONTEXT)
                .body(Mono.just(requestDto), CertificateTypesRequestDtoV3.class)
                .retrieve()
                .toEntity(LISTED_CERTIFICATE_TYPES), "listCertificateTypes"), request, connector);
        List<ListedCertificateType> listed = response.getBody() != null ? response.getBody() : List.of();
        return SupportedCertificateTypes.requireValid(listed, connector);
    }

    @Override
    public CvcaRolloverPrepareResponseDto prepareCvcaRollover(ApiClientConnectorInfo connector,
            CvcaRolloverPrepareRequestDtoV3 requestDto) throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.POST, connector, true);

        return processRequest(r -> requireResponse(r
                .uri(connector.getUrl() + AUTHORITY_CVCA_ROLLOVER_CONTEXT + "/prepare")
                .body(Mono.just(requestDto), CvcaRolloverPrepareRequestDtoV3.class)
                .retrieve()
                .toEntity(CvcaRolloverPrepareResponseDto.class), "prepareCvcaRollover"), request, connector).getBody();
    }

    @Override
    public ResponseEntity<Void> activateCvcaRollover(ApiClientConnectorInfo connector,
            CvcaRolloverRequestDtoV3 requestDto) throws ConnectorException {
        return sendRolloverRequest(connector, "/activate", requestDto, "activateCvcaRollover");
    }

    @Override
    public ResponseEntity<Void> cancelCvcaRollover(ApiClientConnectorInfo connector,
            CvcaRolloverRequestDtoV3 requestDto) throws ConnectorException {
        return sendRolloverRequest(connector, "/cancel", requestDto, "cancelCvcaRollover");
    }

    private ResponseEntity<Void> sendRolloverRequest(ApiClientConnectorInfo connector, String operation,
            CvcaRolloverRequestDtoV3 requestDto, String name) throws ConnectorException {
        WebClient.RequestBodyUriSpec request = prepareRequest(HttpMethod.POST, connector, true);

        return processRequest(r -> requireResponse(r
                .uri(connector.getUrl() + AUTHORITY_CVCA_ROLLOVER_CONTEXT + operation)
                .body(Mono.just(requestDto), CvcaRolloverRequestDtoV3.class)
                .retrieve()
                .toBodilessEntity(), name), request, connector);
    }
}
