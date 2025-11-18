package app.src.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import app.src.model.entity.Person;
import app.src.model.exceptions.NotFoundException;
import core.annotations.Component;

@Component
public class PersonRepository {
    private List<Person> persons = new ArrayList<>();

    public PersonRepository() {
        fillDB();
    }

    private void fillDB() {
        save(new Person("Лёшка"));
        save(new Person("阿列克"));
        save(new Person("Aleksei"));
    }

    public Person save(Person person) {
        if (person.getId()==null) {
            person.setId(UUID.randomUUID());
            persons.add(person);
            return person;
        }
        try {
            Person alreadyExistedPerson = getPersonById(person.getId());
            alreadyExistedPerson.setName(person.getName());
            return alreadyExistedPerson;
        } catch (NotFoundException e) {
            persons.add(person);
            return person;
        }

    }

    public Person getPersonById(UUID id) throws NotFoundException {
        try {
            return persons.stream().filter(person -> person.getId().equals(id)).findFirst().orElseThrow();
        } catch (Exception e) {
            throw new NotFoundException();
        }
    }

    public List<Person> getAll() {
        return persons;
    }
}
