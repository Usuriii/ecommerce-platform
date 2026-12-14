package model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum Ram {
    GB_8("8 GB", BigDecimal.ZERO),
    GB_16("16 GB", new BigDecimal("1929")),
    GB_32("32 GB", new BigDecimal("3340")),
    GB_64("64 GB", new BigDecimal("8199"));

    private final String description;
    private final BigDecimal additionalPrice;

    @Override
    public String toString() {
        return description + " - additional price: " + additionalPrice + " PLN";
    }
}
