package com.otilm.api.interfaces.client.v2.signing;

import com.otilm.api.clients.ApiClientConnectorInfo;
import com.otilm.api.exception.ConnectorException;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingAttributesDto;
import com.otilm.api.model.connector.signatures.formatting.v2.SignatureFormattingOperation;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileRequestDto;
import com.otilm.api.model.connector.signatures.formatting.v2.ValidateSigningProfileResponseDto;
import com.otilm.api.model.connector.signatures.formatting.v2.declaration.SignatureFormattingDeclarationDto;

/**
 * Typed client for the signatureFormatting v2 configuration routes a content-signing connector serves, implemented once
 * over REST and once over the MQ proxy.
 */
public interface SignatureFormattingSyncApiClient {

    SignatureFormattingDeclarationDto getFormattingDeclaration(ApiClientConnectorInfo connector)
            throws ConnectorException;

    /** The attribute schema configuring one operation for one of the families the connector declares. */
    SignatureFormattingAttributesDto listFormattingAttributes(ApiClientConnectorInfo connector,
            SignatureFormattingOperation operation, String family) throws ConnectorException;

    /** A profile's problems arrive as errors in the response. */
    ValidateSigningProfileResponseDto validateFormattingProfile(ApiClientConnectorInfo connector,
            ValidateSigningProfileRequestDto request) throws ConnectorException;
}
