package com.edutech.logisticsmanagementandtrackingsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.edutech.logisticsmanagementandtrackingsystem.entity.Cargo;
import com.edutech.logisticsmanagementandtrackingsystem.entity.Driver;
import com.edutech.logisticsmanagementandtrackingsystem.entity.User;
import com.edutech.logisticsmanagementandtrackingsystem.repository.CargoRepository;
import com.edutech.logisticsmanagementandtrackingsystem.repository.DriverRepository;
import com.edutech.logisticsmanagementandtrackingsystem.repository.UserRepository;

import javax.persistence.EntityNotFoundException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DriverService {

    private final DriverRepository driverRepository;
    private final CargoRepository cargoRepository;
    private final UserRepository userRepository;

    @Autowired
    public DriverService(DriverRepository driverRepository,
                         CargoRepository cargoRepository,
                         UserRepository userRepository) {
        this.driverRepository = driverRepository;
        this.cargoRepository = cargoRepository;
        this.userRepository = userRepository;
    }

    /* ================= CREATE DRIVER ================= */

    public Driver createDriver(Driver driver) {
        return driverRepository.save(driver);
    }

    /* ================= DRIVER LISTS ================= */

    /** Approved & available drivers */
    public List<Driver> getAllDrivers() {
        return driverRepository.findAll()
                .stream()
                .filter(d -> "APPROVED".equals(d.getVerificationStatus()))
                .filter(Driver::isAvailable)
                .collect(Collectors.toList());
    }

    /** Approved drivers (for business) */
    public List<Driver> getAllDriversForBusiness() {
        return driverRepository.findAll()
                .stream()
                .filter(d -> "APPROVED".equals(d.getVerificationStatus()))
                .collect(Collectors.toList());
    }

    /** Drivers by location */
    public List<Driver> getDriversByLocation(String location) {
        return driverRepository.findAll()
                .stream()
                .filter(d -> "APPROVED".equals(d.getVerificationStatus()))
                .filter(Driver::isAvailable)
                .filter(d -> {
                    String driverLocation =
                            d.getCurrentLocation() != null
                                    ? d.getCurrentLocation()
                                    : d.getBaseLocation();
                    return driverLocation != null &&
                           driverLocation.equalsIgnoreCase(location);
                })
                .collect(Collectors.toList());
    }

    /** All drivers (admin use) */
    public List<Driver> getAllDriversForAdmin() {
        return driverRepository.findAll();
    }

    /** Pending verification */
    public List<Driver> getPendingDrivers() {
        return driverRepository.findAll()
                .stream()
                .filter(d -> "PENDING".equals(d.getVerificationStatus()))
                .collect(Collectors.toList());
    }

    /* ================= DRIVER CARGOS ================= */

    public List<Cargo> viewDriverCargos(Long driverUserId) {

        User user = userRepository.findById(driverUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Driver driver = driverRepository.findByName(user.getUsername());
        if (driver == null) {
            throw new EntityNotFoundException("Driver not found");
        }

        if (!"APPROVED".equals(driver.getVerificationStatus())) {
            throw new RuntimeException("Driver not approved yet");
        }

        return cargoRepository.findByDriverId(driver.getId());
    }

    public List<Cargo> getPendingCargoRequests(Long driverUserId) {

        User user = userRepository.findById(driverUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Driver driver = driverRepository.findByName(user.getUsername());
        if (driver == null) {
            throw new EntityNotFoundException("Driver not found");
        }

        if (!"APPROVED".equals(driver.getVerificationStatus())) {
            throw new RuntimeException("Driver not approved yet");
        }

        return cargoRepository.findByDriverId(driver.getId())
                .stream()
                .filter(c -> "ASSIGNED".equals(c.getStatus()))
                .collect(Collectors.toList());
    }

    /* ================= UPDATE CARGO STATUS ================= */

    public boolean updateCargoStatus(Long cargoId, String newStatus) {

        Cargo cargo = cargoRepository.findById(cargoId)
                .orElseThrow(() ->
                        new EntityNotFoundException(cargoId + " not found"));

        Driver driver = cargo.getDriver();
        if (driver != null &&
            !"APPROVED".equals(driver.getVerificationStatus())) {
            throw new RuntimeException("Driver not approved");
        }

        cargo.setStatus(newStatus);
        cargoRepository.save(cargo);
        return true;
    }

    /* ================= DRIVER DETAILS ================= */

    /**
     * Update driver details (DTO removed)
     */
    public Driver updateDriverDetails(Driver updatedDriver, String username) {

        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Driver driver = driverRepository.findByName(username);
        if (driver == null) {
            throw new RuntimeException("Driver not found");
        }

        driver.setLicenseNumber(updatedDriver.getLicenseNumber());
        driver.setVehicleType(updatedDriver.getVehicleType());
        driver.setVehicleNumber(updatedDriver.getVehicleNumber());
        driver.setContactNumber(updatedDriver.getContactNumber());
        driver.setBaseLocation(updatedDriver.getBaseLocation());

        if (driver.getCurrentLocation() == null) {
            driver.setCurrentLocation(updatedDriver.getBaseLocation());
        }

        driver.setDetailsCompleted(true);

        if (driver.getVerificationStatus() == null ||
            "REJECTED".equals(driver.getVerificationStatus())) {
            driver.setVerificationStatus("PENDING");
            driver.setAvailable(false);
        }

        return driverRepository.save(driver);
    }

    /* ================= DRIVER STATUS ================= */

    public boolean isDetailsCompleted(String username) {
        Driver driver = driverRepository.findByName(username);
        if (driver == null) {
            throw new RuntimeException("Driver not found");
        }
        return driver.isDetailsCompleted();
    }

    public Driver getDriverDetails(String username) {
        Driver driver = driverRepository.findByName(username);
        if (driver == null) {
            throw new RuntimeException("Driver not found");
        }
        return driver;
    }

    /* ================= TOGGLE AVAILABILITY ================= */

    public Driver toggleAvailability(String username) {

        Driver driver = driverRepository.findByName(username);
        if (driver == null) {
            throw new RuntimeException("Driver not found");
        }

        if (!"APPROVED".equals(driver.getVerificationStatus())) {
            throw new RuntimeException("Only approved drivers can change availability");
        }

        List<Cargo> activeCargos =
                cargoRepository.findByDriverId(driver.getId())
                        .stream()
                        .filter(c -> {
                            String status = c.getStatus();
                            return "ACCEPTED".equals(status)
                                    || "PICKED_UP".equals(status)
                                    || "IN_TRANSIT".equals(status)
                                    || "AWAITING_OTP".equals(status);
                        })
                        .collect(Collectors.toList());

        if (!activeCargos.isEmpty()) {
            throw new RuntimeException(
                "Cannot change availability while active deliveries exist"
            );
        }

        driver.setAvailable(!driver.isAvailable());
        return driverRepository.save(driver);
    }
}