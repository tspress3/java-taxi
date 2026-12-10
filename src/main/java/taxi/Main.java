package taxi;

import java.nio.file.Path;
import taxi.domain.CarType;
import taxi.domain.Driver;
import taxi.domain.DriverStatus;
import taxi.domain.Tariff;
import taxi.domain.TariffCatalog;
import taxi.repository.CustomerRepository;
import taxi.repository.DriverRepository;
import taxi.repository.TripRepository;
import taxi.service.TripService;
import taxi.storage.CsvCustomerStorage;
import taxi.storage.CsvDriverStorage;
import taxi.storage.CsvTripStorage;
import taxi.storage.StorageException;
import taxi.view.ConsoleView;

/** Точка входа: только собирает объекты друг с другом. */
public class Main {
    public static void main(String[] args) {
        ConsoleView view = new ConsoleView();
        try {
            Path dir = Path.of("data");
            CustomerRepository customers = new CustomerRepository(new CsvCustomerStorage(dir.resolve("customers.csv")));
            DriverRepository drivers = new DriverRepository(new CsvDriverStorage(dir.resolve("drivers.csv")));
            TripRepository trips = new TripRepository(new CsvTripStorage(dir.resolve("trips.csv"),
                    id -> customers.findById(id).orElse(null),
                    id -> drivers.findById(id).orElse(null)));

            if (drivers.findAll().isEmpty()) seedDrivers(drivers);

            TariffCatalog tariffs = new TariffCatalog();
            tariffs.add(new Tariff(CarType.ECONOMY, 25));
            tariffs.add(new Tariff(CarType.COMFORT, 35));
            tariffs.add(new Tariff(CarType.BUSINESS, 60));

            new App(new TripService(trips, drivers, customers, tariffs), view).run();
        } catch (StorageException e) {
            view.println("Проблема с файлами данных: " + e.getMessage());
        }
    }

    private static void seedDrivers(DriverRepository drivers) {
        drivers.add(new Driver(drivers.nextId(), "Иван Петров", "+7 900 111-22-33", "77AA123456", CarType.ECONOMY, DriverStatus.FREE));
        drivers.add(new Driver(drivers.nextId(), "Анна Смирнова", "+7 900 222-33-44", "77BB234567", CarType.COMFORT, DriverStatus.FREE));
        drivers.add(new Driver(drivers.nextId(), "Олег Козлов", "+7 900 333-44-55", "77CC345678", CarType.BUSINESS, DriverStatus.FREE));
        drivers.save();
    }
}
