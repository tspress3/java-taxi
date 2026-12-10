package taxi.storage;

import java.nio.file.Path;
import taxi.domain.Customer;

public class CsvCustomerStorage extends AbstractFileStorage<Customer> implements CustomerStorage {
    public CsvCustomerStorage(Path path) { super(path); }

    @Override protected String header() { return "id;name;phone"; }

    @Override protected Customer parseLine(String line) {
        String[] p = line.split(SEP, -1);
        return new Customer(Integer.parseInt(p[0]), p[1], p[2]);
    }

    @Override protected String formatItem(Customer c) {
        return c.getId() + SEP + clean(c.getName()) + SEP + clean(c.getPhone());
    }
}
