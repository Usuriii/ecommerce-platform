package model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import model.enums.PhoneAccessory;
import model.enums.PhoneColor;
import model.enums.PhoneModel;
import model.enums.PhoneStorage;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Smartphone with a model, color, storage and accessories.
 * Its price is the model price plus the extra prices of the color, the storage and all accessories.
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@ToString(callSuper = true)
public class Smartphone extends Product {
    private final PhoneModel model;
    private final PhoneColor color;
    private final PhoneStorage storage;
    private final List<PhoneAccessory> accessories;

    public List<PhoneAccessory> getAccessories() {
        return List.copyOf(accessories);
    }

    public Smartphone(PhoneModel model, int availableQuantity, PhoneColor color, PhoneStorage storage, List<PhoneAccessory> accessories) {
        super(Objects.requireNonNull(model.getDescription(), "Model cannot be null"), availableQuantity);
        this.model = model;
        this.color = Objects.requireNonNull(color, "Color cannot be null");
        this.storage = Objects.requireNonNull(storage, "Storage cannot be null");
        this.accessories = new ArrayList<>(Objects.requireNonNull(accessories, "Accessories cannot be null"));
    }

    public Smartphone withConfiguration(PhoneColor phoneColor, PhoneStorage phoneStorage, List<PhoneAccessory> phoneAccessories) {
        Smartphone configuredSmartphone = new Smartphone(this.model, getAvailableQuantity(), phoneColor, phoneStorage, phoneAccessories);
        configuredSmartphone.assignId(getId());
        return configuredSmartphone;
    }

    @Override
    public BigDecimal finalPrice() {
        BigDecimal price = BigDecimal.ZERO;
        return price
                .add(model.getPrice())
                .add(color.getAdditionalPrice())
                .add(storage.getAdditionalPrice())
                .add(accessories.stream()
                        .map(PhoneAccessory::getPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
    }
}
