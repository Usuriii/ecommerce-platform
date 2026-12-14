package model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum ComputerStorage {
    HDD_512GB("512 GB HDD SATA 7200 RPM", BigDecimal.ZERO),
    HDD_1TB("1 TB HDD SATA 7200 RPM", new BigDecimal("290")),
    HDD_4TB("4 TB HDD SATA 7200 RPM", new BigDecimal("1099")),
    SSD_512GB("512 GB SSD NVMe PCIe 4.0", new BigDecimal("499")),
    SSD_1TB("1 TB SSD NVMe PCIe 4.0", new BigDecimal("635")),
    SSD_2TB("2 TB SSD NVMe PCIe 4.0", new BigDecimal("1189")),
    SSD_4TB("4 TB SSD NVMe PCIe 4.0", new BigDecimal("2879"));

    private final String description;
    private final BigDecimal additionalPrice;

    @Override
    public String toString() {
        return description + " - additional price: " + additionalPrice + " PLN";
    }
}
