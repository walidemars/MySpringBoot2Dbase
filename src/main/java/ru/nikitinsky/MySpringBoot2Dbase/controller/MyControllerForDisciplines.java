package ru.nikitinsky.MySpringBoot2Dbase.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.nikitinsky.MySpringBoot2Dbase.entity.Discipline;
import ru.nikitinsky.MySpringBoot2Dbase.entity.Student;
import ru.nikitinsky.MySpringBoot2Dbase.exception.NotFoundException;
import ru.nikitinsky.MySpringBoot2Dbase.exception.ValidationException;
import ru.nikitinsky.MySpringBoot2Dbase.service.DisciplineService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MyControllerForDisciplines {

    @Autowired
    private DisciplineService disciplineService;

    @GetMapping("/disciplines")
    public ResponseEntity<?> allDisciplines() {
        try {
            List<Discipline> allDisciplines = disciplineService.getAllDisciplines();
            return new ResponseEntity<>(allDisciplines, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Ошибка при получении списка дисциплин: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/disciplines/{id}")
    public ResponseEntity<?> getDiscipline(@PathVariable("id") int id) {
        try {
            Discipline discipline = disciplineService.getDiscipline(id);
            if (discipline == null) throw new NotFoundException("Дисциплина с id " + id + " не найден");
            return new ResponseEntity<>(discipline, HttpStatus.OK);
        } catch (NotFoundException e) {
            return new ResponseEntity<>("Дисциплина не найден : " + e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Ошибка при поиске дисциплины: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/disciplines")
    public ResponseEntity<?> saveDiscipline(@RequestBody Discipline discipline) {
        try {
            validateDiscipline(discipline);
            disciplineService.saveDiscipline(discipline);
            return new ResponseEntity<>("Новая дисциплина создана", HttpStatus.CREATED);
        } catch (ValidationException e) {
            return new ResponseEntity<>("Ошибка валидации: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("Ошибка при сохранении дисциплины: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/disciplines")
    public ResponseEntity<?> updateDiscipline(@RequestBody Discipline discipline) {
        try {
            validateDiscipline(discipline);
            Discipline updatedDiscipline = disciplineService.getDiscipline(discipline.getId());
            if (updatedDiscipline == null) throw new NotFoundException("Дисциплина не найдена");
            disciplineService.saveDiscipline(discipline);
            return new ResponseEntity<>("Данные дисциплины обновлены", HttpStatus.OK);
        } catch (NotFoundException e) {
            return new ResponseEntity<>("Дисциплина не найден : " + e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (ValidationException e) {
            return new ResponseEntity<>("Ошибка валидации: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("Ошибка при обновлении дисциплины: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/disciplines/{id}")
    public ResponseEntity<?> deleteDiscipline(@PathVariable("id") int id) {
        try {
            Discipline discipline = disciplineService.getDiscipline(id);
            if (discipline == null) throw new NotFoundException("Дисциплина не найдена");

            disciplineService.deleteDiscipline(id);
            return new ResponseEntity<>("Дисциплина успешно удалена", HttpStatus.OK);
        } catch (NotFoundException e) {
            return new ResponseEntity<>("Ошибка при удалении дисциплины: " + e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Ошибка при удалении дисциплины: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void validateDiscipline(Discipline discipline) {
        if (discipline.getTitle() == null || discipline.getTitle().trim().isEmpty()) {
            throw new ValidationException("Название дисциплины не может быть пустым");
        }
        if (discipline.getTeacher() == null || discipline.getTeacher().trim().isEmpty()) {
            throw new ValidationException("Преподаватель дисциплины не может быть пустым");
        }
    }
}
