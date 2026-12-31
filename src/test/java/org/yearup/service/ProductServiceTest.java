package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@Import(ProductService.class)
@Sql(scripts = "classpath:test-insert-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ProductServiceTest
{
    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    // Bug 1: search was leaving out every product that was not "featured"
    @Test
    public void search_withNoFilters_shouldReturnEveryProduct()
    {
        // arrange
        long expected = productRepository.count();

        // act
        List<Product> actual = productService.search(null, null, null, null);

        // assert
        assertEquals(expected, actual.size(), "Because search with no filters should return all products, featured or not.");
    }

    @Test
    public void search_byCategoryAndMaxPrice_shouldIncludeNonFeaturedProducts()
    {
        // arrange
        int categoryId = productRepository.findAll().get(0).getCategoryId();
        long expected = productRepository.findByCategoryId(categoryId).stream()
                .filter(p -> p.getPrice().compareTo(new BigDecimal("500")) <= 0)
                .count();

        // act
        List<Product> actual = productService.search(categoryId, null, new BigDecimal("500"), null);

        // assert
        assertEquals(expected, actual.size(), "Because every product in the category under the max price should match.");
    }

    // Bug 2: updating a product was not saving the stock value
    @Test
    public void update_shouldSaveStock()
    {
        // arrange
        Product existing = productRepository.findAll().get(0);
        int productId = existing.getProductId();

        Product changes = new Product();
        changes.setName(existing.getName());
        changes.setPrice(existing.getPrice());
        changes.setCategoryId(existing.getCategoryId());
        changes.setDescription(existing.getDescription());
        changes.setSubCategory(existing.getSubCategory());
        changes.setFeatured(existing.isFeatured());
        changes.setImageUrl(existing.getImageUrl());
        changes.setStock(999);

        // act
        productService.update(productId, changes);
        Product actual = productRepository.findById(productId).orElseThrow();

        // assert
        assertEquals(999, actual.getStock(), "Because the new stock value should be saved to the database.");
    }
}
