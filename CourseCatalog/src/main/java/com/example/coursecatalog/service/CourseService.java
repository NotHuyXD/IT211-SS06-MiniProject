package com.example.coursecatalog.service;

import com.example.coursecatalog.dto.CourseRequestDTO;
import com.example.coursecatalog.dto.CourseResponseDTO;
import com.example.coursecatalog.entity.Course;
import com.example.coursecatalog.exception.BadRequestException;
import com.example.coursecatalog.exception.ResourceNotFoundException;
import com.example.coursecatalog.repository.CourseRepository;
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
        return courseRepository.findAll(pageable).map(this::toResponseDTO);
    }

    public CourseResponseDTO getCourseById(Long id) {
        Course course = findCourseOrThrow(id);
        return toResponseDTO(course);
    }

    public CourseResponseDTO createCourse(CourseRequestDTO requestDTO) {
        Course course = new Course();
        course.setName(requestDTO.getName());
        course.setDescription(requestDTO.getDescription());
        course.setPrice(requestDTO.getPrice());
        course.setImageUrl(null);

        Course savedCourse = courseRepository.save(course);
        return toResponseDTO(savedCourse);
    }

    public CourseResponseDTO updateCourseFull(Long id, CourseRequestDTO requestDTO) {
        Course course = findCourseOrThrow(id);

        course.setName(requestDTO.getName());
        course.setDescription(requestDTO.getDescription());
        course.setPrice(requestDTO.getPrice());
        // PUT cập nhật toàn bộ dữ liệu text nhưng giữ nguyên imageUrl cũ theo yêu cầu đề bài.

        Course savedCourse = courseRepository.save(course);
        return toResponseDTO(savedCourse);
    }

    public CourseResponseDTO updateCoursePartial(Long id, Map<String, Object> updates) {
        Course course = findCourseOrThrow(id);

        if (updates.containsKey("id") || updates.containsKey("imageUrl")) {
            throw new BadRequestException("Không được cập nhật id hoặc imageUrl bằng PATCH.");
        }

        if (updates.containsKey("name")) {
            Object nameValue = updates.get("name");
            if (nameValue == null || nameValue.toString().isBlank()) {
                throw new BadRequestException("Tên khóa học không được để trống.");
            }
            course.setName(nameValue.toString());
        }

        if (updates.containsKey("description")) {
            Object descriptionValue = updates.get("description");
            course.setDescription(descriptionValue == null ? null : descriptionValue.toString());
        }

        if (updates.containsKey("price")) {
            Double price = parsePrice(updates.get("price"));
            if (price <= 0) {
                throw new BadRequestException("Giá khóa học phải lớn hơn 0.");
            }
            course.setPrice(price);
        }

        Course savedCourse = courseRepository.save(course);
        return toResponseDTO(savedCourse);
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = findCourseOrThrow(id);

        if (course.getImageUrl() != null && !course.getImageUrl().isBlank()) {
            fileStorageService.deleteFileByUrl(course.getImageUrl());
        }

        courseRepository.delete(course);
    }

    public CourseResponseDTO uploadCourseImage(Long id, MultipartFile file) {
        Course course = findCourseOrThrow(id);
        String imageUrl = fileStorageService.storeCourseImage(file, course.getImageUrl());
        course.setImageUrl(imageUrl);

        Course savedCourse = courseRepository.save(course);
        return toResponseDTO(savedCourse);
    }

    public CourseResponseDTO deleteCourseImage(Long id) {
        Course course = findCourseOrThrow(id);

        if (course.getImageUrl() == null || course.getImageUrl().isBlank()) {
            throw new BadRequestException("Khóa học hiện không có ảnh đại diện để xóa.");
        }

        fileStorageService.deleteFileByUrl(course.getImageUrl());
        course.setImageUrl(null);

        Course savedCourse = courseRepository.save(course);
        return toResponseDTO(savedCourse);
    }

    private Course findCourseOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học có id = " + id));
    }

    private CourseResponseDTO toResponseDTO(Course course) {
        return new CourseResponseDTO(
                course.getId(),
                course.getName(),
                course.getDescription(),
                course.getPrice(),
                course.getImageUrl()
        );
    }

    private Double parsePrice(Object value) {
        if (value == null) {
            throw new BadRequestException("Giá khóa học không được để trống.");
        }

        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            throw new BadRequestException("Giá khóa học phải là số hợp lệ.");
        }
    }
}
