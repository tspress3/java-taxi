package taxi.storage;

import java.util.List;

public interface Storage<T> {
    List<T> load();
    void saveAll(List<T> items);
}
