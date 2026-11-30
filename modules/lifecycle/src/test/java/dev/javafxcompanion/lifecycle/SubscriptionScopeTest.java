package dev.javafxcompanion.lifecycle;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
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

    @Test void attemptsRemainingResourcesAfterAnErrorThenRethrowsIt() {
        var scope = new SubscriptionScope();
        var closed = new ArrayList<String>();
        AssertionError fatal = new AssertionError("cleanup error");
        scope.own(() -> closed.add("remaining"));
        scope.own(() -> { throw fatal; });

        assertSame(fatal, assertThrows(AssertionError.class, scope::close));
        assertEquals(List.of("remaining"), closed);
    }

    @Test void concurrentCloseCallsCloseEachResourceOnce() throws Exception {
        var scope = new SubscriptionScope();
        var closed = new AtomicInteger();
        for (int i = 0; i < 100; i++) scope.own(closed::incrementAndGet);
        var start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(8);
        try {
            var calls = new ArrayList<java.util.concurrent.Future<?>>();
            for (int i = 0; i < 8; i++) calls.add(executor.submit(() -> {
                start.await();
                scope.close();
                return null;
            }));
            start.countDown();
            for (var call : calls) call.get(5, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }
        assertEquals(100, closed.get());
    }

    @Test void concurrentRegistrationRacingWithCloseClosesEveryResourceOnce() throws Exception {
        var scope = new SubscriptionScope();
        var closed = new AtomicInteger();
        var start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(5);
        try {
            var calls = new ArrayList<java.util.concurrent.Future<?>>();
            for (int worker = 0; worker < 4; worker++) {
                calls.add(executor.submit(() -> {
                    start.await();
                    for (int i = 0; i < 100; i++) scope.own(closed::incrementAndGet);
                    return null;
                }));
            }
            calls.add(executor.submit(() -> {
                start.await();
                scope.close();
                return null;
            }));
            start.countDown();
            for (var call : calls) call.get(5, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }
        scope.close();
        assertEquals(400, closed.get());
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
