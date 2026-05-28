package com.re.coursecatalog.service;

import com.re.coursecatalog.dto.CourseRequestDTO;
import com.re.coursecatalog.dto.CourseResponseDTO;
import com.re.coursecatalog.entity.Course;
import com.re.coursecatalog.exception.FileStorageException;
import com.re.coursecatalog.exception.ResourceNotFoundException;
import com.re.coursecatalog.repository.CourseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final FileStorageService fileStorageService;

    public CourseService(CourseRepository courseRepository, FileStorageService fileStorageService) {
        this.courseRepository = courseRepository;
        this.fileStorageService = fileStorageService;
    }

    public Page<CourseResponseDTO> getAllCourses(Pageable pageable) {
        return courseRepository.findAll(pageable).map(this::toResponse);
    }

    public CourseResponseDTO getCourseById(Long id) {
        return toResponse(findCourse(id));
    }

    @Transactional
    public CourseResponseDTO createCourse(CourseRequestDTO request) {
        Course course = new Course(request.getName(), request.getDescription(), request.getPrice());
        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public CourseResponseDTO updateCourse(Long id, CourseRequestDTO request) {
        Course course = findCourse(id);
        course.setName(request.getName());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public CourseResponseDTO patchCourse(Long id, Map<String, Object> updates) {
        Course course = findCourse(id);

        updates.forEach((field, value) -> {
            switch (field) {
                case "name" -> course.setName(validateName(value));
                case "description" -> course.setDescription(value == null ? null : value.toString());
                case "price" -> course.setPrice(validatePrice(value));
                case "id", "imageUrl" -> throw new IllegalArgumentException(field + " cannot be updated here");
                default -> throw new IllegalArgumentException("Unknown field: " + field);
            }
        });

        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = findCourse(id);
        fileStorageService.deleteImage(course.getImageUrl());
        courseRepository.delete(course);
    }

    @Transactional
    public CourseResponseDTO uploadCourseImage(Long id, MultipartFile file) {
        Course course = findCourse(id);
        String oldImageUrl = course.getImageUrl();
        String newImageUrl = fileStorageService.storeImage(file);

        if (oldImageUrl != null && !oldImageUrl.isBlank()) {
            fileStorageService.deleteImage(oldImageUrl);
        }

        course.setImageUrl(newImageUrl);
        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourseImage(Long id) {
        Course course = findCourse(id);
        if (course.getImageUrl() == null || course.getImageUrl().isBlank()) {
            throw new FileStorageException("Course does not have an image");
        }

        fileStorageService.deleteImage(course.getImageUrl());
        course.setImageUrl(null);
        courseRepository.save(course);
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    }

    private CourseResponseDTO toResponse(Course course) {
        return new CourseResponseDTO(
                course.getId(),
                course.getName(),
                course.getDescription(),
                course.getPrice(),
                course.getImageUrl()
        );
    }

    private String validateName(Object value) {
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException("Course name is required");
        }
        return value.toString();
    }

    private Double validatePrice(Object value) {
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("Course price must be a number");
        }

        double price = number.doubleValue();
        if (price <= 0) {
            throw new IllegalArgumentException("Course price must be greater than 0");
        }
        return price;
    }
}
