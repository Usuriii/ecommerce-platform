package service;

import exception.ProductNotFoundException;
import exception.UnsupportedProductTypeException;
import lombok.RequiredArgsConstructor;
import model.Computer;
import model.Electronics;
import model.Product;
import model.Smartphone;
import repository.ComputerRepository;
import repository.ElectronicsRepository;
import repository.SmartphoneRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor(staticName = "initialize")
public class ProductService {
    private final ComputerRepository computerRepository;
    private final SmartphoneRepository smartphoneRepository;
    private final ElectronicsRepository electronicsRepository;

    public void addProduct(Product product) {
        Objects.requireNonNull(product, "Product cannot be null");

        if (product instanceof Computer computer) {
            computerRepository.add(computer);
        } else if (product instanceof Smartphone smartphone) {
            smartphoneRepository.add(smartphone);
        } else if (product instanceof Electronics electronics) {
            electronicsRepository.add(electronics);
        } else {
            throw new UnsupportedProductTypeException();
        }
    }

    public void updateProduct(Product product) {
        Objects.requireNonNull(product, "Product cannot be null");
        Objects.requireNonNull(product.getId(), "Product ID cannot be null");

        if (product instanceof Computer computer) {
            computerRepository.update(computer);
        } else if (product instanceof Smartphone smartphone) {
            smartphoneRepository.update(smartphone);
        } else if (product instanceof Electronics electronics) {
            electronicsRepository.update(electronics);
        } else {
            throw new UnsupportedProductTypeException();
        }
    }

    public void deleteProduct(Long id) {
        Objects.requireNonNull(id, "ID cannot be null");
        if (id <= 0) {
            throw new IllegalArgumentException("ID cannot be negative");
        }

        if (computerRepository.findById(id).isPresent()) {
            computerRepository.delete(id);
        } else if (smartphoneRepository.findById(id).isPresent()) {
            smartphoneRepository.delete(id);
        } else if (electronicsRepository.findById(id).isPresent()) {
            electronicsRepository.delete(id);
        } else {
            throw new ProductNotFoundException(id);
        }
    }

    public Product getProductById(Long id) {
        Objects.requireNonNull(id, "ID cannot be null");
        if (id <= 0) {
            throw new IllegalArgumentException("ID cannot be negative");
        }

        return computerRepository.findById(id)
                .map(product -> (Product) product)
                .or(() -> smartphoneRepository.findById(id)
                        .map(product -> (Product) product)
                        .or(() -> electronicsRepository.findById(id)
                                .map(product -> (Product) product)))
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();

        products.addAll(computerRepository.findAll());
        products.addAll(smartphoneRepository.findAll());
        products.addAll(electronicsRepository.findAll());

        return products;
    }
}
