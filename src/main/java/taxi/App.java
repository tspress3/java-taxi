package taxi;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import taxi.domain.CarType;
import taxi.domain.Customer;
import taxi.domain.Trip;
import taxi.report.CustomerReport;
import taxi.report.DriverReport;
import taxi.report.Report;
import taxi.service.TripService;
import taxi.view.ConsoleView;

/** Меню диспетчера: спросить -> вызвать сервис -> показать результат. */
public class App {
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final TripService service;
    private final ConsoleView view;
    private final Report customerReport;
    private final Report driverReport;

    public App(TripService service, ConsoleView view) {
        this.service = service;
        this.view = view;
        this.customerReport = new CustomerReport(view);
        this.driverReport = new DriverReport(view);
    }

    public void run() {
        boolean running = true;
        while (running) {
            view.printMenu();
            String choice = view.ask("Выбор");
            try {
                switch (choice) {
                    case "1" -> createTrip();
                    case "2" -> assign();
                    case "3" -> report(service.startTrip(id()), "Поездка начата");
                    case "4" -> report(service.finishTrip(id()), "Поездка завершена");
                    case "5" -> report(service.cancelTrip(id()), "Заявка отменена");
                    case "6" -> view.printTrips(service.findAll());
                    case "7" -> view.printDrivers(service.findAllDrivers());
                    case "8" -> customerReport.print(service.findAll());
                    case "9" -> driverReport.print(service.findAll());
                    case "0" -> running = false;
                    default -> view.println("Нет такого пункта");
                }
            } catch (RuntimeException e) {
                view.println("Ошибка: " + e.getMessage());
            }
        }
        view.println("До свидания!");
    }

    private void createTrip() {
        Customer c = service.findOrCreateCustomer(view.ask("Имя клиента"), view.ask("Телефон"));
        String from = view.ask("Адрес подачи");
        String to = view.ask("Адрес назначения");
        LocalDateTime when = LocalDateTime.parse(view.ask("Время (гггг-мм-дд чч:мм)"), WHEN);
        CarType type = CarType.valueOf(view.ask("Тип авто (ECONOMY/COMFORT/BUSINESS)").toUpperCase());
        double km = Double.parseDouble(view.ask("Расстояние, км").replace(',', '.'));
        Trip t = service.createTrip(c, from, to, when, type, km);
        view.println("Заявка №" + t.getId() + " создана, стоимость " + t.getEstimatedCost());
    }

    private void assign() {
        boolean ok = service.assignDriver(id(), Integer.parseInt(view.ask("ID водителя")));
        report(ok, "Водитель назначен");
    }

    private int id() { return Integer.parseInt(view.ask("ID заявки")); }

    private void report(boolean ok, String successText) {
        view.println(ok ? successText : "Действие запрещено правилами (статус, тип авто или водитель занят)");
    }
}
