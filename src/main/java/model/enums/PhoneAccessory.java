package model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum PhoneAccessory {
    TEMPERED_GLASS("Szkło hartowane", new BigDecimal("109")),
    SILICONE_CASE("Etui silikonowe", new BigDecimal("89")),
    CHARGER_45W("Kostka do ładowania 45W", new BigDecimal("79")),
    USB_C_CABLE_2M("Kabel USB-C, długość 2M", new BigDecimal("49")),
    POWERBANK_10000MAH("Powerbank 10000 mAh", new BigDecimal("149"));

    private final String description;
    private final BigDecimal price;

    @Override
    public String toString() {
        return description + " - price: " + price + " PLN";
    }
}
