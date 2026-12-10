package taxi.view;

import java.util.List;
import java.util.Scanner;
import taxi.domain.Driver;
import taxi.domain.Trip;

/** Весь ввод-вывод в консоль. Никакой логики. */
public class ConsoleView {
    private final Scanner in = new Scanner(System.in);

    public void println(String s) { System.out.println(s); }

    public String ask(String prompt) {
        System.out.print(prompt + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }

    public void printMenu() {
        println("\n=== ТАКСИ: диспетчерская ===");
        println("1. Создать заявку");
        println("2. Назначить водителя");
        println("3. Начать поездку");
        println("4. Завершить поездку");
        println("5. Отменить заявку");
        println("6. Список заявок");
        println("7. Список водителей");
        println("8. Отчёт по клиентам");
        println("9. Отчёт по водителям");
        println("0. Выход");
    }

    public void printTrips(List<Trip> trips) {
        String row = "%-4s %-14s %-18s %-18s %-16s %-9s %-12s %9s%n";
        System.out.printf(row, "ID", "Клиент", "Откуда", "Куда", "Время", "Авто", "Статус", "Цена");
        for (Trip t : trips) {
            System.out.printf(row, t.getId(), cut(t.getCustomer().getName(), 14),
                    cut(t.getFromAddress(), 18), cut(t.getToAddress(), 18),
                    t.getDesiredTime().toString().replace('T', ' '), t.getCarType(),
                    t.getStatus(), String.format("%.2f", t.getEstimatedCost()));
        }
        if (trips.isEmpty()) println("(заявок пока нет)");
    }

    public void printDrivers(List<Driver> drivers) {
        for (Driver d : drivers) {
            System.out.printf("%-3d %-16s %-10s %s%n", d.getId(), d.getName(), d.getCarType(), d.getStatus());
        }
    }

    public void printReport(String title, List<ReportRow> rows) {
        println("\n--- " + title + " ---");
        for (ReportRow r : rows) {
            System.out.printf("%-20s поездок: %-3d сумма: %.2f%n", r.name(), r.count(), r.sum());
        }
        if (rows.isEmpty()) println("(нет завершённых поездок)");
    }

    private String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
