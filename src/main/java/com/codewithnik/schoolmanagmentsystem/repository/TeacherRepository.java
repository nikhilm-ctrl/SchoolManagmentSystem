package com.codewithnik.schoolmanagmentsystem.repository;

import com.codewithnik.schoolmanagmentsystem.entity.Teacher;
import com.codewithnik.schoolmanagmentsystem.enums.Teacherstatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    Optional<Teacher> findByEmail(String email);

    Page<Teacher> findByStatus(Teacherstatus status, Pageable pageable);

    @Query("SELECT DISTINCT t FROM Teacher t " +
            "LEFT JOIN t.classes c " +
            "LEFT JOIN t.subjects s " +
            "WHERE (:className IS NULL OR c.name = :className) " +
            "AND (:subjectName IS NULL OR s.name = :subjectName)")
    Page<Teacher> findByFilters(
            @Param("className") String className,
            @Param("subjectName") String subjectName,
            Pageable pageable
    );

    @Query("SELECT DISTINCT t FROM Teacher t " +
            "JOIN t.classes c " +
            "WHERE c.name = :className")
    Page<Teacher> findByClassName(@Param("className") String className, Pageable pageable);

    @Query("SELECT DISTINCT t FROM Teacher t " +
            "JOIN t.subjects s " +
            "WHERE s.name = :subjectName")
    Page<Teacher> findBySubjectName(@Param("subjectName") String subjectName, Pageable pageable);
}