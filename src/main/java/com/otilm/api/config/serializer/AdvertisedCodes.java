package com.otilm.api.config.serializer;

import com.otilm.api.model.common.enums.IPlatformEnum;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The codes of one platform enum, for reading what a connector advertises without refusing codes added later. */
public final class AdvertisedCodes {

    private static final Logger logger = LoggerFactory.getLogger(AdvertisedCodes.class);

    private static final int MAX_LOGGED_CODES = 20;
    private static final int MAX_LOGGED_CODE_LENGTH = 64;

    private final String enumName;
    private final Map<String, Object> constantsByCode;

    private AdvertisedCodes(Class<?> enumType) {
        this.enumName = enumType.getSimpleName();
        this.constantsByCode = Arrays
                .stream(enumType.getEnumConstants())
                .collect(Collectors.toMap(constant -> ((IPlatformEnum) constant).getCode(), Function.identity()));
    }

    public static AdvertisedCodes of(Class<?> enumType) {
        if (!enumType.isEnum() || !IPlatformEnum.class.isAssignableFrom(enumType)) {
            throw new IllegalArgumentException(enumType.getName() + " is not a platform enum");
        }
        return new AdvertisedCodes(enumType);
    }

    public static Field codeFieldOf(Class<?> entryType) {
        List<Field> marked = Arrays
                .stream(entryType.getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(AdvertisedCode.class))
                .toList();
        if (marked.size() != 1) {
            throw new IllegalArgumentException(
                    entryType.getName() + " must declare exactly one @AdvertisedCode field, found " + marked.size());
        }
        return marked.getFirst();
    }

    /** Returns the constant with exactly this code, or {@code null} when this version does not know it. */
    public Object find(String code) {
        return constantsByCode.get(code);
    }

    public void warnSkipped(List<String> skipped) {
        if (skipped.isEmpty()) {
            return;
        }
        String named = skipped
                .stream()
                .limit(MAX_LOGGED_CODES)
                .map(AdvertisedCodes::loggable)
                .collect(Collectors.joining(", "));
        int unnamed = skipped.size() - MAX_LOGGED_CODES;
        logger
                .warn("Skipped {} codes this version does not know: [{}{}]", enumName, named,
                        unnamed > 0 ? ", " + unnamed + " more" : "");
    }

    /** The code is text the connector controls, so it must not break the log line or flood it. */
    private static String loggable(String code) {
        return StringUtils.abbreviate(code.replaceAll("[\\p{Cc}\\p{Zl}\\p{Zp}]", "?"), MAX_LOGGED_CODE_LENGTH);
    }
}
