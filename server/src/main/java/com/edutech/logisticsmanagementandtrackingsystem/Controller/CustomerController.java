package com.edutech.logisticsmanagementandtrackingsystem.Controller;

import com.edutech.logisticsmanagementandtrackingsystem.entity.Cargo;
import com.edutech.logisticsmanagementandtrackingsystem.service.CustomerService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final CustomerService customerService;

    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /* ================= VIEW CARGO STATUS BY ID ================= */

    @GetMapping("/cargo-status")
    public ResponseEntity<Cargo> viewCargoStatus(@RequestParam Long cargoId) {
        try {
            Cargo cargo = customerService.viewCargoStatus(cargoId);
            return ResponseEntity.ok(cargo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /* ================= GET CUSTOMER CARGOS BY EMAIL ================= */

    @GetMapping("/my-cargos")
    public ResponseEntity<?> getMyCargos(@RequestParam String email) {
        try {
            List<Cargo> cargos = customerService.getCargosByCustomerEmail(email);
            return ResponseEntity.ok(cargos);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /* ================= SEARCH CUSTOMER CARGOS ================= */

    @GetMapping("/search-cargo")
    public ResponseEntity<?> searchCargo(
            @RequestParam(required = false) String email,
            @RequestParam String keyword) {
        try {
            List<Cargo> cargos = customerService.searchCustomerCargos(email, keyword);
            return ResponseEntity.ok(cargos);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /* ================= TRACK CARGO BY TRACKING NUMBER ================= */

    @GetMapping("/track-by-number")
    public ResponseEntity<?> trackByNumber(@RequestParam String trackingNumber) {
        try {
            Cargo cargo = customerService.getCargoByTrackingNumber(trackingNumber);
            return ResponseEntity.ok(cargo);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    /* ================= VERIFY DELIVERY OTP ================= */

    @PostMapping("/verify-delivery-otp")
    public ResponseEntity<?> verifyDeliveryOtp(@RequestBody Map<String, String> request) {
        try {
            Long cargoId = Long.parseLong(request.get("cargoId"));
            String otp = request.get("otp");

            boolean verified = customerService.verifyDeliveryOtp(cargoId, otp);

            if (verified) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "Delivery verified successfully");
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Invalid OTP");
                return ResponseEntity.badRequest().body(error);
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}