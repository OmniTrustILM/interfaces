package com.otilm.api.model.core.v2;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/** What an operator gives to prepare the key rollover of a CVCA. */
@Getter
@Setter
@ToString
@Schema(name = "ClientCvcaRolloverPrepareRequestDto")
public class ClientCvcaRolloverPrepareRequestDto {

    @Schema(description = "The holder reference of the new CVCA key. Its sequence number must differ from the one of "
            + "the current CVCA certificate, since the holder reference identifies the key", example = "SEILMCVCA00002",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "nextHolderReference is required")
    private String nextHolderReference;
}
