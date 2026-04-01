package com.edutech.logisticsmanagementandtrackingsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.edutech.logisticsmanagementandtrackingsystem.entity.Business;
import com.edutech.logisticsmanagementandtrackingsystem.entity.User;
import com.edutech.logisticsmanagementandtrackingsystem.repository.BusinessRepository;
import com.edutech.logisticsmanagementandtrackingsystem.repository.UserRepository;

@Service
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;

    @Autowired
    public BusinessService(BusinessRepository businessRepository,
                           UserRepository userRepository) {
        this.businessRepository = businessRepository;
        this.userRepository = userRepository;
    }

    /* ================= REGISTER BUSINESS ================= */

    public Business registerBusiness(Business business) {
        return businessRepository.save(business);
    }

    /* ================= UPDATE BUSINESS DETAILS ================= */
    /**
     * Replaces BusinessDetailsRequest with direct Business update
     */
    public Business updateBusinessDetails(Business updatedBusiness, String username) {

        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Business business = businessRepository.findByname(username)
                .orElseThrow(() -> new RuntimeException("Business not found"));

        business.setBusinessName(updatedBusiness.getBusinessName());
        business.setLocation(updatedBusiness.getLocation());
        business.setContactNumber(updatedBusiness.getContactNumber());
        business.setBusinessType(updatedBusiness.getBusinessType());
        business.setDetailsCompleted(true);

        return businessRepository.save(business);
    }

    /* ================= CHECK DETAILS COMPLETION ================= */

    public boolean isDetailsCompleted(String username) {
        Business business = businessRepository.findByname(username)
                .orElseThrow(() -> new RuntimeException("Business not found"));
        return business.isDetailsCompleted();
    }

    /* ================= GET BUSINESS DETAILS ================= */

    public Business getBusinessDetails(String username) {
        return businessRepository.findByname(username)
                .orElseThrow(() -> new RuntimeException("Business not found"));
    }
}