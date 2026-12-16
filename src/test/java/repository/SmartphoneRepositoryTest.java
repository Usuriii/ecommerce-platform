package repository;

import exception.IdAlreadyAssignedException;
import exception.ProductNotFoundException;
import model.Smartphone;
import model.enums.PhoneAccessory;
import model.enums.PhoneColor;
import model.enums.PhoneStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class SmartphoneRepositoryTest {
    private SmartphoneRepository smartphoneRepository;
    private Smartphone smartphone;

    @BeforeEach
    void setUp() {
        smartphoneRepository = new SmartphoneRepository(new IdGenerator());

        smartphone = new Smartphone(
                "Samsung Galaxy",
                BigDecimal.valueOf(3000),
                10,
                PhoneColor.BLACK,
                PhoneStorage.GB_128,
                List.of(PhoneAccessory.SILICONE_CASE)
        );
    }

    @Test
    void shouldAssignIdWhenSmartphoneIsAdded() {
        Smartphone secondSmartphone = new Smartphone(
                "iPhone",
                BigDecimal.valueOf(5000),
                5,
                PhoneColor.WHITE,
                PhoneStorage.GB_256,
                List.of()
        );

        smartphoneRepository.add(smartphone);
        smartphoneRepository.add(secondSmartphone);

        assertThat(smartphone.getId())
                .isEqualTo(1L);
        assertThat(secondSmartphone.getId())
                .isEqualTo(2L);
    }

    @Test
    void shouldRejectSmartphoneIfItAlreadyHasId() {
        smartphoneRepository.add(smartphone);

        assertThatThrownBy(() -> smartphoneRepository.add(smartphone))
                .isInstanceOf(IdAlreadyAssignedException.class);

        assertThat(smartphoneRepository.findAll())
                .hasSize(1);
    }

    @Test
    void shouldUpdateExistingSmartphone() {
        smartphoneRepository.add(smartphone);

        Smartphone updatedSmartphone = new Smartphone(
                "Samsung Galaxy Ultra",
                BigDecimal.valueOf(6000),
                15,
                PhoneColor.GOLD,
                PhoneStorage.GB_512,
                List.of(PhoneAccessory.CHARGER_45W)
        );

        updatedSmartphone.assignId(smartphone.getId());

        smartphoneRepository.update(updatedSmartphone);

        assertThat(smartphoneRepository.findById(smartphone.getId()))
                .contains(updatedSmartphone);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingSmartphone() {
        smartphone.assignId(12L);

        assertThatThrownBy(() -> smartphoneRepository.update(smartphone))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void shouldDeleteSmartphone() {
        smartphoneRepository.add(smartphone);

        smartphoneRepository.delete(smartphone.getId());

        assertThat(smartphoneRepository.findById(smartphone.getId()))
                .isEmpty();
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingSmartphone() {
        assertThatThrownBy(() -> smartphoneRepository.delete(112L))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void shouldReturnEmptyOptionalWhenSmartphoneDoesNotExist() {
        assertThat(smartphoneRepository.findById(222L))
                .isEmpty();
    }

    @Test
    void shouldReturnExistingSmartphoneById() {
        smartphoneRepository.add(smartphone);

        assertThat(smartphoneRepository.findById(smartphone.getId()))
                .isPresent()
                .contains(smartphone);
    }

    @Test
    void shouldReturnAllSmartphones() {
        Smartphone secondSmartphone = new Smartphone(
                "iPhone",
                BigDecimal.valueOf(5000),
                5,
                PhoneColor.WHITE,
                PhoneStorage.GB_256,
                List.of()
        );

        smartphoneRepository.add(smartphone);
        smartphoneRepository.add(secondSmartphone);

        assertThat(smartphoneRepository.findAll())
                .hasSize(2);
    }

    @Test
    void shouldReturnEmptyListWhenCatalogIsEmpty() {
        assertThat(smartphoneRepository.findAll())
                .isEmpty();
    }
}
