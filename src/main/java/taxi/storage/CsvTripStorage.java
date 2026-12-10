package taxi.storage;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.function.IntFunction;
import taxi.domain.CarType;
import taxi.domain.Customer;
import taxi.domain.Driver;
import taxi.domain.Trip;
import taxi.domain.TripStatus;

/** В файле заявка хранит только id клиента и водителя; объекты ищем через переданные функции. */
public class CsvTripStorage extends AbstractFileStorage<Trip> implements TripStorage {
    private final IntFunction<Customer> customerLookup;
    private final IntFunction<Driver> driverLookup;

    public CsvTripStorage(Path path, IntFunction<Customer> customerLookup, IntFunction<Driver> driverLookup) {
        super(path);
        this.customerLookup = customerLookup;
        this.driverLookup = driverLookup;
    }

    @Override protected String header() {
        return "id;customerId;from;to;desiredTime;createdAt;carType;km;cost;status;driverId";
    }

    @Override protected Trip parseLine(String line) {
        String[] p = line.split(SEP, -1);
        Customer customer = customerLookup.apply(Integer.parseInt(p[1]));
        if (customer == null) throw new IllegalArgumentException("неизвестный клиент " + p[1]);
        int driverId = Integer.parseInt(p[10]);
        Driver driver = driverId < 0 ? null : driverLookup.apply(driverId);
        return new Trip(Integer.parseInt(p[0]), customer, p[2], p[3],
                LocalDateTime.parse(p[4]), LocalDateTime.parse(p[5]), CarType.valueOf(p[6]),
                Double.parseDouble(p[7]), Double.parseDouble(p[8]), TripStatus.valueOf(p[9]), driver);
    }

    @Override protected String formatItem(Trip t) {
        return t.getId() + SEP + t.getCustomer().getId() + SEP + clean(t.getFromAddress()) + SEP
                + clean(t.getToAddress()) + SEP + t.getDesiredTime() + SEP + t.getCreatedAt() + SEP
                + t.getCarType() + SEP + t.getDistanceKm() + SEP + t.getEstimatedCost() + SEP
                + t.getStatus() + SEP + (t.getDriver() == null ? -1 : t.getDriver().getId());
    }
}
