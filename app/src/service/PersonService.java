package app.src.service;

import java.util.List;

import app.src.model.entity.Person;
import app.src.repository.PersonRepository;
import core.annotations.Autowired;
import core.annotations.Component;

@Component
public class PersonService {
    @Autowired
    private PersonRepository personRepository;

    public List<Person> getAllPersonsWichNameStartWithSubstring(String substring) {
        return personRepository.getAll().stream().filter(person -> {
            return person.getName().startsWith(substring);
        }).toList();
    }

    public Person createWithName (String name) {
        return personRepository.save(new Person(name));
    }
}
