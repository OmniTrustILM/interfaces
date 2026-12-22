package com.otilm.core.util;

import com.otilm.api.model.common.attribute.common.AttributeContent;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Gives {@link AttributeDefinitionUtils#validateAttributes(List, List, ProtectedDefinitionValuesDecryptor)} the
 * plaintext definition values of a non-extensible list whose protection level is {@code ENCRYPTED}. The definition
 * alone cannot be decrypted: the ciphertext and the key are held by whoever stored it.
 */
@FunctionalInterface
public interface ProtectedDefinitionValuesDecryptor {

    /**
     * The definition's values in plaintext, in any order. An empty list or {@code null} means the definition carries no
     * values, so any value is accepted. A runtime exception it throws refuses the attribute with an error that names
     * only the attribute.
     */
    @Nullable
    List<AttributeContent> decrypt(BaseAttribute definition);
}
