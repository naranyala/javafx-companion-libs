package dev.javafxcompanion.preferences;

import java.util.Objects;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/**
 * Typed facade over JDK Preferences. Instances do not own or close their node.
 * Values are stored as plain strings; this API is not suitable for secrets.
 * Backend read/write/flush failures follow the JDK Preferences behavior.
 * Keys are identified only by their name in the backing node: using the same
 * name with incompatible types or codecs causes collisions and is the caller's
 * responsibility to avoid.
 */
public final class TypedPreferences {
    private final Preferences node;

    public TypedPreferences(Preferences node) {
        this.node = Objects.requireNonNull(node, "node");
    }

    /**
     * Returns the default when the key is absent, decoding returns null, or
     * decoding/validation throws a {@link RuntimeException} or rejects the value.
     * This fallback policy intentionally does not expose malformed stored data.
     */
    public <T> T get(PreferenceKey<T> key) {
        Objects.requireNonNull(key, "key");
        String stored = node.get(key.name(), null);
        if (stored == null) return key.defaultValue();
        try {
            T decoded = key.codec().decode(stored);
            return decoded != null && key.validator().test(decoded) ? decoded : key.defaultValue();
        } catch (RuntimeException malformed) {
            return key.defaultValue();
        }
    }

    public <T> void put(PreferenceKey<T> key, T value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        if (!key.validator().test(value)) throw new IllegalArgumentException("Invalid value for preference '" + key.name() + "'");
        node.put(key.name(), Objects.requireNonNull(key.codec().encode(value), "codec returned null"));
    }

    public void remove(PreferenceKey<?> key) {
        node.remove(Objects.requireNonNull(key, "key").name());
    }

    /** Flushes pending changes; callers control when the potentially blocking operation occurs. */
    public void flush() throws BackingStoreException {
        node.flush();
    }
}
