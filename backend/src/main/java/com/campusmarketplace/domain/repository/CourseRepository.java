package com.campusmarketplace.domain.repository;

import com.campusmarketplace.domain.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    // Find by course code
    Optional<Course> findByCourseCode(String courseCode);

    // Find all active courses
    @Query("SELECT c FROM Course c WHERE c.isActive = true ORDER BY c.department ASC, c.courseCode ASC")
    List<Course> findAllActive();

    // Find courses by department
    @Query("SELECT c FROM Course c WHERE c.department = :department AND c.isActive = true ORDER BY c.courseCode ASC")
    List<Course> findByDepartment(@Param("department") String department);

    // Search courses by code or name
    @Query("SELECT c FROM Course c WHERE " +
           "(LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(c.courseName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(c.department) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND c.isActive = true " +
           "ORDER BY c.department ASC, c.courseCode ASC")
    List<Course> search(@Param("search") String search);

    // Check if course code exists
    boolean existsByCourseCode(String courseCode);

    // Count listings for a course (will be used when listings are implemented)
    // @Query("SELECT COUNT(l) FROM Listing l WHERE l.course.id = :courseId AND l.status = 'ACTIVE'")
    // long countActiveListingsByCourseId(@Param("courseId") Long courseId);
}

