package model;

import model.enums.ComputerProcessor;
import model.enums.ComputerStorage;
import model.enums.GraphicsCard;
import model.enums.Ram;
import org.junit.jupiter.api.Test;


import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class ComputerTest {

    @Test
    void shouldCalculateBasePrice() {
        Computer computer = new Computer("GamingPC",
                2,
                ComputerProcessor.INTEL_CORE_I3,
                Ram.GB_8,
                GraphicsCard.NVIDIA_RTX_4060,
                ComputerStorage.HDD_512GB);

        assertThat(computer.finalPrice())
                .isEqualByComparingTo("3677");
    }

    @Test
    void shouldCalculatePriceWithAdditionalComponents() {
        Computer computer = new Computer("GamingPC",
                2,
                ComputerProcessor.AMD_RYZEN_7,
                Ram.GB_32,
                GraphicsCard.NVIDIA_RTX_4060,
                ComputerStorage.HDD_512GB);

        assertThat(computer.finalPrice())
                .isEqualByComparingTo("6688");
    }

    @Test
    void shouldCreateNewComputerWithConfiguration() {
        Computer original = new Computer("GamingPC",
                2,
                ComputerProcessor.INTEL_CORE_I3,
                Ram.GB_8,
                GraphicsCard.NVIDIA_RTX_4060,
                ComputerStorage.HDD_512GB);

        Computer configured = original.withConfiguration(
                ComputerProcessor.AMD_RYZEN_7,
                Ram.GB_16,
                GraphicsCard.AMD_RX_9060_XT,
                ComputerStorage.HDD_1TB);

        assertThat(configured).isNotSameAs(original);
        assertThat(configured.getProcessor())
                .isEqualTo(ComputerProcessor.AMD_RYZEN_7);
    }

    @Test
    void shouldNotModifyOriginalComputerConfiguration() {
        Computer original = new Computer("GamingPC",
                2,
                ComputerProcessor.INTEL_CORE_I3,
                Ram.GB_8,
                GraphicsCard.NVIDIA_RTX_4060,
                ComputerStorage.HDD_512GB);

        original.withConfiguration(
                ComputerProcessor.AMD_RYZEN_7,
                Ram.GB_16,
                GraphicsCard.AMD_RX_9060_XT,
                ComputerStorage.HDD_1TB);

        assertThat(original.getProcessor())
                .isEqualTo(ComputerProcessor.INTEL_CORE_I3);
    }

    @Test
    void shouldThrowExceptionWhenComponentIsNull() {
        assertThatThrownBy(() -> new Computer("GamingPC",
                2,
                ComputerProcessor.INTEL_CORE_I3,
                null,
                GraphicsCard.NVIDIA_RTX_4060,
                ComputerStorage.HDD_512GB))
                .isInstanceOf(NullPointerException.class);
    }
}
