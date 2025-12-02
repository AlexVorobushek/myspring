package app.src.repository;

import java.util.List;
import java.util.UUID;

import app.src.model.entity.Person;
import app.src.model.exceptions.NotFoundException;

public interface PersonRepository {
    Person save(Person person);
    Person getPersonById(UUID id) throws NotFoundException;
    List<Person> getAll();
    boolean delete(UUID id);
}
