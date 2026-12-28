package com.otilm.api.config.serializer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks the field that holds the code of an advertised entry. {@link KnownEntriesDeserializer} drops an entry whose
 * code this version does not know.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AdvertisedCode {
}
