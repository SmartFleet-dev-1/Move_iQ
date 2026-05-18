package com.edutech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.edutech.entity.Driver;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

     @Query("SELECT d FROM Driver d WHERE LOWER(d.driverName) LIKE LOWER(CONCAT('%', :name, '%'))")
     List<Driver> findByNameIgnoreCase(@Param("name") String name);

     @Query("SELECT d FROM Driver d WHERE d.availabilityStatus = :status")
     List<Driver> findByAvailabilityStatus(@Param("status") String status);

     @Query("SELECT d FROM Driver d ORDER BY d.experienceYears ASC")
     List<Driver> findAllSortedByExperienceAsc();

     @Query("SELECT d FROM Driver d ORDER BY d.experienceYears DESC")
     List<Driver> findAllSortedByExperienceDesc();

     @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM Driver d WHERE d.licenseNumber = :licenseNumber")
     boolean existsByLicenseNumber(@Param("licenseNumber") String licenseNumber);

     @Query("SELECT d FROM Driver d WHERE d.licenseNumber = :licenseNumber")
     Optional<Driver> findByLicenseNumber(@Param("licenseNumber") String licenseNumber);

     Optional<Driver> findByUsername(String username);

     // 🆕 Company-filtered
     List<Driver> findByCompanyName(String companyName);
}