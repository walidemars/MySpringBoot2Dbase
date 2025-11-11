package ru.nikitinsky.MySpringBoot2Dbase.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.nikitinsky.MySpringBoot2Dbase.entity.Student;
import ru.nikitinsky.MySpringBoot2Dbase.exception.NotFoundException;
import ru.nikitinsky.MySpringBoot2Dbase.exception.ValidationException;
import ru.nikitinsky.MySpringBoot2Dbase.service.StudentService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MyController {

    @Autowired
    private StudentService studentService;

    @GetMapping("/students")
    public ResponseEntity<?> allStudents() {
        try {
            List<Student> allStudents = studentService.getAllStudents();
            return new ResponseEntity<>(allStudents, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Ошибка при получении студентов: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<?> getStudent(@PathVariable("id") int id) {
        try {
            Student student = studentService.getStudent(id);
            if (student == null) throw new NotFoundException("Студент с id " + id + " не найден");
            return new ResponseEntity<>(student, HttpStatus.OK);
        } catch (NotFoundException e) {
            return new ResponseEntity<>("Студент не найден : " + e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Ошибка при поиске студента: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @PostMapping("/students")
    public ResponseEntity<?> saveStudent(@RequestBody Student student) {
        try {
            validateStudent(student);
            studentService.saveStudent(student);
            return new ResponseEntity<>("Новый студент создан", HttpStatus.CREATED);
        } catch (ValidationException e) {
            return new ResponseEntity<>("Ошибка валидации: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("Ошибка при сохранении студента: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/students")
    public ResponseEntity<?> updateStudent(@RequestBody Student student) {
        try {
            validateStudent(student);
            Student updatedStudent = studentService.getStudent(student.getId());
            if (updatedStudent == null) throw new NotFoundException("Студент не найден");
            studentService.saveStudent(updatedStudent);
            return new ResponseEntity<>("Данные студента обновлены", HttpStatus.OK);
        } catch (NotFoundException e) {
            return new ResponseEntity<>("Студент не найден : " + e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (ValidationException e) {
            return new ResponseEntity<>("Ошибка валидации: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("Ошибка при обновлении студента: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable("id") int id) {
        try {
            Student student = studentService.getStudent(id);
            if (student == null) throw new NotFoundException("Студент не найден");

            studentService.deleteStudent(id);
            return new ResponseEntity<>("Студент успешно удален", HttpStatus.OK);
        } catch (NotFoundException e) {
            return new ResponseEntity<>("Ошибка при удалении студента: " + e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Ошибка при удалении студента: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void validateStudent(Student student) {
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            throw new ValidationException("Имя студента не может быть пустым");
        }
        if (student.getSurname() == null || student.getSurname().trim().isEmpty()) {
            throw new ValidationException("Фамилия студента не может быть пустым");
        }
        if (student.getAge() <= 15 || student.getAge() > 100) {
            throw new ValidationException("Возраст студента не может быть пустым");
        }
        if (student.getFaculty() == null || student.getFaculty().trim().isEmpty()) {
            throw new ValidationException("Факультет студента не может быть пустым");
        }
    }
}
