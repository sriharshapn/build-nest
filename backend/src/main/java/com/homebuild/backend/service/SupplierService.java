package com.homebuild.backend.service;

import com.homebuild.backend.dto.SupplierDto;
import com.homebuild.backend.entity.Supplier;
import com.homebuild.backend.exception.ResourceNotFoundException;
import com.homebuild.backend.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    public Supplier getSupplierById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", id));
    }

    public List<Supplier> getSuppliersByCity(String city) {
        return supplierRepository.findByCityIgnoreCase(city);
    }

    @Transactional
    public Supplier createSupplier(SupplierDto dto) {
        Supplier supplier = new Supplier();
        supplier.setStoreName(dto.getStoreName());
        supplier.setCity(dto.getCity());
        supplier.setLocation(dto.getLocation());
        supplier.setAddress(dto.getAddress());
        supplier.setContactNumber(dto.getContactNumber());
        supplier.setEmail(dto.getEmail());
        supplier.setGstNumber(dto.getGstNumber());
        return supplierRepository.save(supplier);
    }
}
