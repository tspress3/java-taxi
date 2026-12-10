package taxi.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import taxi.domain.Identifiable;
import taxi.storage.Storage;

/** Кэш в памяти + выдача id. Хранилище — композиция (поле), а не наследование. */
public abstract class AbstractRepository<T extends Identifiable> {
    private final Storage<T> storage;
    private final List<T> items;
    private int nextId;                       // поле экземпляра, не static

    protected AbstractRepository(Storage<T> storage) {
        this.storage = storage;
        this.items = new ArrayList<>(storage.load());
        this.nextId = items.stream().mapToInt(Identifiable::getId).max().orElse(0) + 1;
    }

    public int nextId() { return nextId++; }

    public void add(T item) { items.add(item); }

    public Optional<T> findById(int id) {
        return items.stream().filter(i -> i.getId() == id).findFirst();
    }

    public List<T> findAll() { return Collections.unmodifiableList(items); }

    public void delete(int id) { items.removeIf(i -> i.getId() == id); }

    public void save() { storage.saveAll(items); }
}
