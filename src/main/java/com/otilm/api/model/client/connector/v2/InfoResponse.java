package com.otilm.api.model.client.connector.v2;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.otilm.api.config.serializer.KnownEntriesDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

@Data
public class InfoResponse {

    @Schema(description = "Connector Information", requiredMode = Schema.RequiredMode.REQUIRED)
    private ConnectorInfo connector;

    @Schema(description = "Interfaces supported and implemented by the connector",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonDeserialize(using = KnownEntriesDeserializer.class)
    private List<ConnectorInterfaceInfo> interfaces;
}
