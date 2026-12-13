package repository;

import java.util.concurrent.atomic.AtomicLong;

public class IdGenerator {
    private final AtomicLong id = new AtomicLong();

    public Long generateId() {
        return id.incrementAndGet();
    }
}
