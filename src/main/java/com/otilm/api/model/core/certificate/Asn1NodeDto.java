package com.otilm.api.model.core.certificate;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = """
        One element of an ASN.1 structure. A constructed element, such as `SEQUENCE`, has `children`. Any other element
        has a readable `value`, its content bytes in `hex`, or both; `NULL` has neither.
        """)
public class Asn1NodeDto {

    @Schema(description = """
            ASN.1 type of the element, such as `SEQUENCE`, `INTEGER` or `UTF8String`. A tagged element has its tag in
            brackets instead, such as `[0]` or `[APPLICATION 1]`. A rarely used type without its own name is `OTHER`.
            """, examples = {"SEQUENCE", "OBJECT IDENTIFIER"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    @Schema(description = """
            Name of an `OBJECT IDENTIFIER`, taken from the custom OIDs, the system OIDs or the names of standard
            identifiers. Absent for an unknown identifier and for every other type.
            """, examples = {"Common Name"}, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String name;

    @Schema(description = """
            Content in readable form. Absent when the content is only available in `hex` or in `children`.

            - `OBJECT IDENTIFIER`: dotted notation
            - `INTEGER` and `ENUMERATED`: decimal number, up to 64 bits
            - `BOOLEAN`: `TRUE` or `FALSE`
            - `UTCTime` and `GeneralizedTime`: ISO 8601 in UTC
            - `BIT STRING`: the bits as `0` and `1`, up to 32 bits
            - character strings, such as `UTF8String`: the text
            """, examples = {"2.5.4.3"}, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String value;

    @Schema(description = """
            Content bytes in lowercase hexadecimal, without the ASN.1 tag and length. For a `BIT STRING`, the count of unused
            bits is left out as well.

            Present for `BIT STRING`, `OCTET STRING`, a number longer than 64 bits, and a tagged element whose type is not
            known. An element of type `OTHER` has its complete encoding here, tag and length included.
            """,
            examples = {"0420a1"}, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String hex;

    @Schema(description = """
            Elements inside this one, in their encoded order. A `BIT STRING` or an `OCTET STRING` has `children` when an
            encoded structure is recognized in it, such as a public key or a certificate extension.
            """, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private List<Asn1NodeDto> children;
}
