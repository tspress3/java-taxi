package taxi.report;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import taxi.domain.Trip;
import taxi.domain.TripStatus;
import taxi.view.ConsoleView;
import taxi.view.ReportRow;

/** Общий алгоритм отчёта: сгруппировать завершённые поездки по ключу и посчитать. */
public abstract class AbstractReport implements Report {
    private final ConsoleView view;

    protected AbstractReport(ConsoleView view) { this.view = view; }

    protected abstract String title();

    /** По какому полю группируем; null — поездку пропустить. */
    protected abstract String keyOf(Trip trip);

    protected boolean counts(Trip trip) { return trip.getStatus() == TripStatus.FINISHED; }

    @Override
    public final void print(List<Trip> trips) {
        Map<String, double[]> groups = new TreeMap<>();     // [0] = количество, [1] = сумма
        for (Trip t : trips) {
            String key = counts(t) ? keyOf(t) : null;
            if (key == null) continue;
            double[] g = groups.computeIfAbsent(key, k -> new double[2]);
            g[0]++;
            g[1] += t.getEstimatedCost();
        }
        List<ReportRow> rows = new ArrayList<>();
        groups.forEach((k, g) -> rows.add(new ReportRow(k, (int) g[0], g[1])));
        view.printReport(title(), rows);
    }
}
