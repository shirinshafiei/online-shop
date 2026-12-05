package org.example.service.port;

import java.util.List;
import java.util.Optional;

/**
 * Storage abstraction owned by the service layer (Dependency-Inversion Principle).
 *
 * <p>Contract that every implementation must keep (Liskov Substitution Principle):
 * <ul>
 *   <li>{@link #nextId()} never returns the same id twice;</li>
 *   <li>{@link #save(Object)} inserts a new entity or replaces the stored one with the same id;</li>
 *   <li>{@link #findById(Long)} returns an empty Optional (never null, never an exception) for an unknown id;</li>
 *   <li>{@link #findAll()} returns the entities in insertion order and a list the caller may change freely.</li>
 * </ul>
 */
public interface Repository<T> {

    Long nextId();

    void save(T entity);

    Optional<T> findById(Long id);

    List<T> findAll();
}
