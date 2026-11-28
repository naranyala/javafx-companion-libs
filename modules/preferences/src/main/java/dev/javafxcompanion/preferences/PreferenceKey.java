package dev.javafxcompanion.preferences;

import java.util.Objects;
import java.util.function.Predicate;

/** A typed preference definition, including its storage codec and value constraint. */
public record PreferenceKey<T>(String name, T defaultValue, Codec<T> codec, Predicate<T> validator) {
    public PreferenceKey {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name must not be blank");
        Objects.requireNonNull(defaultValue, "defaultValue");
        Objects.requireNonNull(codec, "codec");
        Objects.requireNonNull(validator, "validator");
        if (!validator.test(defaultValue)) throw new IllegalArgumentException("default value is invalid");
    }

    public interface Codec<T> {
        String encode(T value);
        T decode(String stored);
    }

    public static PreferenceKey<String> stringKey(String name, String fallback) {
        return new PreferenceKey<>(name, fallback, new Codec<>() {
            public String encode(String value) { return value; }
            public String decode(String stored) { return stored; }
        }, value -> true);
    }

    public static PreferenceKey<Integer> integerKey(String name, int fallback, Predicate<Integer> validator) {
        return new PreferenceKey<>(name, fallback, new Codec<>() {
            public String encode(Integer value) { return value.toString(); }
            public Integer decode(String stored) { return Integer.valueOf(stored); }
        }, validator);
    }

    public static PreferenceKey<Boolean> booleanKey(String name, boolean fallback) {
        return new PreferenceKey<>(name, fallback, new Codec<>() {
            public String encode(Boolean value) { return value.toString(); }
            public Boolean decode(String stored) {
                if (!"true".equalsIgnoreCase(stored) && !"false".equalsIgnoreCase(stored)) {
                    throw new IllegalArgumentException("Not a boolean: " + stored);
                }
                return Boolean.valueOf(stored);
            }
        }, value -> true);
    }

    public static PreferenceKey<Long> longKey(String name, long fallback, Predicate<Long> validator) {
        return new PreferenceKey<>(name, fallback, new Codec<>() {
            public String encode(Long value) { return value.toString(); }
            public Long decode(String stored) { return Long.valueOf(stored); }
        }, validator);
    }

    public static <E extends Enum<E>> PreferenceKey<E> enumKey(
            String name, E fallback, Class<E> enumType, Predicate<E> validator) {
        Objects.requireNonNull(enumType, "enumType");
        return new PreferenceKey<>(name, fallback, new Codec<>() {
            public String encode(E value) { return value.name(); }
            public E decode(String stored) { return Enum.valueOf(enumType, stored); }
        }, validator);
    }
}
