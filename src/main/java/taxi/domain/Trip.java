package taxi.domain;

import java.time.LocalDateTime;

/** Заявка на поездку. Все правила смены статусов — здесь, методы возвращают boolean. */
public class Trip implements Identifiable {
    private final int id;
    private final Customer customer;
    private final String fromAddress;
    private final String toAddress;
    private final LocalDateTime desiredTime;
    private final LocalDateTime createdAt;
    private final CarType carType;
    private final double distanceKm;
    private final double estimatedCost;
    private TripStatus status;
    private Driver driver;

    /** Новая заявка: статус NEW, дата создания — сейчас. */
    public Trip(int id, Customer customer, String fromAddress, String toAddress,
                LocalDateTime desiredTime, CarType carType, double distanceKm, double estimatedCost) {
        this(id, customer, fromAddress, toAddress, desiredTime, LocalDateTime.now().withNano(0),
                carType, distanceKm, estimatedCost, TripStatus.NEW, null);
    }

    /** Восстановление заявки из файла. */
    public Trip(int id, Customer customer, String fromAddress, String toAddress,
                LocalDateTime desiredTime, LocalDateTime createdAt, CarType carType,
                double distanceKm, double estimatedCost, TripStatus status, Driver driver) {
        if (fromAddress == null || fromAddress.isBlank() || toAddress == null || toAddress.isBlank()) {
            throw new IllegalArgumentException("Адреса не могут быть пустыми");
        }
        this.id = id;
        this.customer = customer;
        this.fromAddress = fromAddress.trim();
        this.toAddress = toAddress.trim();
        this.desiredTime = desiredTime;
        this.createdAt = createdAt;
        this.carType = carType;
        this.distanceKm = distanceKm;
        this.estimatedCost = estimatedCost;
        this.status = status;
        this.driver = driver;
    }

    @Override public int getId() { return id; }
    public Customer getCustomer() { return customer; }
    public String getFromAddress() { return fromAddress; }
    public String getToAddress() { return toAddress; }
    public LocalDateTime getDesiredTime() { return desiredTime; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public CarType getCarType() { return carType; }
    public double getDistanceKm() { return distanceKm; }
    public double getEstimatedCost() { return estimatedCost; }
    public TripStatus getStatus() { return status; }
    public Driver getDriver() { return driver; }

    /** NEW -> ASSIGNED, только для свободного водителя с подходящим типом авто. */
    public boolean assignDriver(Driver d) {
        if (status != TripStatus.NEW || d == null) return false;
        if (!d.isFree() || d.getCarType() != carType) return false;
        this.driver = d;
        this.status = TripStatus.ASSIGNED;
        return true;
    }

    /** ASSIGNED -> IN_PROGRESS. */
    public boolean start() {
        if (status != TripStatus.ASSIGNED) return false;
        status = TripStatus.IN_PROGRESS;
        return true;
    }

    /** IN_PROGRESS -> FINISHED. */
    public boolean finish() {
        if (status != TripStatus.IN_PROGRESS) return false;
        status = TripStatus.FINISHED;
        return true;
    }

    /** NEW или ASSIGNED -> CANCELED. */
    public boolean cancel() {
        if (status != TripStatus.NEW && status != TripStatus.ASSIGNED) return false;
        status = TripStatus.CANCELED;
        return true;
    }
}
