package com.ekabotdev.techsupply.unit.productprice;

import com.ekabotdev.techsupply.product.entity.Product;
import com.ekabotdev.techsupply.product.exception.ProductNotFoundException;
import com.ekabotdev.techsupply.product.repository.ProductRepository;
import com.ekabotdev.techsupply.productprice.dto.CreateProductPriceRequest;
import com.ekabotdev.techsupply.productprice.dto.ProductPriceResponse;
import com.ekabotdev.techsupply.productprice.entity.ProductPrice;
import com.ekabotdev.techsupply.productprice.exception.InvalidProductPriceException;
import com.ekabotdev.techsupply.productprice.exception.PriceHasNotBeenSetException;
import com.ekabotdev.techsupply.productprice.repository.ProductPriceRepository;
import com.ekabotdev.techsupply.productprice.service.ProductPriceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductPriceUnitTests {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductPriceRepository productPriceRepository;

    @InjectMocks
    private ProductPriceService productPriceService;

    @Test
    void createProductPrice_shouldThrowExceptionWhenProductNotFound() {

        CreateProductPriceRequest request = new CreateProductPriceRequest(
                1L,
                new BigDecimal("5.00")
        );

        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productPriceService.createProductPrice(request))
                .isInstanceOf(ProductNotFoundException.class);

        verify(productRepository).findById(1L);
        verify(productPriceRepository, never()).save(any(ProductPrice.class));
    }

    @Test
    void createProductPrice_shouldThrowExceptionWhenProductPriceIsNull() {

        CreateProductPriceRequest request = new CreateProductPriceRequest(
                1L,
                null
        );

        Product product = new Product();
        product.setId(1L);


        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productPriceService.createProductPrice(request))
                .isInstanceOf(InvalidProductPriceException.class);

        verify(productRepository).findById(1L);
        verify(productPriceRepository, never()).save(any(ProductPrice.class));

    }

    @Test
    void createProductPrice_shouldThrowExceptionWhenProductPriceIsNegative() {

        CreateProductPriceRequest request = new CreateProductPriceRequest(
                1L,
                new BigDecimal("-5.00")
        );

        Product product = new Product();
        product.setId(1L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productPriceService.createProductPrice(request))
                .isInstanceOf(InvalidProductPriceException.class);

        verify(productRepository).findById(1L);
        verify(productPriceRepository, never()).save(any(ProductPrice.class));
    }

    @Test
    void createProductPrice_shouldThrowExceptionWhenProductPriceIsZero() {

        CreateProductPriceRequest request = new CreateProductPriceRequest(
                1L,
                new BigDecimal("0")
        );

        Product product = new Product();
        product.setId(1L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productPriceService.createProductPrice(request))
                .isInstanceOf(InvalidProductPriceException.class);

        verify(productRepository).findById(1L);
        verify(productPriceRepository, never()).save(any(ProductPrice.class));


    }

    @Test
    void createProductPrice_shouldThrowExceptionWhenProductPriceHasMoreThanTwoDecimalPlaces() {

        CreateProductPriceRequest request = new CreateProductPriceRequest(
                1L,
                new BigDecimal("5.001")
        );

        Product product = new Product();
        product.setId(1L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        assertThatThrownBy(() -> productPriceService.createProductPrice(request))
                .isInstanceOf(InvalidProductPriceException.class);

        verify(productRepository).findById(1L);
        verify(productPriceRepository, never()).save(any(ProductPrice.class));
    }

    @Test
    void createProductPrice_shouldSaveAndReturnProductPriceResponse() {

        CreateProductPriceRequest request = new CreateProductPriceRequest(
                1L,
                new BigDecimal("5.00")
        );

        Product product = new Product();
        product.setId(1L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productPriceRepository.save(any(ProductPrice.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductPriceResponse response = productPriceService.createProductPrice(request);

        ArgumentCaptor<ProductPrice> priceCaptor = ArgumentCaptor.forClass(ProductPrice.class);
        verify(productPriceRepository).save(priceCaptor.capture());

        ProductPrice capturedPrice = priceCaptor.getValue();
        assertThat(capturedPrice.getId()).isEqualTo(null);
        assertThat(capturedPrice.getProduct()).isEqualTo(product);
        assertThat(capturedPrice.getAmount()).isEqualByComparingTo("5.00");

        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new ProductPriceResponse(
                        null,
                        1L,
                        new BigDecimal("5.00")
                ));

        verify(productRepository).findById(1L);
    }

    @Test
    void getCurrentPrice_shouldThrowExceptionWhenProductNotExists() {

        when(productRepository.existsById(1L)).thenReturn(false);
        assertThatThrownBy(() -> productPriceService.getCurrentPrice(1L))
                .isInstanceOf(ProductNotFoundException.class);

        verify(productRepository).existsById(1L);
        verify(productPriceRepository, never()).save(any(ProductPrice.class));
    }

    @Test
    void getCurrentPrice_shouldThrowExceptionWhenPriceNotBeenSet() {

        when(productRepository.existsById(1L)).thenReturn(true);
        when(productPriceRepository.findFirstByProductIdOrderByCreatedAtDescIdDesc(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productPriceService.getCurrentPrice(1L))
                .isInstanceOf(PriceHasNotBeenSetException.class);

        verify(productRepository).existsById(1L);
        verify(productPriceRepository, never()).save(any(ProductPrice.class));
    }


    @Test
    void getCurrentPrice_shouldReturnProductPriceResponseWhenValidPriceWithTrailingZeros() {

        Product product = new Product();
        product.setId(1L);

        ProductPrice productPrice = new ProductPrice();
        productPrice.setId(1L);
        productPrice.setProduct(product);
        productPrice.setAmount(new BigDecimal("5.0000"));

        when(productRepository.existsById(1L)).thenReturn(true);
        when(productPriceRepository.findFirstByProductIdOrderByCreatedAtDescIdDesc(1L)).thenReturn(Optional.of(productPrice));

        ProductPriceResponse response = productPriceService.getCurrentPrice(1L);

        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new ProductPriceResponse(
                        1L,
                        1L,
                        new BigDecimal("5.0000")
                ));

        verify(productRepository).existsById(1L);
        verify(productPriceRepository).findFirstByProductIdOrderByCreatedAtDescIdDesc(1L);
    }



    @Test
    void getCurrentPrice_shouldReturnProductPriceResponse() {

        Product product = new Product();
        product.setId(1L);

        ProductPrice productPrice = new ProductPrice();
        productPrice.setId(1L);
        productPrice.setAmount(new BigDecimal("5.00"));
        productPrice.setProduct(product);

        when(productRepository.existsById(1L)).thenReturn(true);
        when(productPriceRepository.findFirstByProductIdOrderByCreatedAtDescIdDesc(1L)).thenReturn(Optional.of(productPrice));

        ProductPriceResponse response = productPriceService.getCurrentPrice(1L);

        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new ProductPriceResponse(
                        1L,
                        1L,
                        new BigDecimal("5.00")
                ));

        verify(productRepository).existsById(1L);
        verify(productPriceRepository).findFirstByProductIdOrderByCreatedAtDescIdDesc(1L);
    }

    @Test
    void getPriceHistory_shouldThrowExceptionWhenProductNotExists() {
        when(productRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> productPriceService.getPriceHistory(1L))
                .isInstanceOf(ProductNotFoundException.class);

        verify(productRepository).existsById(1L);
    }


    @Test
    void getPriceHistory_shouldReturnEmptyList() {

        when(productRepository.existsById(1L)).thenReturn(true);

        List<ProductPriceResponse> expectedPrices = List.of();

        List<ProductPriceResponse> actualPrices = productPriceService.getPriceHistory(1L);

        assertThat(actualPrices)
                .usingRecursiveComparison()
                .isEqualTo(expectedPrices);
    }

    @Test
    void getPriceHistory_shouldReturnPriceHistory() {
        Product product = new Product();
        product.setId(1L);

        ProductPrice productPrice = new ProductPrice();
        productPrice.setId(1L);
        productPrice.setAmount(new BigDecimal("5.00"));
        productPrice.setProduct(product);


        when(productRepository.existsById(1L)).thenReturn(true);
        when(productPriceRepository.findByProductIdOrderByCreatedAtDescIdDesc(1L)).thenReturn(List.of(productPrice));

        List<ProductPriceResponse> expectedPrices = List.of(new ProductPriceResponse(
                1L,1L,new BigDecimal("5.00")
        ));

        List<ProductPriceResponse> actualPrices = productPriceService.getPriceHistory(1L);

        assertThat(actualPrices)
                .usingRecursiveComparison()
                .isEqualTo(expectedPrices);
    }
}
