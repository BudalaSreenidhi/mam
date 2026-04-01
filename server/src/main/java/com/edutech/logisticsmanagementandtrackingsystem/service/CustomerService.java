package com.edutech.logisticsmanagementandtrackingsystem.service;

import javax.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.edutech.logisticsmanagementandtrackingsystem.entity.Cargo;
import com.edutech.logisticsmanagementandtrackingsystem.entity.Customer;
import com.edutech.logisticsmanagementandtrackingsystem.entity.Driver;
import com.edutech.logisticsmanagementandtrackingsystem.entity.User;
import com.edutech.logisticsmanagementandtrackingsystem.repository.CargoRepository;
import com.edutech.logisticsmanagementandtrackingsystem.repository.CustomerRepository;
import com.edutech.logisticsmanagementandtrackingsystem.repository.DriverRepository;
import com.edutech.logisticsmanagementandtrackingsystem.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CargoRepository cargoRepository;
    private final UserRepository userRepository;
    private final DriverRepository driverRepository;

    @Autowired
    public CustomerService(CustomerRepository customerRepository,
                           CargoRepository cargoRepository,
                           UserRepository userRepository,
                           DriverRepository driverRepository) {
        this.customerRepository = customerRepository;
        this.cargoRepository = cargoRepository;
        this.userRepository = userRepository;
        this.driverRepository = driverRepository;
    }

    /* ================= CREATE CUSTOMER ================= */

    public Customer createCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    /* ================= VIEW CARGO STATUS ================= */

    public Cargo viewCargoStatus(Long cargoId) {
        return cargoRepository.findById(cargoId)
                .orElseThrow(() -> new EntityNotFoundException("Cargo not found"));
    }

    /* ================= GET CARGOS BY CUSTOMER EMAIL ================= */

    public List<Cargo> getCargosByCustomerEmail(String email) {
        return cargoRepository.findAll()
                .stream()
                .filter(c -> email.equalsIgnoreCase(c.getCustomerEmail()))
                .collect(Collectors.toList());
    }

    /* ================= SEARCH CUSTOMER CARGOS ================= */

    public List<Cargo> searchCustomerCargos(String email, String keyword) {

        String lowerKeyword = keyword.toLowerCase();

        return cargoRepository.findAll()
                .stream()
                .filter(c -> email == null || email.equalsIgnoreCase(c.getCustomerEmail()))
                .filter(c ->
                        (c.getTrackingNumber() != null && c.getTrackingNumber().toLowerCase().contains(lowerKeyword)) ||
                        (c.getContent() != null && c.getContent().toLowerCase().contains(lowerKeyword)) ||
                        (c.getStatus() != null && c.getStatus().toLowerCase().contains(lowerKeyword))
                )
                .collect(Collectors.toList());
    }

    /* ================= GET CARGO BY TRACKING NUMBER ================= */

    public Cargo getCargoByTrackingNumber(String trackingNumber) {
        return cargoRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() ->
                        new EntityNotFoundException("Cargo not found with tracking number: " + trackingNumber)
                );
    }

    /* ================= VERIFY DELIVERY OTP (EMAIL REMOVED) ================= */

    public boolean verifyDeliveryOtp(Long cargoId, String otp) {

        Cargo cargo = cargoRepository.findById(cargoId)
                .orElseThrow(() -> new EntityNotFoundException("Cargo not found"));

        if (cargo.getDeliveryOtp() != null && cargo.getDeliveryOtp().equals(otp)) {

            cargo.setOtpVerified(true);
            cargo.setStatus("DELIVERED");
            cargo.setActualDeliveryDate(LocalDateTime.now());

            Driver driver = cargo.getDriver();
            if (driver != null) {
                driver.setCurrentLocation(cargo.getDestinationLocation());
                driver.setAvailable(true);
                driverRepository.save(driver);
            }

            cargoRepository.save(cargo);
            return true;
        }

        return false;
    }

    /* ================= UPDATE CUSTOMER DETAILS (DTO REMOVED) ================= */

    public Customer updateCustomerDetails(Customer updatedCustomer, String username) {

        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Customer customer = customerRepository.findByName(username);
        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }

        customer.setContactNumber(updatedCustomer.getContactNumber());
        customer.setAlternativeContactNumber(updatedCustomer.getAlternativeContactNumber());
        customer.setAddress(updatedCustomer.getAddress());
        customer.setLocation(updatedCustomer.getLocation());
        customer.setDetailsCompleted(true);

        return customerRepository.save(customer);
    }

    /* ================= CHECK DETAILS COMPLETION ================= */

    public boolean isDetailsCompleted(String username) {
        Customer customer = customerRepository.findByName(username);
        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }
        return customer.isDetailsCompleted();
    }

    /* ================= GET CUSTOMER DETAILS ================= */

    public Customer getCustomerDetails(String username) {
        Customer customer = customerRepository.findByName(username);
        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }
        return customer;
    }
}