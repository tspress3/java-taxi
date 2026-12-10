package taxi;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import taxi.domain.*;
import taxi.repository.*;
import taxi.service.TripService;
import taxi.storage.*;

/** Простая проверка без внешних библиотек: java -cp out taxi.SmokeTest */
public class SmokeTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        domainRules();
        csvRoundTrip();
        System.out.println("OK: проверок пройдено " + checks);
    }

    private static void check(boolean cond, String what) {
        if (!cond) throw new AssertionError("FAIL: " + what);
        checks++;
    }

    private static void domainRules() {
        Customer c = new Customer(1, "Мария", "+7 999 000-11-22");
        Driver eco = new Driver(1, "Иван", "12345", "AB1", CarType.ECONOMY, DriverStatus.FREE);
        Trip t = new Trip(1, c, "A", "B", LocalDateTime.now(), CarType.COMFORT, 10, 350);
        check(!t.assignDriver(eco), "неподходящий тип авто нельзя назначить");
        check(!t.start(), "нельзя начать без водителя");
        Trip t2 = new Trip(2, c, "A", "B", LocalDateTime.now(), CarType.ECONOMY, 10, 250);
        check(t2.assignDriver(eco) && t2.getStatus() == TripStatus.ASSIGNED, "назначение");
        check(t2.start() && t2.finish(), "start -> finish");
        check(!t2.cancel(), "завершённую нельзя отменить");
        try { new Customer(2, "X", "abc"); check(false, "плохой телефон"); }
        catch (IllegalArgumentException expected) { check(true, "телефон отклонён"); }
    }

    private static void csvRoundTrip() throws Exception {
        Path dir = Files.createTempDirectory("taxi-test");
        CustomerRepository cr = new CustomerRepository(new CsvCustomerStorage(dir.resolve("c.csv")));
        DriverRepository dr = new DriverRepository(new CsvDriverStorage(dir.resolve("d.csv")));
        TripRepository tr = new TripRepository(new CsvTripStorage(dir.resolve("t.csv"),
                id -> cr.findById(id).orElse(null), id -> dr.findById(id).orElse(null)));
        dr.add(new Driver(dr.nextId(), "Иван", "12345", "AB1", CarType.ECONOMY, DriverStatus.FREE));
        TariffCatalog tariffs = new TariffCatalog();
        tariffs.add(new Tariff(CarType.ECONOMY, 25));
        TripService s = new TripService(tr, dr, cr, tariffs);

        Customer c = s.findOrCreateCustomer("Мария", "+7 999 000-11-22");
        Trip t = s.createTrip(c, "Вокзал", "Аэропорт", LocalDateTime.now().plusHours(1), CarType.ECONOMY, 12);
        check(t.getEstimatedCost() == 300.0, "стоимость = км * тариф");
        check(s.assignDriver(t.getId(), 1), "сервис назначил водителя");
        check(!dr.findById(1).get().isFree(), "водитель занят");
        check(s.startTrip(t.getId()) && s.finishTrip(t.getId()), "поездка завершена");
        check(dr.findById(1).get().isFree(), "водитель снова FREE");

        // «перезапуск»: новые репозитории читают те же файлы
        CustomerRepository cr2 = new CustomerRepository(new CsvCustomerStorage(dir.resolve("c.csv")));
        DriverRepository dr2 = new DriverRepository(new CsvDriverStorage(dir.resolve("d.csv")));
        TripRepository tr2 = new TripRepository(new CsvTripStorage(dir.resolve("t.csv"),
                id -> cr2.findById(id).orElse(null), id -> dr2.findById(id).orElse(null)));
        check(tr2.findAll().size() == 1, "заявка загрузилась из CSV");
        check(tr2.findAll().get(0).getStatus() == TripStatus.FINISHED, "статус сохранился");
        check(tr2.nextId() == 2, "id продолжается после загрузки");
    }
}
