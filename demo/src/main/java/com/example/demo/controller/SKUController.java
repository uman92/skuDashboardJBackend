package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.SKU;
import com.example.demo.dto.ValidationResponse;
import com.example.demo.service.SKUService;

@RestController
public class SKUController {

    private final SKUService skuService;

    @Autowired
    public SKUController(SKUService skuService) {
        this.skuService = skuService;
    }

    @PostMapping(value = "/validateSkus", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> validateSkus(@RequestBody List<SKU> skus) {
        if (skus == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Request body must be a JSON array of SKU records");
        }

        if (skus.size() > 50) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("A maximum of 50 records is allowed");
        }

        ValidationResponse response = skuService.validateSkus(skus);
        return ResponseEntity.ok(response);
    }
}


