package org.example.service.adapter;

import org.example.service.port.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

/** Keeps entities in a map in memory. All concrete in-memory repositories extend this class. */
public class InMemoryRepository<T> implements Repository<T> {

    private final Map<Long, T> items = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong();
    private final Function<T, Long> idOf;

    protected InMemoryRepository(Function<T, Long> idOf) {
        this.idOf = idOf;
    }

    @Override
    public Long nextId() {
        return sequence.incrementAndGet();
    }

    @Override
    public void save(T entity) {
        items.put(idOf.apply(entity), entity);
    }

    @Override
    public Optional<T> findById(Long id) {
        return Optional.ofNullable(items.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }
}
