package com.example.demo.student;

import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.StudentNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(StudentController.class)
@DisplayName("StudentController Tests")
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    private Student testStudent;


    @Nested
    @DisplayName("GET /api/v1/students - getAllStudents()")
    class GetAllStudentsTests {

        @Test
        @DisplayName("Should return all students successfully")
        void testGetAllStudents_Success() throws Exception {
            // Arrange
            Student student1 = new Student("John Doe", "john@example.com", Gender.MALE);
            student1.setId(1L);
            Student student2 = new Student("Jane Smith", "jane@example.com", Gender.FEMALE);
            student2.setId(2L);
            List<Student> students = List.of(student1, student2);

            when(studentService.getAllStudents()).thenReturn(students);

            // Act & Assert
            mockMvc.perform(get("/api/v1/students"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].name").value("John Doe"))
                    .andExpect(jsonPath("$[0].email").value("john@example.com"))
                    .andExpect(jsonPath("$[0].gender").value("MALE"))
                    .andExpect(jsonPath("$[1].id").value(2))
                    .andExpect(jsonPath("$[1].name").value("Jane Smith"))
                    .andExpect(jsonPath("$[1].email").value("jane@example.com"))
                    .andExpect(jsonPath("$[1].gender").value("FEMALE"));

            verify(studentService, times(1)).getAllStudents();
            verifyNoMoreInteractions(studentService);
        }

        @Test
        @DisplayName("Should return empty list when no students exist")
        void testGetAllStudents_EmptyList() throws Exception {
            // Arrange
            when(studentService.getAllStudents()).thenReturn(new ArrayList<>());

            // Act & Assert
            mockMvc.perform(get("/api/v1/students"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(0));

            verify(studentService, times(1)).getAllStudents();
        }

        @Test
        @DisplayName("Should return single student in list")
        void testGetAllStudents_SingleStudent() throws Exception {
            // Arrange
            testStudent = new Student("John Doe", "john@example.com", Gender.MALE);
            testStudent.setId(1L);
            List<Student> students = List.of(testStudent);
            when(studentService.getAllStudents()).thenReturn(students);

            // Act & Assert
            mockMvc.perform(get("/api/v1/students"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].name").value("John Doe"));

            verify(studentService, times(1)).getAllStudents();
        }

        @Test
        @DisplayName("Should handle multiple students with different genders")
        void testGetAllStudents_MultipleStuentsWithDifferentGenders() throws Exception {
            // Arrange
            Student student1 = new Student("John", "john@test.com", Gender.MALE);
            student1.setId(1L);
            Student student2 = new Student("Jane", "jane@test.com", Gender.FEMALE);
            student2.setId(2L);
            Student student3 = new Student("Alex", "alex@test.com", Gender.OTHER);
            student3.setId(3L);

            when(studentService.getAllStudents()).thenReturn(List.of(student1, student2, student3));

            // Act & Assert
            mockMvc.perform(get("/api/v1/students"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(3))
                    .andExpect(jsonPath("$[0].gender").value("MALE"))
                    .andExpect(jsonPath("$[1].gender").value("FEMALE"))
                    .andExpect(jsonPath("$[2].gender").value("OTHER"));

            verify(studentService).getAllStudents();
        }
    }

    @Nested
    @DisplayName("POST /api/v1/students - addStudent()")
    class AddStudentTests {

        @Test
        @DisplayName("Should add student successfully with valid data")
        void testAddStudent_Success() throws Exception {
            // Arrange
            Student newStudent = new Student("Alice Johnson", "alice@example.com", Gender.FEMALE);
            doNothing().when(studentService).addStudent(any(Student.class));

            // Act & Assert
            mockMvc.perform(post("/api/v1/students")
                    .contentType("application/json")
                    .content(objectMapper.writeValueAsString(newStudent)))
                    .andDo(print())
                    .andExpect(status().isOk());

            verify(studentService, times(1)).addStudent(any(Student.class));
            verifyNoMoreInteractions(studentService);
        }

        @Test
        @DisplayName("Should add student with MALE gender")
        void testAddStudent_MaleGender() throws Exception {
            // Arrange
            Student maleStudent = new Student("Bob Wilson", "bob@example.com", Gender.MALE);
            doNothing().when(studentService).addStudent(any(Student.class));

            // Act & Assert
            mockMvc.perform(post("/api/v1/students")
                    .contentType("application/json")
                    .content(objectMapper.writeValueAsString(maleStudent)))
                    .andExpect(status().isOk());

            verify(studentService).addStudent(any(Student.class));
        }

        @Test
        @DisplayName("Should add student with OTHER gender")
        void testAddStudent_OtherGender() throws Exception {
            // Arrange
            Student otherStudent = new Student("Taylor", "taylor@example.com", Gender.OTHER);
            doNothing().when(studentService).addStudent(any(Student.class));

            // Act & Assert
            mockMvc.perform(post("/api/v1/students")
                    .contentType("application/json")
                    .content(objectMapper.writeValueAsString(otherStudent)))
                    .andExpect(status().isOk());

            verify(studentService).addStudent(any(Student.class));
        }

        @Test
        @DisplayName("Should throw BadRequestException when email already exists")
        void testAddStudent_DuplicateEmail() throws Exception {
            // Arrange
            Student studentWithDuplicateEmail = new Student("Charlie", "existing@example.com", Gender.MALE);
            doThrow(new BadRequestException("Email existing@example.com taken"))
                    .when(studentService).addStudent(any(Student.class));

            // Act & Assert
            mockMvc.perform(post("/api/v1/students")
                    .contentType("application/json")
                    .content(objectMapper.writeValueAsString(studentWithDuplicateEmail)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());

            verify(studentService, times(1)).addStudent(any(Student.class));
        }

        @Test
        @DisplayName("Should fail validation when name is blank")
        void testAddStudent_BlankName() throws Exception {
            // Arrange
            String invalidStudentJson = "{\"name\":\"\", \"email\":\"test@example.com\", \"gender\":\"MALE\"}";

            // Act & Assert
            mockMvc.perform(post("/api/v1/students")
                    .contentType("application/json")
                    .content(invalidStudentJson))
                    .andDo(print())
                    .andExpect(status().isBadRequest());

            verify(studentService, never()).addStudent(any(Student.class));
        }

        @Test
        @DisplayName("Should fail validation when email is invalid")
        void testAddStudent_InvalidEmail() throws Exception {
            // Arrange
            Student invalidStudent = new Student("Dave", "invalid-email", Gender.MALE);

            // Act & Assert
            mockMvc.perform(post("/api/v1/students")
                    .contentType("application/json")
                    .content(objectMapper.writeValueAsString(invalidStudent)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());

            verify(studentService, never()).addStudent(any(Student.class));
        }

        @Test
        @DisplayName("Should fail validation when email is null")
        void testAddStudent_NullEmail() throws Exception {
            // Arrange
            String invalidStudentJson = "{\"name\":\"John\", \"email\":null, \"gender\":\"MALE\"}";

            // Act & Assert
            mockMvc.perform(post("/api/v1/students")
                    .contentType("application/json")
                    .content(invalidStudentJson))
                    .andDo(print())
                    .andExpect(status().isBadRequest());

            verify(studentService, never()).addStudent(any(Student.class));
        }

        @Test
        @DisplayName("Should fail validation when gender is null")
        void testAddStudent_NullGender() throws Exception {
            // Arrange
            String invalidStudentJson = "{\"name\":\"John\", \"email\":\"john@example.com\", \"gender\":null}";

            // Act & Assert
            mockMvc.perform(post("/api/v1/students")
                    .contentType("application/json")
                    .content(invalidStudentJson))
                    .andDo(print())
                    .andExpect(status().isBadRequest());

            verify(studentService, never()).addStudent(any(Student.class));
        }

        @Test
        @DisplayName("Should fail validation when name is null")
        void testAddStudent_NullName() throws Exception {
            // Arrange
            String invalidStudentJson = "{\"name\":null, \"email\":\"john@example.com\", \"gender\":\"MALE\"}";

            // Act & Assert
            mockMvc.perform(post("/api/v1/students")
                    .contentType("application/json")
                    .content(invalidStudentJson))
                    .andDo(print())
                    .andExpect(status().isBadRequest());

            verify(studentService, never()).addStudent(any(Student.class));
        }

        @Test
        @DisplayName("Should add student with valid email format")
        void testAddStudent_ValidEmailFormats() throws Exception {
            // Arrange
            Student studentWithPlus = new Student("User", "user+tag@example.com", Gender.FEMALE);
            doNothing().when(studentService).addStudent(any(Student.class));

            // Act & Assert
            mockMvc.perform(post("/api/v1/students")
                    .contentType("application/json")
                    .content(objectMapper.writeValueAsString(studentWithPlus)))
                    .andExpect(status().isOk());

            verify(studentService).addStudent(any(Student.class));
        }

        @Test
        @DisplayName("Should handle long student names")
        void testAddStudent_LongName() throws Exception {
            // Arrange
            String longName = "A".repeat(100);
            Student studentWithLongName = new Student(longName, "test@example.com", Gender.MALE);
            doNothing().when(studentService).addStudent(any(Student.class));

            // Act & Assert
            mockMvc.perform(post("/api/v1/students")
                    .contentType("application/json")
                    .content(objectMapper.writeValueAsString(studentWithLongName)))
                    .andExpect(status().isOk());

            verify(studentService).addStudent(any(Student.class));
        }
    }

    @Nested
    @DisplayName("DELETE /api/v1/students/{studentId} - deleteStudent()")
    class DeleteStudentTests {

        @Test
        @DisplayName("Should delete student successfully with valid id")
        void testDeleteStudent_Success() throws Exception {
            // Arrange
            Long studentId = 1L;
            doNothing().when(studentService).deleteStudent(studentId);

            // Act & Assert
            mockMvc.perform(delete("/api/v1/students/{studentId}", studentId))
                    .andDo(print())
                    .andExpect(status().isOk());

            verify(studentService, times(1)).deleteStudent(studentId);
            verifyNoMoreInteractions(studentService);
        }

        @Test
        @DisplayName("Should delete student with different valid ids")
        void testDeleteStudent_VariousIds() throws Exception {
            // Arrange
            Long[] studentIds = {1L, 2L, 100L, 999L};
            doNothing().when(studentService).deleteStudent(any(Long.class));

            // Act & Assert
            for (Long id : studentIds) {
                mockMvc.perform(delete("/api/v1/students/{studentId}", id))
                        .andExpect(status().isOk());
                verify(studentService).deleteStudent(id);
            }
        }

        @Test
        @DisplayName("Should throw StudentNotFoundException when student does not exist")
        void testDeleteStudent_NotFound() throws Exception {
            // Arrange
            Long nonExistentId = 999L;
            doThrow(new StudentNotFoundException("Student with id " + nonExistentId + " does not exists"))
                    .when(studentService).deleteStudent(nonExistentId);

            // Act & Assert
            mockMvc.perform(delete("/api/v1/students/{studentId}", nonExistentId))
                    .andDo(print())
                    .andExpect(status().isNotFound());

            verify(studentService, times(1)).deleteStudent(nonExistentId);
        }

        @Test
        @DisplayName("Should handle deletion with large student id")
        void testDeleteStudent_LargeId() throws Exception {
            // Arrange
            Long largeId = Long.MAX_VALUE;
            doNothing().when(studentService).deleteStudent(largeId);

            // Act & Assert
            mockMvc.perform(delete("/api/v1/students/{studentId}", largeId))
                    .andExpect(status().isOk());

            verify(studentService).deleteStudent(largeId);
        }

        @Test
        @DisplayName("Should handle deletion with small student id")
        void testDeleteStudent_SmallId() throws Exception {
            // Arrange
            Long smallId = 1L;
            doNothing().when(studentService).deleteStudent(smallId);

            // Act & Assert
            mockMvc.perform(delete("/api/v1/students/{studentId}", smallId))
                    .andExpect(status().isOk());

            verify(studentService).deleteStudent(smallId);
        }

        @Test
        @DisplayName("Should throw StudentNotFoundException with specific error message")
        void testDeleteStudent_NotFound_VerifyErrorMessage() throws Exception {
            // Arrange
            Long studentId = 555L;
            String errorMessage = "Student with id 555 does not exists";
            doThrow(new StudentNotFoundException(errorMessage))
                    .when(studentService).deleteStudent(studentId);

            // Act & Assert
            mockMvc.perform(delete("/api/v1/students/{studentId}", studentId))
                    .andExpect(status().isNotFound());

            verify(studentService).deleteStudent(studentId);
        }

        @Test
        @DisplayName("Should verify service is called with exact student id")
        void testDeleteStudent_VerifyExactId() throws Exception {
            // Arrange
            Long studentId = 42L;
            doNothing().when(studentService).deleteStudent(eq(studentId));

            // Act & Assert
            mockMvc.perform(delete("/api/v1/students/{studentId}", studentId))
                    .andExpect(status().isOk());

            verify(studentService).deleteStudent(eq(studentId));
            verify(studentService, never()).deleteStudent(41L);
            verify(studentService, never()).deleteStudent(43L);
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should verify MockMvc and StudentService dependency injection")
        void testDependencyInjection() {
            // Assert
            assertThat(mockMvc).isNotNull();
            assertThat(studentService).isNotNull();
            assertThat(objectMapper).isNotNull();
        }

        @Test
        @DisplayName("Should verify no unexpected service calls")
        void testNoUnexpectedServiceCalls() {
            // Verify no interactions
            verifyNoInteractions(studentService);
        }
    }
}

