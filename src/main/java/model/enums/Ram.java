package model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum Ram {
    GB_8(8, BigDecimal.ZERO),
    GB_16(16, new BigDecimal("1929")),
    GB_32(32, new BigDecimal("3340")),
    GB_64(64, new BigDecimal("8199"));

    private final int ram;
    private final BigDecimal additionalPrice;
}
