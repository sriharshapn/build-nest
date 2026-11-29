package com.homebuild.backend.service;

import com.homebuild.backend.dto.PagedResponse;
import com.homebuild.backend.dto.ProductRequest;
import com.homebuild.backend.entity.Product;
import com.homebuild.backend.entity.Supplier;
import com.homebuild.backend.exception.ResourceNotFoundException;
import com.homebuild.backend.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SupplierService supplierService;

    public ProductService(ProductRepository productRepository, SupplierService supplierService) {
        this.productRepository = productRepository;
        this.supplierService = supplierService;
    }

    public PagedResponse<Product> getAllProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Product> products = productRepository.findAll(pageable);
        return PagedResponse.from(products);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }

    public List<Product> searchByName(String name) {
        return productRepository.findByProductNameContainingIgnoreCase(name);
    }

    public List<Product> getByCategory(String category) {
        return productRepository.findByCategoryIgnoreCase(category);
    }

    public List<Product> getAvailableInCity(String city, String location) {
        return productRepository.findAvailableInCity(city, blankToNull(location));
    }

    public PagedResponse<Product> filterProducts(String name, String category, String colour,
                                                 String city, BigDecimal minPrice, BigDecimal maxPrice,
                                                 int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("price").ascending());
        Page<Product> filtered = productRepository.filterProducts(
                blankToNull(name), blankToNull(category), blankToNull(colour),
                blankToNull(city), minPrice, maxPrice, pageable);
        return PagedResponse.from(filtered);
    }

    @Transactional
    public Product createProduct(ProductRequest request) {
        Product product = new Product();
        mapRequestToEntity(request, product);
        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(Long id, ProductRequest request) {
        Product product = getProductById(id);
        mapRequestToEntity(request, product);
        return productRepository.save(product);
    }

    @Transactional
    public Product updateStock(Long id, int stockQuantity) {
        Product product = getProductById(id);
        product.setStockQuantity(stockQuantity);
        product.setAvailabilityStatus(deriveStockStatus(stockQuantity));
        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    private void mapRequestToEntity(ProductRequest req, Product product) {
        Supplier supplier = supplierService.getSupplierById(req.getSupplierId());
        product.setProductName(req.getProductName());
        product.setCategory(req.getCategory().toUpperCase());
        product.setBrand(req.getBrand());
        product.setDescription(req.getDescription());
        product.setPrice(req.getPrice());
        product.setUnit(req.getUnit());
        product.setStockQuantity(req.getStockQuantity());
        product.setAvailabilityStatus(req.getAvailabilityStatus() != null && !req.getAvailabilityStatus().isBlank()
                ? req.getAvailabilityStatus().toUpperCase()
                : deriveStockStatus(req.getStockQuantity()));
        product.setColour(req.getColour());
        product.setMaterial(req.getMaterial());
        product.setSpecifications(req.getSpecifications());
        product.setSupplier(supplier);
        if (req.getProductImageUrls() != null) {
            product.setProductImageUrls(req.getProductImageUrls());
        }
    }

    private String deriveStockStatus(int stockQuantity) {
        if (stockQuantity <= 0) return "OUT_OF_STOCK";
        if (stockQuantity <= 15) return "LOW_STOCK";
        return "IN_STOCK";
    }

    private String blankToNull(String val) {
        return (val == null || val.isBlank()) ? null : val.trim();
    }
}
