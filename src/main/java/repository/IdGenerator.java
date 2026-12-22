package repository;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Generates unique, increasing IDs starting from 1. It is thread-safe.
 * One instance should be shared by all product repositories.
 */
public class IdGenerator {
    private final AtomicLong id = new AtomicLong();

    public Long generateId() {
        return id.incrementAndGet();
    }
}
