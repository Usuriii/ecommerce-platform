package model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum GraphicsCard {
    NVIDIA_RTX_4060("NVIDIA GeForce RTX 4060 8GB", BigDecimal.ZERO),
    NVIDIA_RTX_5060("NVIDIA GeForce RTX 5060 8GB", new BigDecimal("2199")),
    AMD_RX_9060_XT("AMD Radeon RX 9060 XT 8GB", new BigDecimal("2599")),
    NVIDIA_RTX_5070("NVIDIA GeForce RTX 5070 12GB", new BigDecimal("3949")),
    AMD_RX_9070_XT("AMD Radeon RX 9070 XT 16GB", new BigDecimal("4999")),
    NVIDIA_RTX_5080("NVIDIA GeForce RTX 5080 16GB", new BigDecimal("9999")),
    NVIDIA_RTX_5090("NVIDIA GeForce RTX 5090 32GB", new BigDecimal("43499"));

    private final String description;
    private final BigDecimal additionalPrice;

    @Override
    public String toString() {
        return description + " - additional price: " + additionalPrice + " PLN";
    }
}
