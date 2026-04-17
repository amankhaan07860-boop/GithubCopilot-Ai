package com.example.demo.student;

import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.StudentNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student("John Doe", "john@example.com", Gender.MALE);
    }

    @Test
    void getAllStudents_shouldReturnAllStudents() {
        // Given
        List<Student> students = Arrays.asList(student, new Student("Jane Doe", "jane@example.com", Gender.FEMALE));
        when(studentRepository.findAll()).thenReturn(students);

        // When
        List<Student> result = studentService.getAllStudents();

        // Then
        assertThat(result).isEqualTo(students);
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    void getAllStudents_shouldReturnEmptyListWhenNoStudents() {
        // Given
        when(studentRepository.findAll()).thenReturn(Arrays.asList());

        // When
        List<Student> result = studentService.getAllStudents();

        // Then
        assertThat(result).isEmpty();
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    void addStudent_shouldSaveStudentWhenEmailNotExists() {
        // Given
        when(studentRepository.selectExistsEmail(student.getEmail())).thenReturn(false);

        // When
        studentService.addStudent(student);

        // Then
        verify(studentRepository, times(1)).selectExistsEmail(student.getEmail());
        verify(studentRepository, times(1)).save(student);
    }

    @Test
    void addStudent_shouldThrowBadRequestExceptionWhenEmailExists() {
        // Given
        when(studentRepository.selectExistsEmail(student.getEmail())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> studentService.addStudent(student))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Email " + student.getEmail() + " taken");

        verify(studentRepository, times(1)).selectExistsEmail(student.getEmail());
        verify(studentRepository, never()).save(student);
    }

    @Test
    void addStudent_shouldThrowBadRequestExceptionWhenEmailExists_caseInsensitive() {
        // Assuming the query is case sensitive, but to test edge case
        // Given
        String existingEmail = "JOHN@EXAMPLE.COM";
        Student newStudent = new Student("John Smith", existingEmail, Gender.MALE);
        when(studentRepository.selectExistsEmail(existingEmail)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> studentService.addStudent(newStudent))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Email " + existingEmail + " taken");
    }

    @Test
    void deleteStudent_shouldDeleteWhenStudentExists() {
        // Given
        Long studentId = 1L;
        when(studentRepository.existsById(studentId)).thenReturn(true);

        // When
        studentService.deleteStudent(studentId);

        // Then
        verify(studentRepository, times(1)).existsById(studentId);
        verify(studentRepository, times(1)).deleteById(studentId);
    }

    @Test
    void deleteStudent_shouldThrowStudentNotFoundExceptionWhenStudentDoesNotExist() {
        // Given
        Long studentId = 1L;
        when(studentRepository.existsById(studentId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> studentService.deleteStudent(studentId))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessage("Student with id " + studentId + " does not exists");

        verify(studentRepository, times(1)).existsById(studentId);
        verify(studentRepository, never()).deleteById(studentId);
    }

    @Test
    void deleteStudent_shouldThrowStudentNotFoundExceptionWhenIdIsNull() {
        // Given
        Long studentId = null;
        when(studentRepository.existsById(studentId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> studentService.deleteStudent(studentId))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessage("Student with id " + studentId + " does not exists");
    }
}
