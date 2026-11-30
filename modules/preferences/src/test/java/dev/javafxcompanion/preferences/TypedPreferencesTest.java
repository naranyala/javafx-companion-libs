package dev.javafxcompanion.preferences;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TypedPreferencesTest {
    private Preferences node;
    private TypedPreferences store;

    @BeforeEach void setUp() {
        node = Preferences.userRoot().node("javafx-companion-test-" + UUID.randomUUID());
        store = new TypedPreferences(node);
    }

    @AfterEach void tearDown() throws BackingStoreException {
        try {
            node.removeNode();
        } finally {
            Preferences.userRoot().flush();
        }
    }

    @Test void missingValueReturnsDefault() {
        var key = PreferenceKey.integerKey("count", 3, value -> value >= 0);
        assertEquals(3, store.get(key));
    }

    @Test void roundTripsValuesAndFlushes() throws BackingStoreException {
        var key = PreferenceKey.integerKey("count", 3, value -> value >= 0);
        store.put(key, Integer.MAX_VALUE);
        store.flush();
        assertEquals(Integer.MAX_VALUE, store.get(key));
    }

    @Test void malformedAndRejectedStoredValuesReturnDefault() {
        var key = PreferenceKey.integerKey("count", 3, value -> value >= 0);
        node.put("count", "not-an-int");
        assertEquals(3, store.get(key));
        node.put("count", "-1");
        assertEquals(3, store.get(key));
    }

    @Test void invalidWritesAreRejectedAndRemovalRestoresDefault() {
        var key = PreferenceKey.integerKey("count", 3, value -> value >= 0);
        assertThrows(IllegalArgumentException.class, () -> store.put(key, -1));
        store.put(key, 4);
        store.remove(key);
        assertEquals(3, store.get(key));
    }

    @Test void stringsRoundTrip() {
        var key = PreferenceKey.stringKey("theme", "system");
        store.put(key, "dark");
        assertEquals("dark", store.get(key));
    }

    @Test void booleanLongAndEnumCodecsRoundTrip() {
        var enabled = PreferenceKey.booleanKey("enabled", false);
        var total = PreferenceKey.longKey("total", 0L, value -> value >= 0);
        var mode = PreferenceKey.enumKey("mode", Mode.SYSTEM, Mode.class, value -> true);

        store.put(enabled, true);
        store.put(total, Long.MAX_VALUE);
        store.put(mode, Mode.DARK);

        assertTrue(store.get(enabled));
        assertEquals(Long.MAX_VALUE, store.get(total));
        assertEquals(Mode.DARK, store.get(mode));
    }

    @Test void invalidBooleanAndUnknownEnumUseDefaults() {
        var enabled = PreferenceKey.booleanKey("enabled", false);
        var mode = PreferenceKey.enumKey("mode", Mode.SYSTEM, Mode.class, value -> true);
        node.put("enabled", "yes");
        node.put("mode", "FUTURE_MODE");

        assertFalse(store.get(enabled));
        assertEquals(Mode.SYSTEM, store.get(mode));
    }

    @Test void nullCodecResultFallsBackAndNullArgumentsAreRejected() {
        var key = new PreferenceKey<>("nullable-codec", "fallback",
                new PreferenceKey.Codec<String>() {
                    public String encode(String value) { return value; }
                    public String decode(String stored) { return null; }
                }, value -> true);
        node.put("nullable-codec", "stored");

        assertEquals("fallback", store.get(key));
        assertThrows(NullPointerException.class, () -> store.get(null));
        assertThrows(NullPointerException.class, () -> store.put(key, null));
        assertThrows(NullPointerException.class, () -> store.remove(null));
    }

    @Test void codecFailureFallsBackToDefaultAndInvalidDefaultsAreRejected() {
        var key = new PreferenceKey<>("broken-codec", "fallback",
                new PreferenceKey.Codec<String>() {
                    public String encode(String value) { return value; }
                    public String decode(String stored) { throw new IllegalStateException("bad data"); }
                }, value -> true);
        node.put("broken-codec", "stored");
        assertEquals("fallback", store.get(key));
        assertThrows(IllegalArgumentException.class, () ->
                new PreferenceKey<>("invalid-default", -1, new PreferenceKey.Codec<Integer>() {
                    public String encode(Integer value) { return value.toString(); }
                    public Integer decode(String stored) { return Integer.valueOf(stored); }
                }, value -> value >= 0));
    }

    @Test void throwingValidatorFallsBackOnReadAndFailsWrite() {
        var key = new PreferenceKey<>("checked", "fallback",
                PreferenceKey.stringKey("unused", "").codec(), value -> {
                    if ("explode".equals(value)) throw new IllegalStateException("validator failure");
                    return true;
                });
        node.put("checked", "explode");

        assertEquals("fallback", store.get(key));
        assertThrows(IllegalStateException.class, () -> store.put(key, "explode"));
    }

    private enum Mode { SYSTEM, LIGHT, DARK }
}
