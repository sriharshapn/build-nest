package com.homebuild.backend.controller;

import com.homebuild.backend.dto.ApiResponse;
import com.homebuild.backend.dto.PagedResponse;
import com.homebuild.backend.dto.ProductRequest;
import com.homebuild.backend.entity.Product;
import com.homebuild.backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<Product>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok("Products retrieved",
                productService.getAllProducts(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getProductById(id)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Product>>> searchProducts(@RequestParam String name) {
        return ResponseEntity.ok(ApiResponse.ok("Product search results",
                productService.searchByName(name)));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<Product>>> getProductsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(ApiResponse.ok("Products in category " + category,
                productService.getByCategory(category)));
    }

    @GetMapping("/availability")
    public ResponseEntity<ApiResponse<List<Product>>> getAvailableProductsInCity(
            @RequestParam String city,
            @RequestParam(required = false) String location) {
        return ResponseEntity.ok(ApiResponse.ok("Available products in " + city,
                productService.getAvailableInCity(city, location)));
    }

    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<PagedResponse<Product>>> filterProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String colour,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok("Filtered products retrieved",
                productService.filterProducts(name, category, colour, city, minPrice, maxPrice, page, size)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Product>> createProduct(@Valid @RequestBody ProductRequest request) {
        Product created = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Product created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> updateProduct(@PathVariable Long id,
                                                              @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Product updated successfully",
                productService.updateProduct(id, request)));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<Product>> updateProductStock(@PathVariable Long id,
                                                                   @RequestParam int stockQuantity) {
        return ResponseEntity.ok(ApiResponse.ok("Product stock updated",
                productService.updateStock(id, stockQuantity)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.ok("Product deleted successfully", null));
    }
}
