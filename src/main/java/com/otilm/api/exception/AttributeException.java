package com.otilm.api.exception;

import com.otilm.api.model.common.attribute.common.AttributeType;
import lombok.Getter;

@Getter
public class AttributeException extends Exception implements PlatformException {

    private String uuid;
    private String name;
    private AttributeType type;
    private String connectorUuid;

    public AttributeException() {
        super();
    }

    public AttributeException(String reason) {
        super(reason);
    }

    public AttributeException(String reason, String uuid, String name, AttributeType type, String connectorUuid) {
        super(reason);
        this.uuid = uuid;
        this.name = name;
        this.type = type;
        this.connectorUuid = connectorUuid;
    }

    /** The refusal without the attribute's identity, fit to show beside the attribute it refuses. */
    public String getReason() {
        return super.getMessage();
    }

    /** The reason followed by the attribute's identity, when the exception names an attribute. */
    @Override
    public String getMessage() {
        return type == null
                ? getReason()
                : "%s|Attribute[UUID=%s, Name=%s, Type=%s, ConnectorUUID=%s]"
                        .formatted(getReason(), uuid, name, type.getLabel(), connectorUuid);
    }
}
