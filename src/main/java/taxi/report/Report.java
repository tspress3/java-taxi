package taxi.report;

import java.util.List;
import taxi.domain.Trip;

public interface Report {
    void print(List<Trip> trips);
}
