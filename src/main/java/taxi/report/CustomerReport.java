package taxi.report;

import taxi.domain.Trip;
import taxi.view.ConsoleView;

public class CustomerReport extends AbstractReport {
    public CustomerReport(ConsoleView view) { super(view); }

    @Override protected String title() { return "Поездки по клиентам"; }

    @Override protected String keyOf(Trip t) { return t.getCustomer().getName(); }
}
