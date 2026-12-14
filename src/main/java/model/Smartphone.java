package model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import model.enums.PhoneAccessory;
import model.enums.PhoneColor;
import model.enums.PhoneStorage;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@EqualsAndHashCode(callSuper = true)
@Getter
@ToString(callSuper = true)
public class Smartphone extends Product {
    private final PhoneColor color;
    private final PhoneStorage storage;
    private final List<PhoneAccessory> accessories;

    public List<PhoneAccessory> getAccessories() {
        return List.copyOf(accessories);
    }

    public Smartphone(String name, BigDecimal price, int availableQuantity, PhoneColor color, PhoneStorage storage, List<PhoneAccessory> accessories) {
        super(name, price, availableQuantity);
        this.color = Objects.requireNonNull(color, "Color cannot be null");
        this.storage = Objects.requireNonNull(storage, "Storage cannot be null");
        this.accessories = new ArrayList<>(Objects.requireNonNull(accessories, "Accessories cannot be null"));
    }

    public Smartphone withConfiguration(PhoneColor phoneColor, PhoneStorage phoneStorage, List<PhoneAccessory> phoneAccessories) {
        Smartphone configuredSmartphone = new Smartphone(getName(), getBasePrice(), getAvailableQuantity(), phoneColor, phoneStorage, phoneAccessories);
        configuredSmartphone.assignId(getId());
        return configuredSmartphone;
    }

    @Override
    public BigDecimal finalPrice() {
        return getBasePrice()
                .add(color.getAdditionalPrice())
                .add(storage.getAdditionalPrice())
                .add(accessories.stream()
                        .map(PhoneAccessory::getPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
    }
}
