package org.embeddedt.modernfix.core.config;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

public abstract class OptionType<T> {
    public static final OptionType<Boolean> BOOLEAN = new OptionType<Boolean>() {
        @Override
        public Boolean parse(String s) {
            if (s.equalsIgnoreCase("true")) {
                return Boolean.TRUE;
            } else if (s.equalsIgnoreCase("false")) {
                return Boolean.FALSE;
            } else {
                throw new IllegalArgumentException(s);
            }
        }

        @Override
        public String serialize(Boolean value) {
            return value.toString();
        }

        @Override
        public Class<Boolean> type() {
            return Boolean.class;
        }
    };

    private static final ConcurrentHashMap<Class<? extends Enum<?>>, OptionType<? extends Enum<?>>> ENUM_TYPES = new ConcurrentHashMap<>();

    private OptionType() {

    }

    public abstract Class<T> type();
    public abstract T parse(String s) throws IllegalArgumentException;
    public abstract String serialize(T value);

    /**
     * The values this type accepts, for documenting the option; null if they can't be listed.
     */
    public List<String> allowedValues() {
        return null;
    }

    private static <T extends Enum<T>> OptionType<T> createEnumType(Class<T> enumClass) {
        return new OptionType<>() {
            @Override
            public T parse(String s) throws IllegalArgumentException {
                return Enum.valueOf(enumClass, s.toUpperCase(Locale.ROOT));
            }

            @Override
            public String serialize(T value) {
                return value.name();
            }

            @Override
            public Class<T> type() {
                return enumClass;
            }

            @Override
            public List<String> allowedValues() {
                return Arrays.stream(enumClass.getEnumConstants()).map(Enum::name).toList();
            }
        };
    }

    @SuppressWarnings("unchecked")
    public static <T extends Enum<T>> OptionType<T> enumType(Class<T> enumClass) {
        return (OptionType<T>)ENUM_TYPES.computeIfAbsent(enumClass, k -> createEnumType((Class<T>)k));
    }
}
