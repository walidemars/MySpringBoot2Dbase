package ru.nikitinsky.MySpringBoot2Dbase.service;

import org.springframework.stereotype.Service;
import ru.nikitinsky.MySpringBoot2Dbase.entity.Discipline;

import java.util.List;

@Service
public interface DisciplineService {

    List<Discipline> getAllDisciplines();

    Discipline getDiscipline(int id);

    Discipline saveDiscipline(Discipline discipline);

    void deleteDiscipline(int id);
}
