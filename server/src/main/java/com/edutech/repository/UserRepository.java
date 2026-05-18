package com.edutech.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.edutech.entity.Role;
import com.edutech.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

     @Query("SELECT u FROM User u WHERE u.username = :username")
     Optional<User> findByUsername(@Param("username") String username);

     @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.username = :username")
     boolean existsByUsername(@Param("username") String username);

     @Query("SELECT u FROM User u WHERE u.username = :username")
     Optional<User> findByUsernameWithRoles(@Param("username") String username);

     List<User> findByRole(Role role);

     // 🆕 Get all unique company names (for driver registration dropdown)
     @Query("SELECT DISTINCT u.companyName FROM User u WHERE u.role = 'ADMIN' AND u.companyName IS NOT NULL AND u.companyName <> ''")
     List<String> findDistinctCompanyNames();
}