package com.re.coursecatalog;

import com.re.coursecatalog.entity.Course;
import com.re.coursecatalog.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CourseControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CourseRepository courseRepository;

    @BeforeEach
    void setUp() throws Exception {
        courseRepository.deleteAll();
        Files.createDirectories(Path.of("target/test-uploads"));
    }

    @Test
    void createAndGetCourse() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Spring Boot API",
                                  "description": "REST API course",
                                  "price": 299.0
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.imageUrl", nullValue()))
                .andExpect(jsonPath("$.name").value("Spring Boot API"));

        mockMvc.perform(get("/api/courses").param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void getMissingCourseReturns404() throws Exception {
        mockMvc.perform(get("/api/courses/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void putAndPatchCourse() throws Exception {
        Course course = courseRepository.save(new Course("Java", "Core Java", 100.0));

        mockMvc.perform(put("/api/courses/{id}", course.getId())
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Java Web Service",
                                  "description": "Spring Boot",
                                  "price": 200.0
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Java Web Service"))
                .andExpect(jsonPath("$.price").value(200.0));

        mockMvc.perform(patch("/api/courses/{id}", course.getId())
                        .contentType("application/json")
                        .content("""
                                {
                                  "price": 249.0
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(249.0));
    }

    @Test
    void uploadAndDeleteCourseImage() throws Exception {
        Course course = courseRepository.save(new Course("React", "Frontend", 150.0));
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "course.png",
                "image/png",
                "fake image".getBytes()
        );

        mockMvc.perform(multipart("/api/courses/{id}/image", course.getId()).file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imageUrl").exists());

        mockMvc.perform(delete("/api/courses/{id}/image", course.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void invalidImageTypeReturns400() throws Exception {
        Course course = courseRepository.save(new Course("React", "Frontend", 150.0));
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "course.txt",
                "text/plain",
                "not image".getBytes()
        );

        mockMvc.perform(multipart("/api/courses/{id}/image", course.getId()).file(file))
                .andExpect(status().isBadRequest());
    }
}
