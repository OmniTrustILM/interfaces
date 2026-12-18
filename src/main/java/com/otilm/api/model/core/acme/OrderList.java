package com.otilm.api.model.core.acme;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Orders list of an ACME account as defined in RFC 8555, section 7.1.2.1.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderList {

    @Schema(description = "URLs of the Orders of the Account", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "[\"https://someserver.com/api/v1/protocols/acme/profile/order/YT65KFut6\"]")
    private List<String> orders;
}
