package com.edutech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.edutech.entity.Vehicle;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

     @Query("SELECT v FROM Vehicle v WHERE v.vehicleNumber = :vehicleNumber")
     Optional<Vehicle> findByVehicleNumber(@Param("vehicleNumber") String vehicleNumber);

     @Query("SELECT v FROM Vehicle v WHERE LOWER(v.brand) LIKE LOWER(CONCAT('%', :brand, '%'))")
     List<Vehicle> findByBrandIgnoreCase(@Param("brand") String brand);

     @Query("SELECT v FROM Vehicle v WHERE v.status = :status")
     List<Vehicle> findByStatus(@Param("status") String status);

     @Query("SELECT v FROM Vehicle v ORDER BY v.manufacturingYear ASC")
     List<Vehicle> findAllSortedByYearAsc();

     @Query("SELECT v FROM Vehicle v ORDER BY v.manufacturingYear DESC")
     List<Vehicle> findAllSortedByYearDesc();

     @Query("SELECT v FROM Vehicle v ORDER BY v.mileage ASC")
     List<Vehicle> findAllSortedByMileageAsc();

     @Query("SELECT v FROM Vehicle v ORDER BY v.mileage DESC")
     List<Vehicle> findAllSortedByMileageDesc();

     @Query("SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END FROM Vehicle v WHERE v.vehicleNumber = :vehicleNumber")
     boolean existsByVehicleNumber(@Param("vehicleNumber") String vehicleNumber);

     List<Vehicle> findByDriverDriverId(Long driverId);

     // 🆕 Company-filtered queries
     List<Vehicle> findByCompanyName(String companyName);
}