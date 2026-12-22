package model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import model.enums.ComputerStorage;
import model.enums.GraphicsCard;
import model.enums.ComputerProcessor;
import model.enums.Ram;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Computer built from a processor, RAM, a graphics card and storage.
 * Its price is the sum of the prices of these parts.
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@ToString(callSuper = true)
public class Computer extends Product {
    private final ComputerProcessor processor;
    private final Ram ram;
    private final GraphicsCard graphicsCard;
    private final ComputerStorage storage;

    public Computer(String name, int availableQuantity, ComputerProcessor processor, Ram ram, GraphicsCard graphicsCard, ComputerStorage storage) {
        super(name, availableQuantity);
        this.processor = Objects.requireNonNull(processor, "Processor cannot be null");
        this.ram = Objects.requireNonNull(ram, "Ram cannot be null");
        this.graphicsCard = Objects.requireNonNull(graphicsCard, "Graphics card cannot be null");
        this.storage = Objects.requireNonNull(storage, "Storage cannot be null");
    }

    public Computer withConfiguration(ComputerProcessor processor, Ram ram, GraphicsCard graphicsCard, ComputerStorage computerStorage) {
        Computer configuredComputer = new Computer(getName(), getAvailableQuantity(), processor, ram, graphicsCard, computerStorage);
        configuredComputer.assignId(getId());
        return configuredComputer;
    }

    @Override
    public BigDecimal finalPrice() {
        BigDecimal price = BigDecimal.ZERO;
        return price
                .add(processor.getPrice())
                .add(ram.getPrice())
                .add(graphicsCard.getPrice())
                .add(storage.getPrice());
    }
}
