package com.example.collabplatform.repository;

import com.example.collabplatform.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {


    boolean existsByUserId(Long userId);


    Admin findByUserId(Long userId);

}
