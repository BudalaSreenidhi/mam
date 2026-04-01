package com.edutech.logisticsmanagementandtrackingsystem.Controller;

import com.edutech.logisticsmanagementandtrackingsystem.entity.Cargo;
import com.edutech.logisticsmanagementandtrackingsystem.service.CargoService;
import com.edutech.logisticsmanagementandtrackingsystem.service.CustomerService;
import com.edutech.logisticsmanagementandtrackingsystem.service.DriverService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/driver")
public class DriverController {

    private final DriverService driverService;
    private final CargoService cargoService;
    private final CustomerService customerService;

    @Autowired
    public DriverController(DriverService driverService,
                            CargoService cargoService,
                            CustomerService customerService) {
        this.driverService = driverService;
        this.cargoService = cargoService;
        this.customerService = customerService;
    }

    /* ================= VIEW ASSIGNED CARGOS ================= */

    @GetMapping("/cargo")
    public ResponseEntity<?> viewAssignedCargos(@RequestParam Long driverId) {
        try {
            List<Cargo> cargos = driverService.viewDriverCargos(driverId);
            return ResponseEntity.ok(cargos);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /* ================= PENDING CARGO REQUESTS ================= */

    @GetMapping("/pending-requests")
    public ResponseEntity<?> getPendingRequests(@RequestParam Long driverId) {
        try {
            List<Cargo> cargos = driverService.getPendingCargoRequests(driverId);
            return ResponseEntity.ok(cargos);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /* ================= ACCEPT CARGO ================= */

    @PostMapping("/accept-cargo")
    public ResponseEntity<?> acceptCargo(@RequestParam Long cargoId) {
        try {
            Cargo cargo = cargoService.acceptCargoByDriver(cargoId);
            return ResponseEntity.ok(cargo);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /* ================= UPDATE CARGO STATUS ================= */

    @PutMapping("/update-cargo-status")
    public ResponseEntity<?> updateCargoStatus(
            @RequestParam Long cargoId,
            @RequestParam String newStatus,
            @RequestParam(required = false) String deliveryNotes) {
        try {
            Cargo cargo = cargoService.updateCargoStatus(
                    cargoId,
                    newStatus,
                    deliveryNotes,
                    null
            );
            return ResponseEntity.ok(cargo);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /* ================= SIMPLE STATUS UPDATE ================= */

    @PutMapping("/update-status")
    public ResponseEntity<?> simpleStatusUpdate(
            @RequestParam Long cargoId,
            @RequestParam String newStatus) {
        try {
            cargoService.updateCargoStatus(cargoId, newStatus, null, null);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Status updated");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /* ================= VERIFY DELIVERY OTP ================= */

    @PostMapping("/verify-delivery-otp")
    public ResponseEntity<?> verifyDeliveryOtp(
            @RequestParam Long cargoId,
            @RequestParam String otp) {
        try {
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

    /* ================= DRIVER VERIFICATION STATUS ================= */

    @GetMapping("/verification-status")
    public ResponseEntity<?> getVerificationStatus(@RequestParam String username) {
        try {
            var driver = driverService.getDriverDetails(username);

            Map<String, Object> response = new HashMap<>();
            response.put("verificationStatus", driver.getVerificationStatus());
            response.put("isAvailable", driver.isAvailable());
            response.put("rejectionReason", driver.getRejectionReason());
            response.put("currentLocation", driver.getCurrentLocation());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}