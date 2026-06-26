package com.dv16888.www.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dv16888.www.dto.CustomerDataRequest;
import com.dv16888.www.entity.CustomerData;
import com.dv16888.www.repository.CustomerDataRepository;

@RestController
@RequestMapping("/api")
public class CustomerDataController {

    @Autowired
    private CustomerDataRepository repository;

    @PostMapping("/customer")
    public ResponseEntity<String> saveOrUpdateCustomerData(@RequestBody CustomerDataRequest request) {
        // Try to find existing customer data by customerId
        CustomerData existingData = repository.findByCustomerId(request.getCustomerId());

        if (existingData != null) {
            // Update existing record
            existingData.setValue(request.getValue());
            repository.save(existingData);
            return ResponseEntity.ok("Updated successfully");
        } else {
            // Create new record
            CustomerData newData = new CustomerData();
            newData.setCustomerId(request.getCustomerId());
            newData.setValue(request.getValue());
            repository.save(newData);
            return ResponseEntity.ok("Saved successfully");
        }
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<CustomerData> getCustomerData(@PathVariable String customerId) {
        CustomerData data = repository.findByCustomerId(customerId);

        if (data != null) {
            return ResponseEntity.ok(data);
        } else {
            return ResponseEntity.ok(new CustomerData());
        }
    }
}
