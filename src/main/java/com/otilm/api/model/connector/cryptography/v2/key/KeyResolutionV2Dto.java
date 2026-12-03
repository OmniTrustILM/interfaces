package com.otilm.api.model.connector.cryptography.v2.key;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.connector.cryptography.v2.operations.data.IdentifiedDataV2Dto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/** The connector's report for one requested handle, answered under the handle's identifier. */
@Getter
@Setter
@ToString(callSuper = true)
@Schema(name = "KeyResolutionV2Dto", additionalProperties = Schema.AdditionalPropertiesValue.FALSE)
public final class KeyResolutionV2Dto extends KeyEntryV2Dto implements IdentifiedDataV2Dto {

    @Schema(description = "Identifier of the handle this result answers", examples = {"0"},
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "identifier is required")
    private String identifier;

    @Schema(description = "Values of the connector's own create-key attributes, describing the key as the token holds "
            + "it. A value may fall outside the options the create form offers. Each value must carry the UUID and "
            + "name under which the connector's attribute registry (`GET /v2/attributes`) publishes its definition. "
            + "The connector must not list unreadable attributes, platform-reserved attributes and attributes of "
            + "`secret`, `credential` or `resource` content.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private List<@NotNull(
            message = "createKeyAttributes must not contain null items") RequestAttribute> createKeyAttributes;

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "createKeyAttributes must be absent when status is notFound or invalidHandle")
    public boolean isCreateKeyAttributesOnlyForAMatchedKey() {
        return getStatus() == null || getStatus().matchesKey() || createKeyAttributes == null;
    }
}
