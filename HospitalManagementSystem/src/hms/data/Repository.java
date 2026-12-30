package hms.data;

import hms.exception.HospitalException;
import hms.model.Identifiable;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Generic in-memory repository. Works for any type that has an ID.
 *
 * @param <T> the stored type
 */
public class Repository<T extends Identifiable> implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LinkedHashMap<String, T> items = new LinkedHashMap<>();

    public void add(T item) throws HospitalException {
        if (items.containsKey(item.getId())) {
            throw new HospitalException("Duplicate ID: " + item.getId());
        }
        items.put(item.getId(), item);
    }

    public void remove(String id) throws HospitalException {
        if (items.remove(id) == null) {
            throw new HospitalException("Record not found: " + id);
        }
    }

    public Optional<T> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }

    public T get(String id) throws HospitalException {
        return findById(id).orElseThrow(() -> new HospitalException("Record not found: " + id));
    }

    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    public List<T> search(Predicate<? super T> condition) {
        return items.values().stream().filter(condition).toList();
    }

    public int count() {
        return items.size();
    }

    /** Generates the next ID such as P001, P002 ... based on the highest existing one. */
    public String nextId(String prefix) {
        int max = items.keySet().stream()
                .filter(id -> id.startsWith(prefix))
                .mapToInt(id -> {
                    try {
                        return Integer.parseInt(id.substring(prefix.length()));
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max()
                .orElse(0);
        return prefix + String.format("%03d", max + 1);
    }
}
