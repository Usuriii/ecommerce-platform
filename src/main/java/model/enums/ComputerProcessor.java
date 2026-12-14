package model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum ComputerProcessor {
    INTEL_CORE_I3("Intel Core i3-14300", BigDecimal.ZERO),
    INTEL_CORE_I5("Intel Core i5-14600K", new BigDecimal("1159")),
    AMD_RYZEN_5("AMD Ryzen 5 7600X", new BigDecimal("749")),
    INTEL_CORE_I7("Intel Core i7-14700K", new BigDecimal("1549")),
    AMD_RYZEN_7("AMD Ryzen 7 7800X3D", new BigDecimal("1419")),
    INTEL_CORE_I9("Intel Core i9-14900K", new BigDecimal("2199")),
    AMD_RYZEN_9("AMD Ryzen 9 9950X3D", new BigDecimal("2749"));

    private final String description;
    private final BigDecimal additionalPrice;

    @Override
    public String toString() {
        return description + " - additional price: " + additionalPrice + " PLN";
    }
}
