package dev.javafxcompanion.lifecycle;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/** Owns cleanup actions and releases them once, in reverse registration order. */
public final class SubscriptionScope implements AutoCloseable {
    private final Deque<AutoCloseable> resources = new ArrayDeque<>();
    private boolean closed;

    /**
     * Register a resource with this scope. If already closed, the resource is
     * closed immediately. Returns the same resource for convenient assignment.
     */
    public <T extends AutoCloseable> T own(T resource) {
        Objects.requireNonNull(resource, "resource");
        synchronized (this) {
            if (!closed) {
                resources.push(resource);
                return resource;
            }
        }
        closeLate(resource);
        return resource;
    }

    /** Whether close has begun; safe to call from any thread. */
    public synchronized boolean isClosed() {
        return closed;
    }

    /**
     * Atomically marks this scope closed, then closes owned resources outside
     * the lock. Concurrent/reentrant calls after closure begins are no-ops.
     * Every resource is attempted; failures are suppressed on one exception.
     */
    @Override
    public void close() {
        Deque<AutoCloseable> pending;
        synchronized (this) {
            if (closed) return;
            closed = true;
            pending = new ArrayDeque<>(resources);
            resources.clear();
        }
        RuntimeException failure = null;
        while (!pending.isEmpty()) {
            try {
                pending.pop().close();
            } catch (Exception e) {
                if (failure == null) failure = new RuntimeException("One or more owned resources failed to close");
                failure.addSuppressed(e);
            }
        }
        if (failure != null) throw failure;
    }

    private static void closeLate(AutoCloseable resource) {
        try {
            resource.close();
        } catch (Exception e) {
            throw new RuntimeException("Resource registered after scope closure failed to close", e);
        }
    }
}
