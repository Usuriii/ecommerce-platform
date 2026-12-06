package model;

import lombok.Getter;
import model.enums.PhoneAccessory;
import model.enums.PhoneColor;
import model.enums.PhoneStorage;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Smartphone extends Product {
    private final PhoneColor color;
    private final PhoneStorage storage;
    private final List<PhoneAccessory> accessories;

    public List<PhoneAccessory> getAccessories() {
        return List.copyOf(accessories);
    }

    public Smartphone(Long id, String name, BigDecimal price, int availableQuantity, PhoneColor color, PhoneStorage storage, List<PhoneAccessory> accessories) {
        super(id, name, price, availableQuantity);
        this.color = color;
        this.storage = storage;
        this.accessories = new ArrayList<>(accessories);
    }

    @Override
    public BigDecimal finalPrice() {
        return getPrice()
                .add(color.getAdditionalPrice())
                .add(storage.getAdditionalPrice())
                .add(accessories.stream()
                        .map(PhoneAccessory::getPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
    }
}
