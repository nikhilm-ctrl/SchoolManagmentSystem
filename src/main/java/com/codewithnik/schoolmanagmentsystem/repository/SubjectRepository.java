package com.codewithnik.schoolmanagmentsystem.repository;


import com.codewithnik.schoolmanagmentsystem.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {

    Optional<Subject> findByName(String name);

    Optional<Subject> findByCode(String code);
}