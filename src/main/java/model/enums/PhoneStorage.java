package model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum PhoneStorage {
    GB_64("64 GB", BigDecimal.ZERO),
    GB_128("128 GB", new BigDecimal("200")),
    GB_256("256 GB", new BigDecimal("400")),
    GB_512("512 GB", new BigDecimal("800")),
    TB_1("1 TB", new BigDecimal("1599"));

    private final String description;
    private final BigDecimal additionalPrice;

    @Override
    public String toString() {
        return description + " - additional price: " + additionalPrice + " PLN";
    }
}
