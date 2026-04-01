package com.edutech.logisticsmanagementandtrackingsystem.Controller;

import com.edutech.logisticsmanagementandtrackingsystem.entity.Cargo;
import com.edutech.logisticsmanagementandtrackingsystem.entity.Driver;
import com.edutech.logisticsmanagementandtrackingsystem.service.CargoService;
import com.edutech.logisticsmanagementandtrackingsystem.service.DriverService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/business")
public class BusinessController {

    private final CargoService cargoService;
    private final DriverService driverService;

    @Autowired
    public BusinessController(CargoService cargoService,
                              DriverService driverService) {
        this.cargoService = cargoService;
        this.driverService = driverService;
    }

    /* ================= CREATE CARGO ================= */

    @PostMapping("/cargo")
    public ResponseEntity<?> addCargo(
            @RequestBody Cargo cargo,
            Principal principal) {
        try {
            Cargo savedCargo = cargoService.addCargo(
                    cargo,
                    principal.getName()
            );
            return new ResponseEntity<>(savedCargo, HttpStatus.CREATED);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /* ================= VIEW BUSINESS CARGOS ================= */

    @GetMapping("/cargo")
    public ResponseEntity<List<Cargo>> viewBusinessCargo(Authentication auth) {
        return ResponseEntity.ok(
                cargoService.getCargoByBusiness(auth.getName())
        );
    }

    /* ================= VIEW DRIVERS (FILTERED) ================= */

    @GetMapping("/drivers")
    public ResponseEntity<List<Map<String, Object>>> getAllDrivers() {

        List<Driver> drivers = driverService.getAllDriversForBusiness();

        List<Map<String, Object>> driverList = drivers.stream()
                .map(d -> {
                    Map<String, Object> info = new HashMap<>();
                    info.put("id", d.getId());
                    info.put("name", d.getName());
                    info.put("email", d.getEmail());
                    info.put("vehicleType", d.getVehicleType());
                    info.put("vehicleNumber", d.getVehicleNumber());
                    info.put("contactNumber", d.getContactNumber());
                    info.put("currentLocation", d.getCurrentLocation());
                    info.put("baseLocation", d.getBaseLocation());
                    info.put("available", d.isAvailable());
                    info.put("verificationStatus", d.getVerificationStatus());
                    return info;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(driverList);
    }

    /* ================= AVAILABLE DRIVERS ================= */

    @GetMapping("/available-drivers")
    public ResponseEntity<List<Driver>> getAvailableDrivers(
            @RequestParam(required = false) String sourceLocation) {

        if (sourceLocation != null && !sourceLocation.isEmpty()) {
            return ResponseEntity.ok(
                    cargoService.getAvailableDriversForLocation(sourceLocation)
            );
        }

        return ResponseEntity.ok(driverService.getAllDrivers());
    }

    /* ================= ASSIGN CARGO ================= */

    @PostMapping("/assign-cargo")
    public ResponseEntity<?> assignCargoToDriver(
            @RequestParam Long cargoId,
            @RequestParam Long driverId) {

        try {
            Cargo cargo = cargoService.assignCargo(cargoId, driverId);
            return ResponseEntity.ok(cargo);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /* ================= APPROVE / REJECT DELIVERY ================= */

    @PostMapping("/approve-delivery")
    public ResponseEntity<?> approveDeliveryProof(
            @RequestParam Long cargoId,
            @RequestParam String status,
            @RequestParam(required = false) String rejectionReason) {

        try {
            Cargo cargo = cargoService.approveDeliveryProof(
                    cargoId,
                    status,
                    rejectionReason
            );
            return ResponseEntity.ok(cargo);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /* ================= MY CARGOS ================= */

    @GetMapping("/my-cargos")
    public ResponseEntity<List<Cargo>> viewMyCargos(Authentication auth) {
        return ResponseEntity.ok(
                cargoService.getBusinessCargos(auth.getName())
        );
    }

    /* ================= SEARCH CARGO ================= */

    @GetMapping("/search-cargo")
    public ResponseEntity<List<Cargo>> searchCargo(
            @RequestParam String keyword,
            Authentication auth) {

        return ResponseEntity.ok(
                cargoService.searchBusinessCargos(auth.getName(), keyword)
        );
    }

    /* ================= PENDING APPROVALS ================= */

    @GetMapping("/pending-approvals")
    public ResponseEntity<List<Cargo>> getPendingApprovals(Authentication auth) {

        List<Cargo> pendingApprovals =
                cargoService.getBusinessCargos(auth.getName())
                        .stream()
                        .filter(c -> "AWAITING_APPROVAL".equals(c.getStatus()))
                        .collect(Collectors.toList());

        return ResponseEntity.ok(pendingApprovals);
    }
}