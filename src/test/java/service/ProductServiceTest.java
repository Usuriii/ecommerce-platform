package service;

import exception.ProductNotFoundException;
import exception.UnsupportedProductTypeException;
import model.*;
import model.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.ComputerRepository;
import repository.ElectronicsRepository;
import repository.SmartphoneRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ComputerRepository computerRepository;

    @Mock
    private SmartphoneRepository smartphoneRepository;

    @Mock
    private ElectronicsRepository electronicsRepository;

    private ProductService productService;

    private Computer computer;
    private Smartphone smartphone;
    private Electronics electronics;

    @BeforeEach
    void setUp() {
        productService = ProductService.initialize(computerRepository, smartphoneRepository, electronicsRepository);

        computer = new Computer(
                "Gaming PC",
                1,
                ComputerProcessor.INTEL_CORE_I3,
                Ram.GB_8,
                GraphicsCard.NVIDIA_RTX_5070,
                ComputerStorage.HDD_512GB
        );

        smartphone = new Smartphone(
                PhoneModel.IPHONE_15,
                10,
                PhoneColor.BLACK,
                PhoneStorage.GB_128,
                List.of(PhoneAccessory.SILICONE_CASE)
        );

        electronics = new Electronics(
                "Mouse",
                BigDecimal.valueOf(100),
                10
        );
    }

    @Test
    void shouldAddComputerToComputerRepository() {
        productService.addProduct(computer);

        verify(computerRepository).add(computer);
        verifyNoInteractions(smartphoneRepository, electronicsRepository);
    }

    @Test
    void shouldAddSmartphoneToSmartphoneRepository() {
        productService.addProduct(smartphone);

        verify(smartphoneRepository).add(smartphone);
        verifyNoInteractions(computerRepository, electronicsRepository);
    }

    @Test
    void shouldAddElectronicsToElectronicsRepository() {
        productService.addProduct(electronics);

        verify(electronicsRepository).add(electronics);
        verifyNoInteractions(computerRepository, smartphoneRepository);
    }

    @Test
    void shouldThrowExceptionWhenAddingNullProduct() {
        assertThatThrownBy(() -> productService.addProduct(null))
                .isInstanceOf(NullPointerException.class);

        verifyNoInteractions(computerRepository, smartphoneRepository, electronicsRepository);
    }

    @Test
    void shouldThrowExceptionWhenAddingUnsupportedProductType() {
        Product product = new Product("Test", 2) {

            @Override
            public BigDecimal finalPrice() {
                return null;
            }
        };

        assertThatThrownBy(() -> productService.addProduct(product))
                .isInstanceOf(UnsupportedProductTypeException.class);

        verifyNoInteractions(computerRepository, smartphoneRepository, electronicsRepository);
    }

    @Test
    void shouldUpdateComputerInComputerRepository() {
        computer.assignId(1L);
        productService.updateProduct(computer);

        verify(computerRepository).update(computer);
        verifyNoInteractions(smartphoneRepository, electronicsRepository);
    }

    @Test
    void shouldUpdateSmartphoneInSmartphoneRepository() {
        smartphone.assignId(2L);
        productService.updateProduct(smartphone);

        verify(smartphoneRepository).update(smartphone);
        verifyNoInteractions(computerRepository, electronicsRepository);
    }

    @Test
    void shouldUpdateElectronicsInElectronicsRepository() {
        electronics.assignId(3L);
        productService.updateProduct(electronics);

        verify(electronicsRepository).update(electronics);
        verifyNoInteractions(computerRepository, smartphoneRepository);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNullProduct() {
        assertThatThrownBy(() -> productService.updateProduct(null))
                .isInstanceOf(NullPointerException.class);

        verifyNoInteractions(computerRepository, smartphoneRepository, electronicsRepository);
    }

    @Test
    void shouldDeleteComputerById() {
        when(computerRepository.findById(1L))
                .thenReturn(Optional.of(computer));

        productService.deleteProduct(1L);

        verify(computerRepository).delete(1L);
    }

    @Test
    void shouldDeleteSmartphoneById() {
        when(smartphoneRepository.findById(2L))
                .thenReturn(Optional.of(smartphone));

        productService.deleteProduct(2L);

        verify(smartphoneRepository).delete(2L);
    }

    @Test
    void shouldDeleteElectronicsById() {
        when(electronicsRepository.findById(3L))
                .thenReturn(Optional.of(electronics));

        productService.deleteProduct(3L);

        verify(electronicsRepository).delete(3L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingProduct() {
        assertThatThrownBy(() -> productService.deleteProduct(99L))
                .isInstanceOf(ProductNotFoundException.class);

        verify(computerRepository).findById(99L);
        verify(smartphoneRepository).findById(99L);
        verify(electronicsRepository).findById(99L);

        verify(computerRepository, never()).delete(anyLong());
        verify(smartphoneRepository, never()).delete(anyLong());
        verify(electronicsRepository, never()).delete(anyLong());
    }

    @Test
    void shouldThrowExceptionWhenDeletingProductWithNullId() {
        assertThatThrownBy(() -> productService.deleteProduct(null))
                .isInstanceOf(NullPointerException.class);

        verifyNoInteractions(computerRepository, smartphoneRepository, electronicsRepository);
    }

    @Test
    void shouldThrowExceptionWhenDeletingProductWithNegativeId() {
        assertThatThrownBy(() -> productService.deleteProduct(-1L))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(computerRepository, smartphoneRepository, electronicsRepository);
    }

    @Test
    void shouldFindComputerById() {
        when(computerRepository.findById(1L)).thenReturn(Optional.of(computer));

        Product result = productService.getProductById(1L);

        assertThat(result).isEqualTo(computer);
    }

    @Test
    void shouldFindSmartphoneById() {
        when(smartphoneRepository.findById(2L)).thenReturn(Optional.of(smartphone));

        Product result = productService.getProductById(2L);

        assertThat(result).isEqualTo(smartphone);
    }

    @Test
    void shouldFindElectronicsById() {
        when(electronicsRepository.findById(3L)).thenReturn(Optional.of(electronics));

        Product result = productService.getProductById(3L);

        assertThat(result).isEqualTo(electronics);
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {
        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void shouldThrowExceptionWhenSearchingWithNullId() {
        assertThatThrownBy(() -> productService.getProductById(null))
                .isInstanceOf(NullPointerException.class);

        verifyNoInteractions(computerRepository, smartphoneRepository, electronicsRepository);
    }

    @Test
    void shouldThrowExceptionWhenSearchingWithNegativeId() {
        assertThatThrownBy(() -> productService.getProductById(-1L))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(computerRepository, smartphoneRepository, electronicsRepository);
    }

    @Test
    void shouldReturnAllProductsFromAllRepositories() {
        when(computerRepository.findAll()).thenReturn(List.of(computer));
        when(smartphoneRepository.findAll()).thenReturn(List.of(smartphone));
        when(electronicsRepository.findAll()).thenReturn(List.of(electronics));

        List<Product> result = productService.getAllProducts();

        assertThat(result)
                .hasSize(3);
    }

    @Test
    void shouldReturnEmptyListWhenAllRepositoriesAreEmpty() {
        when(computerRepository.findAll()).thenReturn(List.of());
        when(smartphoneRepository.findAll()).thenReturn(List.of());
        when(electronicsRepository.findAll()).thenReturn(List.of());

        assertThat(productService.getAllProducts())
                .isEmpty();
    }

    @Test
    void shouldReturnProductsWhenOnlyOneRepositoryContainsProducts() {
        when(computerRepository.findAll()).thenReturn(List.of(computer));
        when(smartphoneRepository.findAll()).thenReturn(List.of());
        when(electronicsRepository.findAll()).thenReturn(List.of());

        assertThat(productService.getAllProducts())
                .hasSize(1)
                .containsExactly(computer);
    }

    @Test
    void shouldReturnCorrectTotalNumberOfProducts() {
        when(computerRepository.findAll()).thenReturn(List.of(computer));
        when(smartphoneRepository.findAll()).thenReturn(List.of(smartphone));
        when(electronicsRepository.findAll()).thenReturn(List.of(electronics));

        assertThat(productService.getAllProducts())
                .hasSize(3);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingProductWithoutId() {
        assertThatThrownBy(() -> productService.updateProduct(computer))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Product ID cannot be null");
    }
}
