package model;

import model.enums.PhoneAccessory;
import model.enums.PhoneColor;
import model.enums.PhoneStorage;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class SmartphoneTest {

    @Test
    void shouldCalculateBasePrice() {
        Smartphone smartphone = new Smartphone(
                "Nokia",
                BigDecimal.valueOf(1000),
                10,
                PhoneColor.BLACK,
                PhoneStorage.GB_64,
                List.of()
        );

        assertThat(smartphone.finalPrice())
                .isEqualByComparingTo("1000");
    }

    @Test
    void shouldCalculatePriceWithAccessories() {
        Smartphone smartphone = new Smartphone(
                "Nokia",
                BigDecimal.valueOf(1000),
                10,
                PhoneColor.BLACK,
                PhoneStorage.GB_64,
                List.of(PhoneAccessory.SILICONE_CASE, PhoneAccessory.CHARGER_45W)
        );

        assertThat(smartphone.finalPrice())
                .isEqualByComparingTo("1168");
    }

    @Test
    void shouldCreateNewSmartphoneWithConfiguration() {
        Smartphone original = new Smartphone(
                "Nokia",
                BigDecimal.valueOf(1000),
                10,
                PhoneColor.BLACK,
                PhoneStorage.GB_64,
                List.of()
        );

        Smartphone configured = original.withConfiguration(
                PhoneColor.GOLD,
                PhoneStorage.GB_128,
                List.of(PhoneAccessory.POWERBANK_10000MAH)
        );

        assertThat(configured).isNotSameAs(original);
    }

    @Test
    void shouldNotModifyOriginalSmartphone() {
        Smartphone original = new Smartphone(
                "Nokia",
                BigDecimal.valueOf(1000),
                10,
                PhoneColor.BLACK,
                PhoneStorage.GB_64,
                List.of()
        );

        original.withConfiguration(
                PhoneColor.GOLD,
                PhoneStorage.GB_128,
                List.of(PhoneAccessory.POWERBANK_10000MAH)
        );

        assertThat(original.getColor())
                .isEqualTo(PhoneColor.BLACK);
    }

    @Test
    void shouldThrowExceptionWhenComponentIsNull() {
        assertThatThrownBy(() -> new Smartphone(
                "Nokia",
                BigDecimal.valueOf(1000),
                10,
                null,
                PhoneStorage.GB_64,
                List.of()
        ))
                .isInstanceOf(NullPointerException.class);
    }
}
