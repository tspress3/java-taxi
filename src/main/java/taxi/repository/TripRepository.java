package taxi.repository;

import taxi.domain.Trip;
import taxi.storage.TripStorage;

public class TripRepository extends AbstractRepository<Trip> {
    public TripRepository(TripStorage storage) { super(storage); }
}
