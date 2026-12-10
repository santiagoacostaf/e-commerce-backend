package io.com.ecommercethomas.controller;

import io.com.ecommercethomas.dto.TopProductDTO;
import io.com.ecommercethomas.dto.TopUserDTO;
import io.com.ecommercethomas.model.Product;
import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/active-products")
    public ResponseEntity<List<Product>> getActiveProducts() {
        return ResponseEntity.ok(reportService.getActiveProducts());
    }

    @GetMapping("/top-selling")
    public ResponseEntity<List<TopProductDTO>> getTopSellingProducts() {
        return ResponseEntity.ok(reportService.getTopSellingProducts());
    }

    @GetMapping("/frequent-customers")
    public ResponseEntity<List<TopUserDTO>> getTopFrequentCustomers() {
        return ResponseEntity.ok(reportService.getTopFrequentCustomers());
    }
}
