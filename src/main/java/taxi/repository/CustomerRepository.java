package taxi.repository;

import java.util.Optional;
import taxi.domain.Customer;
import taxi.storage.CustomerStorage;

public class CustomerRepository extends AbstractRepository<Customer> {
    public CustomerRepository(CustomerStorage storage) { super(storage); }

    public Optional<Customer> findByPhone(String phone) {
        return findAll().stream().filter(c -> c.getPhone().equals(phone.trim())).findFirst();
    }
}
