package repository;

import exception.IdAlreadyAssignedException;
import exception.ProductNotFoundException;
import model.Computer;
import model.enums.ComputerProcessor;
import model.enums.ComputerStorage;
import model.enums.GraphicsCard;
import model.enums.Ram;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class ComputerRepositoryTest {
    private ComputerRepository computerRepository;
    private Computer computer;

    @BeforeEach
    void setUp() {
        computerRepository = new ComputerRepository(new IdGenerator());
        computer = new Computer(
                "Gaming PC",
                BigDecimal.valueOf(3000),
                5,
                ComputerProcessor.INTEL_CORE_I3,
                Ram.GB_8,
                GraphicsCard.NVIDIA_RTX_4060,
                ComputerStorage.HDD_512GB
        );
    }

    @Test
    void shouldAssignIdWhenComputerIsAdded() {
        Computer secondComputer = new Computer(
                "SECOND PC",
                BigDecimal.valueOf(2000),
                3,
                ComputerProcessor.INTEL_CORE_I3,
                Ram.GB_16,
                GraphicsCard.NVIDIA_RTX_4060,
                ComputerStorage.HDD_512GB
        );

        computerRepository.add(computer);
        computerRepository.add(secondComputer);

        assertThat(computer.getId())
                .isEqualTo(1);
        assertThat(secondComputer.getId())
                .isEqualTo(2);
    }

    @Test
    void shouldRejectComputerIfItAlreadyHasId() {
        computerRepository.add(computer);

        assertThatThrownBy(() -> computerRepository.add(computer))
                .isInstanceOf(IdAlreadyAssignedException.class);

        assertThat(computerRepository.findAll())
                .hasSize(1);
    }

    @Test
    void shouldUpdateExistingComputer() {
        computerRepository.add(computer);

        Computer updatedComputer = new Computer(
                "Gaming PC",
                BigDecimal.valueOf(5000),
                5,
                ComputerProcessor.INTEL_CORE_I3,
                Ram.GB_8,
                GraphicsCard.NVIDIA_RTX_5070,
                ComputerStorage.HDD_512GB
        );

        updatedComputer.assignId(computer.getId());

        computerRepository.update(updatedComputer);

        assertThat(computerRepository.findById(computer.getId()))
                .contains(updatedComputer);
    }

    @Test
    void shouldDeleteComputer() {
        computerRepository.add(computer);

        computerRepository.delete(computer.getId());

        assertThat(computerRepository.findById(computer.getId()))
                .isEmpty();
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingComputer() {
        assertThatThrownBy(() -> computerRepository.delete(11L))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void shouldReturnEmptyOptionalWhenComputerDoesNotExist() {
        assertThat(computerRepository.findById(111L))
                .isEmpty();
    }

    @Test
    void shouldReturnExistingComputerById() {
        computerRepository.add(computer);

        assertThat(computerRepository.findById(computer.getId()))
                .isPresent()
                .contains(computer);
    }

    @Test
    void shouldReturnAllComputers() {
        Computer secondComputer = new Computer(
                "SECOND PC",
                BigDecimal.valueOf(2000),
                3,
                ComputerProcessor.INTEL_CORE_I3,
                Ram.GB_16,
                GraphicsCard.NVIDIA_RTX_4060,
                ComputerStorage.HDD_512GB
        );

        computerRepository.add(computer);
        computerRepository.add(secondComputer);

        assertThat(computerRepository.findAll())
                .hasSize(2);
    }

    @Test
    void shouldReturnEmptyListWhenCatalogIsEmpty() {
        assertThat(computerRepository.findAll())
                .isEmpty();
    }
}
