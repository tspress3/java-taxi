package taxi.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Шаблонный метод: как читать/писать файл — здесь,
 * как выглядит одна строка — в наследниках.
 */
public abstract class AbstractFileStorage<T> {
    protected static final String SEP = ";";

    protected final Path filePath;

    protected AbstractFileStorage(Path filePath) { this.filePath = filePath; }

    protected abstract T parseLine(String line);
    protected abstract String formatItem(T item);
    protected abstract String header();

    public final List<T> load() {
        List<T> result = new ArrayList<>();
        if (!Files.exists(filePath)) return result;
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {          // 0-я строка — заголовок
                if (lines.get(i).isBlank()) continue;
                try {
                    result.add(parseLine(lines.get(i)));
                } catch (RuntimeException e) {
                    throw new StorageException(
                            filePath.getFileName() + ", строка " + (i + 1) + ": " + e.getMessage(), e);
                }
            }
        } catch (IOException e) {
            throw new StorageException("Не удалось прочитать " + filePath, e);
        }
        return result;
    }

    public final void saveAll(List<T> items) {
        List<String> lines = new ArrayList<>();
        lines.add(header());
        for (T item : items) lines.add(formatItem(item));
        try {
            if (filePath.getParent() != null) Files.createDirectories(filePath.getParent());
            Files.write(filePath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new StorageException("Не удалось записать " + filePath, e);
        }
    }

    /** В CSV нет экранирования — просто не даём ';' попасть в значение. */
    protected String clean(String s) { return s.replace(SEP, ","); }
}
