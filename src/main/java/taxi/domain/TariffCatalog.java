package taxi.domain;

import java.util.EnumMap;
import java.util.Map;

/** Каталог тарифов. Новый тариф = один вызов add(), остальной код не трогаем. */
public class TariffCatalog {
    private final Map<CarType, Tariff> tariffs = new EnumMap<>(CarType.class);

    public void add(Tariff tariff) { tariffs.put(tariff.getCarType(), tariff); }

    public Tariff get(CarType type) {
        Tariff t = tariffs.get(type);
        if (t == null) throw new IllegalArgumentException("Нет тарифа для " + type);
        return t;
    }
}
