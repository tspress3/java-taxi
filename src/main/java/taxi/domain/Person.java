package taxi.domain;

import java.util.regex.Pattern;

/**
 * Общий предок Customer и Driver (цепочка наследования).
 * Здесь живёт то, что у людей общее: id, имя, телефон и проверка телефона.
 */
public abstract class Person implements Identifiable {
    private static final Pattern PHONE = Pattern.compile("[0-9 +\\-()]{5,20}");

    private final int id;
    private String name;
    private String phone;

    protected Person(int id, String name, String phone) {
        this.id = id;
        this.name = requireText(name, "Имя");
        this.phone = checkPhone(phone);
    }

    @Override public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    public void setName(String name) { this.name = requireText(name, "Имя"); }
    public void setPhone(String phone) { this.phone = checkPhone(phone); }

    private String checkPhone(String value) {
        if (value == null || !PHONE.matcher(value.trim()).matches()) {
            throw new IllegalArgumentException(
                    "Телефон: только цифры, пробелы, + - ( ), длина 5-20");
        }
        return value.trim();
    }

    protected String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " не может быть пустым");
        }
        return value.trim();
    }
}
