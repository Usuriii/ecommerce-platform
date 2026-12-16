package repository;

import exception.IdAlreadyAssignedException;
import exception.ProductNotFoundException;
import model.Electronics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class ElectronicsRepositoryTest {
    private ElectronicsRepository electronicsRepository;
    private Electronics electronics;

    @BeforeEach
    void setUp() {
        electronicsRepository = new ElectronicsRepository(new IdGenerator());
        electronics = new Electronics(
                "Mouse",
                BigDecimal.valueOf(100),
                10
        );
    }

    @Test
    void shouldAssignIdWhenElectronicIsAdded() {
        Electronics secondElectronic = new Electronics(
                "Keyboard",
                BigDecimal.valueOf(100),
                10
        );

        electronicsRepository.add(electronics);
        electronicsRepository.add(secondElectronic);

        assertThat(electronics.getId())
                .isEqualTo(1);
        assertThat(secondElectronic.getId())
                .isEqualTo(2);
    }

    @Test
    void shouldRejectElectronicIfItAlreadyHasId() {
        electronicsRepository.add(electronics);

        assertThatThrownBy(() -> electronicsRepository.add(electronics))
                .isInstanceOf(IdAlreadyAssignedException.class);

        assertThat(electronicsRepository.findAll())
                .hasSize(1);
    }

    @Test
    void shouldUpdateExistingElectronic() {
        electronicsRepository.add(electronics);

        Electronics updatedElectronic = new Electronics(
                "Mouse",
                BigDecimal.valueOf(150),
                10
        );

        updatedElectronic.assignId(electronics.getId());

        electronicsRepository.update(updatedElectronic);

        assertThat(electronicsRepository.findById(electronics.getId()))
                .contains(updatedElectronic);
    }

    @Test
    void shouldDeleteElectronic() {
        electronicsRepository.add(electronics);

        electronicsRepository.delete(electronics.getId());

        assertThat(electronicsRepository.findById(electronics.getId()))
                .isEmpty();
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingElectronic() {
        assertThatThrownBy(() -> electronicsRepository.delete(11L))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void shouldReturnEmptyOptionalWhenElectronicDoesNotExist() {
        assertThat(electronicsRepository.findById(111L))
                .isEmpty();
    }

    @Test
    void shouldReturnExistingElectronicById() {
        electronicsRepository.add(electronics);

        assertThat(electronicsRepository.findById(electronics.getId()))
                .isPresent()
                .contains(electronics);
    }

    @Test
    void shouldReturnAllElectronic() {
        Electronics secondElectronic = new Electronics(
                "Keyboard",
                BigDecimal.valueOf(100),
                10
        );

        electronicsRepository.add(electronics);
        electronicsRepository.add(secondElectronic);

        assertThat(electronicsRepository.findAll())
                .hasSize(2);
    }

    @Test
    void shouldReturnEmptyListWhenCatalogIsEmpty() {
        assertThat(electronicsRepository.findAll())
                .isEmpty();
    }
}
