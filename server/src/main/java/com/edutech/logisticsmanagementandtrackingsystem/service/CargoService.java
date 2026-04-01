package com.edutech.logisticsmanagementandtrackingsystem.service;

import com.edutech.logisticsmanagementandtrackingsystem.entity.Business;
import com.edutech.logisticsmanagementandtrackingsystem.entity.Cargo;
import com.edutech.logisticsmanagementandtrackingsystem.entity.Driver;
import com.edutech.logisticsmanagementandtrackingsystem.repository.BusinessRepository;
import com.edutech.logisticsmanagementandtrackingsystem.repository.CargoRepository;
import com.edutech.logisticsmanagementandtrackingsystem.repository.DriverRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CargoService {

    private final CargoRepository cargoRepo;
    private final BusinessRepository businessRepo;
    private final DriverRepository driverRepo;

    @Autowired
    public CargoService(CargoRepository cargoRepo,
                        BusinessRepository businessRepo,
                        DriverRepository driverRepo) {
        this.cargoRepo = cargoRepo;
        this.businessRepo = businessRepo;
        this.driverRepo = driverRepo;
    }

    /* ================= CREATE CARGO ================= */

    public Cargo addCargo(Cargo cargo, String username) {

        Business business = businessRepo.findByname(username)
                .orElseThrow(() -> new EntityNotFoundException("Business not found"));

        cargo.setBusiness(business);
        cargo.setStatus("CREATED");

        return cargoRepo.save(cargo);
    }

    /* ================= GET CARGOS ================= */

    public List<Cargo> getCargoByBusiness(String username) {

        Business business = businessRepo.findByname(username)
                .orElseThrow(() -> new EntityNotFoundException("Business not found"));

        return cargoRepo.findByBusinessId(business.getId());
    }

    public List<Cargo> getBusinessCargos(String username) {
        return getCargoByBusiness(username);
    }

    /* ================= DRIVER AVAILABILITY ================= */

    public List<Driver> getAvailableDriversForLocation(String sourceLocation) {

        return driverRepo.findAll()
                .stream()
                .filter(d -> "APPROVED".equals(d.getVerificationStatus()))
                .filter(Driver::isAvailable)
                .filter(d -> {
                    if (sourceLocation == null || sourceLocation.isEmpty()) return true;
                    String location = d.getCurrentLocation() != null && !d.getCurrentLocation().isEmpty()
                            ? d.getCurrentLocation()
                            : d.getBaseLocation();
                    return sourceLocation.equalsIgnoreCase(location);
                })
                .collect(Collectors.toList());
    }

    /* ================= ASSIGN / ACCEPT ================= */

    public Cargo assignCargo(Long cargoId, Long driverId) {

        Cargo cargo = cargoRepo.findById(cargoId)
                .orElseThrow(() -> new EntityNotFoundException("Cargo not found"));

        Driver driver = driverRepo.findById(driverId)
                .orElseThrow(() -> new EntityNotFoundException("Driver not found"));

        if (!"APPROVED".equals(driver.getVerificationStatus())) {
            throw new RuntimeException("Driver not approved");
        }

        if (!driver.isAvailable()) {
            throw new RuntimeException("Driver not available");
        }

        cargo.setDriver(driver);
        cargo.setStatus("ASSIGNED");
        cargo.setRejectionReason(null);

        return cargoRepo.save(cargo);
    }

    public Cargo acceptCargoByDriver(Long cargoId) {

        Cargo cargo = cargoRepo.findById(cargoId)
                .orElseThrow(() -> new EntityNotFoundException("Cargo not found"));

        if (!"ASSIGNED".equals(cargo.getStatus())) {
            throw new RuntimeException("Cargo not in ASSIGNED status");
        }

        cargo.setStatus("ACCEPTED");

        Driver driver = cargo.getDriver();
        if (driver != null) {
            driver.setAvailable(false);
            driverRepo.save(driver);
        }

        return cargoRepo.save(cargo);
    }

    /* ================= UPDATE STATUS ================= */

    public Cargo updateCargoStatus(Long cargoId,
                                   String newStatus,
                                   String deliveryNotes,
                                   String ignoredDeliveryProof) {

        Cargo cargo = cargoRepo.findById(cargoId)
                .orElseThrow(() -> new EntityNotFoundException("Cargo not found"));

        cargo.setStatus(newStatus);
        cargo.setDeliveryNotes(deliveryNotes);

        return cargoRepo.save(cargo);
    }

    /* ================= APPROVE DELIVERY ================= */

    public Cargo approveDeliveryProof(Long cargoId,
                                      String status,
                                      String rejectionReason) {

        Cargo cargo = cargoRepo.findById(cargoId)
                .orElseThrow(() -> new EntityNotFoundException("Cargo not found"));

        if ("APPROVED".equals(status)) {
            cargo.setStatus("DELIVERED");
            cargo.setActualDeliveryDate(LocalDateTime.now());

            Driver driver = cargo.getDriver();
            if (driver != null) {
                driver.setAvailable(true);
                driver.setCurrentLocation(cargo.getDestinationLocation());
                driverRepo.save(driver);
            }
        } else {
            cargo.setStatus("IN_TRANSIT");
            cargo.setRejectionReason(rejectionReason);
        }

        return cargoRepo.save(cargo);
    }

    /* ================= SEARCH ================= */

    public List<Cargo> searchBusinessCargos(String username, String keyword) {

        Business business = businessRepo.findByname(username)
                .orElseThrow(() -> new RuntimeException("Business not found"));

        Long cargoId = null;
        try {
            cargoId = Long.parseLong(keyword);
        } catch (NumberFormatException ignored) {}

        return cargoRepo.searchBusinessCargo(
                business.getId(),
                keyword,
                cargoId
        );
    }
}