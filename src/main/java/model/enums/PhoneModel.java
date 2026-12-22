package model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
@Getter
public enum PhoneModel {
    IPHONE_15("Iphone 15", new BigDecimal("2399")),
    IPHONE_16("Iphone 16", new BigDecimal("3498")),
    IPHONE_17("Iphone 17", new BigDecimal("4199")),
    IPHONE_18("Iphone 18", new BigDecimal("6299")),
    SAMSUNG_GALAXY_S24("Samsung Galaxy S24", new BigDecimal("2599")),
    SAMSUNG_GALAXY_S26("Samsung Galaxy S26", new BigDecimal("3289")),
    MOTOROLA_RAZR_70("Motorola Razr 70", new BigDecimal("2899")),
    XIAOMI_17T("Xiaomi 17T", new BigDecimal("2799"));

    private final String description;
    private final BigDecimal price;

    @Override
    public String toString() {
        return description + " - price: " + price + " PLN";
    }
}
