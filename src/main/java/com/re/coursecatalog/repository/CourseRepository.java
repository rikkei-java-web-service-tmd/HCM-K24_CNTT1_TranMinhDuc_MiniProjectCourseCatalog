package com.re.coursecatalog.repository;

import com.re.coursecatalog.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
