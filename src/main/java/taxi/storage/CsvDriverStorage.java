package taxi.storage;

import java.nio.file.Path;
import taxi.domain.CarType;
import taxi.domain.Driver;
import taxi.domain.DriverStatus;

public class CsvDriverStorage extends AbstractFileStorage<Driver> implements DriverStorage {
    public CsvDriverStorage(Path path) { super(path); }

    @Override protected String header() { return "id;name;phone;license;carType;status"; }

    @Override protected Driver parseLine(String line) {
        String[] p = line.split(SEP, -1);
        return new Driver(Integer.parseInt(p[0]), p[1], p[2], p[3],
                CarType.valueOf(p[4]), DriverStatus.valueOf(p[5]));
    }

    @Override protected String formatItem(Driver d) {
        return d.getId() + SEP + clean(d.getName()) + SEP + clean(d.getPhone()) + SEP
                + clean(d.getLicenseNumber()) + SEP + d.getCarType() + SEP + d.getStatus();
    }
}
