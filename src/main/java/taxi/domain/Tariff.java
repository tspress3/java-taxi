package taxi.domain;

public class Tariff {
    private final CarType carType;
    private final double pricePerKm;

    public Tariff(CarType carType, double pricePerKm) {
        if (pricePerKm <= 0) throw new IllegalArgumentException("Цена за км должна быть > 0");
        this.carType = carType;
        this.pricePerKm = pricePerKm;
    }

    public CarType getCarType() { return carType; }
    public double getPricePerKm() { return pricePerKm; }

    public double costFor(double km) {
        return Math.round(km * pricePerKm * 100.0) / 100.0;
    }
}
