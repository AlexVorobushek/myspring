package app.src.service;

import java.util.List;
import java.util.UUID;

import app.src.model.entity.Person;
import app.src.model.exceptions.NotFoundException;
import app.src.repository.PersonRepository;
import core.annotations.Autowired;
import core.annotations.Component;
import core.annotations.PostConstruct;

@Component
public class PersonService {
    @Autowired
    private Drawer drawer;

    @Autowired
    private PersonRepository personRepository;

    public List<Person> getAllWichNameStartWithSubstring(String substring) {
        return getAll().stream().filter(person -> {
            return person.getName().startsWith(substring);
        }).toList();
    }

    public List<Person> getAll() {
        return personRepository.getAll();
    }

    public Person createWithName (String name) {
        return personRepository.save(new Person(name));
    }

    public Person delete(Person person) {
        personRepository.delete(person.getId());
        return person;
    }

    public Person getById(UUID id) throws NotFoundException {
        return personRepository.getPersonById(id);
    }


    @PostConstruct
    private void drawAllAsStart() {
        drawAsTable(getAll());
    }

    public void drawAsTable(List<Person> persons) {
        drawer.drawTable(persons);
    }
}
