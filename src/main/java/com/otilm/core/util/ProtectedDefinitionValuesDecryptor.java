package com.otilm.core.util;

import com.otilm.api.model.common.attribute.common.AttributeContent;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import java.util.List;

/**
 * Gives {@link AttributeDefinitionUtils#validateAttributes(List, List, ProtectedDefinitionValuesDecryptor)} the
 * plaintext definition values of a non-extensible list whose protection level is {@code ENCRYPTED}. The definition
 * alone cannot be decrypted: the ciphertext and the key are held by whoever stored it.
 */
@FunctionalInterface
public interface ProtectedDefinitionValuesDecryptor {

    /**
     * The definition's values in plaintext, in any order. It is called only for a definition that carries values, so
     * returning none, like throwing a runtime exception, refuses the attribute with an error that names only the
     * attribute.
     */
    List<AttributeContent> decrypt(BaseAttribute definition);
}
