package com.otilm.api.model.connector.signatures.formatting.v2;

import com.otilm.api.model.common.attribute.common.BaseAttribute;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@Schema(name = "SignatureFormattingAttributes",
        description = "Formatting attribute definitions as a pair of lists, split by whether a signing request may "
                + "set them; no attribute's `properties.group` may start with `" + ReservedAttributeGroups.PREFIX
                + "`, the prefix the platform reserves for its own attribute groups")
public class SignatureFormattingAttributesDto {

    @NotNull
    @Schema(description = "Definitions of the attributes the operator alone sets on the Signing Profile",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<@NotNull BaseAttribute> signingProfileAttributes = new ArrayList<>();

    @NotNull
    @Schema(description = "Definitions of the data attributes a signing request may override when the Signing "
            + "Profile's `allowedSigningRequestAttributes` names the attribute or its permission group from "
            + "`properties.group`", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<@NotNull BaseAttribute> signingRequestAttributes = new ArrayList<>();

    /** Other repositories call this positionally. A generated constructor would change with every added field. */
    public SignatureFormattingAttributesDto(List<BaseAttribute> signingProfileAttributes,
            List<BaseAttribute> signingRequestAttributes) {
        this.signingProfileAttributes = signingProfileAttributes;
        this.signingRequestAttributes = signingRequestAttributes;
    }
}
