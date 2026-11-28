package dev.javafxcompanion.lifecycle;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SubscriptionScopeTest {
    @Test void closesInReverseOrderAndOnlyOnce() {
        var scope = new SubscriptionScope();
        var closed = new ArrayList<Integer>();
        scope.own(() -> closed.add(1));
        scope.own(() -> closed.add(2));
        scope.close(); scope.close();
        assertEquals(List.of(2, 1), closed);
        assertTrue(scope.isClosed());
    }

    @Test void closesResourcesRegisteredAfterCloseImmediately() {
        var scope = new SubscriptionScope();
        scope.close();
        var closed = new ArrayList<String>();
        AutoCloseable resource = () -> closed.add("closed");
        assertSame(resource, scope.own(resource));
        assertEquals(List.of("closed"), closed);
    }

    @Test void rejectsNullResource() {
        var scope = new SubscriptionScope();
        assertThrows(NullPointerException.class, () -> scope.own(null));
    }

    @Test void lateCloseFailureRetainsCause() {
        var scope = new SubscriptionScope();
        scope.close();
        Exception cause = new Exception("late failure");
        RuntimeException failure = assertThrows(RuntimeException.class,
                () -> scope.own(() -> { throw cause; }));
        assertSame(cause, failure.getCause());
    }

    @Test void attemptsAllResourcesAndAggregatesFailures() {
        var scope = new SubscriptionScope();
        var closed = new ArrayList<Integer>();
        Exception first = new Exception("first"), second = new Exception("second");
        scope.own(() -> closed.add(1));
        scope.own(() -> { throw first; });
        scope.own(() -> { throw second; });
        var failure = assertThrows(RuntimeException.class, scope::close);
        assertEquals(List.of(1), closed);
        assertArrayEquals(new Throwable[]{second, first}, failure.getSuppressed());
    }

    @Test void cleanupCanRegisterMoreResourcesWithoutDeadlocking() {
        var scope = new SubscriptionScope();
        var closed = new ArrayList<String>();
        scope.own(() -> { closed.add("outer"); scope.own(() -> closed.add("late")); });
        scope.own(() -> closed.add("first"));
        scope.close();
        assertEquals(List.of("first", "outer", "late"), closed);
    }
}
