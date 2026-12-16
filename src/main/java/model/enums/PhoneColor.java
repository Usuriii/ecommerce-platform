package model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum PhoneColor {
    BLACK("Czarny", BigDecimal.ZERO),
    WHITE("Biały", new BigDecimal("70")),
    RED("Czerwony", new BigDecimal("50")),
    SILVER("Srebrny", BigDecimal.ZERO),
    GREEN("Zielony", new BigDecimal("50")),
    GOLD("Złoty", new BigDecimal("100"));

    private final String description;
    private final BigDecimal additionalPrice;

    @Override
    public String toString() {
        return description + " - additional price: " + additionalPrice + " PLN";
    }
}
