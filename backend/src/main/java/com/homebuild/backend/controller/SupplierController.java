package com.homebuild.backend.controller;

import com.homebuild.backend.dto.ApiResponse;
import com.homebuild.backend.dto.SupplierDto;
import com.homebuild.backend.entity.Supplier;
import com.homebuild.backend.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Supplier>>> getAllSuppliers() {
        return ResponseEntity.ok(ApiResponse.ok("Suppliers retrieved", supplierService.getAllSuppliers()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Supplier>> getSupplierById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(supplierService.getSupplierById(id)));
    }

    @GetMapping("/city/{city}")
    public ResponseEntity<ApiResponse<List<Supplier>>> getSuppliersByCity(@PathVariable String city) {
        return ResponseEntity.ok(ApiResponse.ok("Suppliers in " + city, supplierService.getSuppliersByCity(city)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Supplier>> createSupplier(@Valid @RequestBody SupplierDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Supplier created successfully", supplierService.createSupplier(dto)));
    }
}
