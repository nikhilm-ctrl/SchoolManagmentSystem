package com.codewithnik.schoolmanagmentsystem.repository;

import com.codewithnik.schoolmanagmentsystem.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClassRepository extends JpaRepository<SchoolClass, Long> {

    Optional<SchoolClass> findByName(String name);
}