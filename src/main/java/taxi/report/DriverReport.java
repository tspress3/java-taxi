package taxi.report;

import taxi.domain.Trip;
import taxi.view.ConsoleView;

public class DriverReport extends AbstractReport {
    public DriverReport(ConsoleView view) { super(view); }

    @Override protected String title() { return "Поездки по водителям"; }

    @Override protected String keyOf(Trip t) {
        return t.getDriver() == null ? null : t.getDriver().getName();
    }
}
