package taxi.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import taxi.domain.CarType;
import taxi.domain.Customer;
import taxi.domain.Driver;
import taxi.domain.TariffCatalog;
import taxi.domain.Trip;
import taxi.repository.CustomerRepository;
import taxi.repository.DriverRepository;
import taxi.repository.TripRepository;

/**
 * Сценарии использования. Правила статусов НЕ дублируются: сервис вызывает методы Trip
 * и следит только за согласованностью заявки и водителя.
 */
public class TripService {
    private final TripRepository trips;
    private final DriverRepository drivers;
    private final CustomerRepository customers;
    private final TariffCatalog tariffs;

    public TripService(TripRepository trips, DriverRepository drivers,
                       CustomerRepository customers, TariffCatalog tariffs) {
        this.trips = trips;
        this.drivers = drivers;
        this.customers = customers;
        this.tariffs = tariffs;
    }

    public Customer findOrCreateCustomer(String name, String phone) {
        Optional<Customer> existing = customers.findByPhone(phone);
        if (existing.isPresent()) return existing.get();
        Customer c = new Customer(customers.nextId(), name, phone);   // валидация внутри
        customers.add(c);
        customers.save();
        return c;
    }

    public Trip createTrip(Customer c, String from, String to,
                           LocalDateTime when, CarType type, double km) {
        if (km <= 0) throw new IllegalArgumentException("Расстояние должно быть > 0");
        double cost = tariffs.get(type).costFor(km);
        Trip trip = new Trip(trips.nextId(), c, from, to, when, type, km, cost);
        trips.add(trip);
        trips.save();
        return trip;
    }

    public boolean assignDriver(int tripId, int driverId) {
        Optional<Trip> t = trips.findById(tripId);
        Optional<Driver> d = drivers.findById(driverId);
        if (t.isEmpty() || d.isEmpty()) return false;
        if (!t.get().assignDriver(d.get())) return false;
        d.get().takeOrder();                       // согласованность: водитель занят
        saveAll();
        return true;
    }

    public boolean startTrip(int tripId) {
        return trips.findById(tripId).map(t -> persistIf(t.start())).orElse(false);
    }

    public boolean finishTrip(int tripId) {
        Optional<Trip> t = trips.findById(tripId);
        if (t.isEmpty() || !t.get().finish()) return false;
        t.get().getDriver().release();             // водитель снова FREE
        saveAll();
        return true;
    }

    public boolean cancelTrip(int tripId) {
        Optional<Trip> t = trips.findById(tripId);
        if (t.isEmpty() || !t.get().cancel()) return false;
        if (t.get().getDriver() != null) t.get().getDriver().release();
        saveAll();
        return true;
    }

    public List<Trip> findAll() { return trips.findAll(); }
    public List<Driver> findAllDrivers() { return drivers.findAll(); }

    private boolean persistIf(boolean changed) {
        if (changed) saveAll();
        return changed;
    }

    private void saveAll() {
        trips.save();
        drivers.save();
    }
}
