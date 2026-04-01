package com.edutech.logisticsmanagementandtrackingsystem.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.edutech.logisticsmanagementandtrackingsystem.entity.Driver;
@Repository
public interface DriverRepository extends JpaRepository<Driver,Long> {
        public Driver findByName(String name);

}
