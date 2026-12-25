package com.otilm.api.model.connector.discovery.v2;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.otilm.api.config.serializer.KnownEntriesDeserializer;
import java.util.ArrayList;

/**
 * The resource types a discovery connector supports, as its bare JSON array. A named type, because the array has no
 * enclosing field that could name the reader.
 */
@JsonDeserialize(using = KnownEntriesDeserializer.class)
public class DiscoverySupportedResources extends ArrayList<DiscoverySupportedResourceDto> {

    private static final long serialVersionUID = 1L;
}
