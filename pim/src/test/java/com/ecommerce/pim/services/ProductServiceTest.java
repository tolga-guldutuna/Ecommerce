package com.ecommerce.pim.services;

import com.ecommerce.pim.dtos.create.CreateCategoryRequestDto;
import com.ecommerce.pim.dtos.create.CreateProductRequestDto;
import com.ecommerce.pim.dtos.update.UpdateProductRequestDto;
import com.ecommerce.pim.models.Product;
import com.ecommerce.pim.repositories.CategoryRepository;
import com.ecommerce.pim.repositories.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ProductServiceTest {
    @Autowired
    private ProductService productService;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void clear() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void reusesAnExistingCategoryIgnoringCase() {
        assertTrue(create("Phone", "Electronics"));
        assertTrue(create("Laptop", "ELECTRONICS"));

        List<Product> products = productRepository.findAll();
        assertEquals(2, products.size());
        assertEquals(1, categoryRepository.count());
        assertEquals(products.get(0).getCategory().getId(), products.get(1).getCategory().getId());
    }

    @Test
    void updatingAnUnknownProductReportsAnError() {
        assertFalse(productService.updateProduct("-1", new UpdateProductRequestDto()).isSuccess());
    }

    private boolean create(String name, String categoryTitle) {
        CreateCategoryRequestDto category = new CreateCategoryRequestDto();
        category.setCategoryTitle(categoryTitle);
        category.setImageUrl("https://example.test/category.png");
        CreateProductRequestDto product = new CreateProductRequestDto();
        product.setName(name);
        product.setCategory(category);
        return productService.createProduct(product).isSuccess();
    }
}
