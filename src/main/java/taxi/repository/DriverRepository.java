package taxi.repository;

import taxi.domain.Driver;
import taxi.storage.DriverStorage;

public class DriverRepository extends AbstractRepository<Driver> {
    public DriverRepository(DriverStorage storage) { super(storage); }
}
