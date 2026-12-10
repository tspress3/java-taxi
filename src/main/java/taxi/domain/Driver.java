package taxi.domain;

public class Driver extends Person {
    private String licenseNumber;
    private final CarType carType;
    private DriverStatus status;

    public Driver(int id, String name, String phone, String licenseNumber,
                  CarType carType, DriverStatus status) {
        super(id, name, phone);
        this.licenseNumber = requireText(licenseNumber, "Номер ВУ");
        this.carType = carType;
        this.status = status;
    }

    public String getLicenseNumber() { return licenseNumber; }
    public CarType getCarType() { return carType; }
    public DriverStatus getStatus() { return status; }

    public boolean isFree() { return status == DriverStatus.FREE; }

    /** Занять водителя заказом. false, если он не свободен. */
    public boolean takeOrder() {
        if (!isFree()) return false;
        status = DriverStatus.ON_ORDER;
        return true;
    }

    /** Освободить водителя после завершения/отмены заказа. */
    public void release() {
        if (status == DriverStatus.ON_ORDER) status = DriverStatus.FREE;
    }
}
