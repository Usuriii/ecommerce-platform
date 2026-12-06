package model;

import lombok.Getter;
import model.enums.ComputerStorage;
import model.enums.GraphicsCard;
import model.enums.ComputerProcessor;
import model.enums.Ram;

import java.math.BigDecimal;

@Getter
public class Computer extends Product {
    private final ComputerProcessor processor;
    private final Ram ram;
    private final GraphicsCard graphicsCard;
    private final ComputerStorage storage;

    public Computer(Long id, String name, BigDecimal price, int availableQuantity, ComputerProcessor processor, Ram ram, GraphicsCard graphicsCard, ComputerStorage storage) {
        super(id, name, price, availableQuantity);
        this.processor = processor;
        this.ram = ram;
        this.graphicsCard = graphicsCard;
        this.storage = storage;
    }

    @Override
    public BigDecimal finalPrice() {
        return getPrice()
                .add(processor.getAdditionalPrice())
                .add(ram.getAdditionalPrice())
                .add(graphicsCard.getAdditionalPrice())
                .add(storage.getAdditionalPrice());
    }
}
