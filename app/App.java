package app;

import java.util.List;

import app.src.model.entity.Person;
import app.src.service.PersonService;
import core.context.ApplicationContext;

public class App {
    public static void main(String[] args) {
        ApplicationContext context = new ApplicationContext("app");

        System.out.println(context);

        PersonService personService = context.getBean(PersonService.class);

        List<Person> persons = personService.getAllWichNameStartWithSubstring("阿");
        Person person1 = personService.delete(persons.get(0));
        Person person2 = personService.delete(persons.get(1));

        personService.drawAsTable(personService.getAllWichNameStartWithSubstring("阿"));

        personService.createWithName(person1.getName());
        personService.createWithName(person2.getName());
    }
}
